package br.com.mariorusso.vendazap.application.service;

import br.com.mariorusso.vendazap.domain.exception.ConflictException;
import br.com.mariorusso.vendazap.domain.exception.InvalidDomainValueException;
import br.com.mariorusso.vendazap.domain.exception.ResourceNotFoundException;
import br.com.mariorusso.vendazap.domain.exception.UnauthorizedException;
import br.com.mariorusso.vendazap.domain.model.Store;
import br.com.mariorusso.vendazap.domain.model.User;
import br.com.mariorusso.vendazap.domain.port.in.AuthUseCase;
import br.com.mariorusso.vendazap.domain.port.out.PasswordHasher;
import br.com.mariorusso.vendazap.domain.port.out.PlatformAdminPolicy;
import br.com.mariorusso.vendazap.domain.port.out.StoreRepository;
import br.com.mariorusso.vendazap.domain.port.out.TokenGenerator;
import br.com.mariorusso.vendazap.domain.port.out.TransactionPort;
import br.com.mariorusso.vendazap.domain.port.out.UserRepository;
import br.com.mariorusso.vendazap.domain.vo.Email;
import br.com.mariorusso.vendazap.domain.vo.PhoneNumber;
import br.com.mariorusso.vendazap.domain.vo.Slug;

public final class AuthApplicationService implements AuthUseCase {

    // Valid BCrypt hash used when email is not found to prevent timing-based user enumeration
    private static final String DUMMY_BCRYPT_HASH =
            "$2a$10$7EqJtq98hPqEX7fNZaFWoOHi6s4eU5H9lQ6uW6n2xN9lG7J1q0H5.";

    private final UserRepository userRepository;
    private final StoreRepository storeRepository;
    private final PasswordHasher passwordHasher;
    private final TokenGenerator tokenGenerator;
    private final PlatformAdminPolicy platformAdminPolicy;
    private final TransactionPort transactionPort;

    public AuthApplicationService(
            UserRepository userRepository,
            StoreRepository storeRepository,
            PasswordHasher passwordHasher,
            TokenGenerator tokenGenerator,
            PlatformAdminPolicy platformAdminPolicy,
            TransactionPort transactionPort
    ) {
        this.userRepository = userRepository;
        this.storeRepository = storeRepository;
        this.passwordHasher = passwordHasher;
        this.tokenGenerator = tokenGenerator;
        this.platformAdminPolicy = platformAdminPolicy;
        this.transactionPort = transactionPort;
    }

    @Override
    public AuthResult register(RegisterCommand command) {
        if (command == null) {
            throw new InvalidDomainValueException("Dados de cadastro são obrigatórios.");
        }
        if (command.password() == null || command.password().length() < 8 || command.password().length() > 100) {
            throw new InvalidDomainValueException("A senha deve ter entre 8 e 100 caracteres.");
        }

        Email email = Email.of(command.email());
        Slug slug = (command.storeSlug() == null || command.storeSlug().isBlank())
                ? Slug.fromText(command.storeName())
                : Slug.of(command.storeSlug());
        PhoneNumber whatsapp = PhoneNumber.of(command.whatsapp());
        String passwordHash = passwordHasher.hash(command.password());

        return transactionPort.runInTransaction(() -> {
            if (userRepository.existsByEmail(email)) {
                throw new ConflictException("EMAIL_ALREADY_EXISTS", "Já existe uma conta cadastrada com este e-mail.");
            }
            if (storeRepository.existsBySlug(slug)) {
                throw new ConflictException("SLUG_ALREADY_EXISTS", "Este endereço de loja já está em uso. Escolha outro.");
            }

            User user = User.register(command.ownerName(), email, passwordHash);
            User savedUser = userRepository.save(user);

            Store store = Store.create(savedUser.getId(), command.storeName(), slug, whatsapp);
            Store savedStore = storeRepository.save(store);

            String token = tokenGenerator.generateAccessToken(savedUser, savedStore);
            boolean superAdmin = platformAdminPolicy.isSuperAdmin(savedUser.getEmail());
            return new AuthResult(token, savedUser, savedStore, superAdmin);
        });
    }

    @Override
    public AuthResult login(LoginCommand command) {
        if (command == null || command.password() == null || command.password().isBlank()) {
            throw new UnauthorizedException("E-mail ou senha inválidos.");
        }
        Email email;
        try {
            email = Email.of(command.email());
        } catch (InvalidDomainValueException ex) {
            throw new UnauthorizedException("E-mail ou senha inválidos.");
        }

        User user = userRepository.findByEmail(email).orElse(null);
        if (user == null) {
            // Equalize timing with valid-email bcrypt verification
            passwordHasher.matches(command.password(), DUMMY_BCRYPT_HASH);
            throw new UnauthorizedException("E-mail ou senha inválidos.");
        }

        if (!passwordHasher.matches(command.password(), user.getPasswordHash())) {
            throw new UnauthorizedException("E-mail ou senha inválidos.");
        }

        Store store = storeRepository.findByOwnerId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Loja vinculada ao usuário não encontrada."));

        String token = tokenGenerator.generateAccessToken(user, store);
        boolean superAdmin = platformAdminPolicy.isSuperAdmin(user.getEmail());
        return new AuthResult(token, user, store, superAdmin);
    }
}
