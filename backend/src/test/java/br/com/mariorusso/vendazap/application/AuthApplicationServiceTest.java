package br.com.mariorusso.vendazap.application;

import br.com.mariorusso.vendazap.application.service.AuthApplicationService;
import br.com.mariorusso.vendazap.domain.exception.ConflictException;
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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.function.Supplier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthApplicationServiceTest {

    @Mock UserRepository userRepository;
    @Mock StoreRepository storeRepository;
    @Mock PasswordHasher passwordHasher;
    @Mock TokenGenerator tokenGenerator;
    @Mock PlatformAdminPolicy platformAdminPolicy;

    private final TransactionPort directTx = new TransactionPort() {
        @Override
        public <T> T runInTransaction(Supplier<T> action) {
            return action.get();
        }
    };

    private AuthApplicationService service;

    @BeforeEach
    void setUp() {
        service = new AuthApplicationService(
                userRepository, storeRepository, passwordHasher, tokenGenerator, platformAdminPolicy, directTx
        );
    }

    @Test
    void registerShouldCreateUserAndStoreAndReturnJwt() {
        when(passwordHasher.hash("secret123")).thenReturn("hashed-pwd");
        when(userRepository.existsByEmail(Email.of("ana@loja.com"))).thenReturn(false);
        when(storeRepository.existsBySlug(Slug.of("doceria-ana"))).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));
        when(storeRepository.save(any(Store.class))).thenAnswer(inv -> inv.getArgument(0));
        when(tokenGenerator.generateAccessToken(any(), any())).thenReturn("jwt-token");

        AuthUseCase.AuthResult result = service.register(new AuthUseCase.RegisterCommand(
                "Ana Paula", "ana@loja.com", "secret123", "Doceria Ana", "doceria-ana", "11999998888"
        ));

        assertThat(result.accessToken()).isEqualTo("jwt-token");
        assertThat(result.store().getSlug().value()).isEqualTo("doceria-ana");
        assertThat(result.user().getEmail().value()).isEqualTo("ana@loja.com");
    }

    @Test
    void registerShouldRejectDuplicateEmail() {
        when(passwordHasher.hash("secret123")).thenReturn("hashed-pwd");
        when(userRepository.existsByEmail(Email.of("ana@loja.com"))).thenReturn(true);

        assertThatThrownBy(() -> service.register(new AuthUseCase.RegisterCommand(
                "Ana", "ana@loja.com", "secret123", "Doceria", "doceria-ana", "11999998888"
        ))).isInstanceOf(ConflictException.class);
    }

    @Test
    void loginShouldRejectWrongPassword() {
        User user = User.register("Ana", Email.of("ana@loja.com"), "hashed");
        when(userRepository.findByEmail(Email.of("ana@loja.com"))).thenReturn(Optional.of(user));
        when(passwordHasher.matches("wrong", "hashed")).thenReturn(false);

        assertThatThrownBy(() -> service.login(new AuthUseCase.LoginCommand("ana@loja.com", "wrong")))
                .isInstanceOf(UnauthorizedException.class);
    }

    @Test
    void loginShouldSucceedWithValidCredentials() {
        User user = User.register("Ana", Email.of("ana@loja.com"), "hashed");
        Store store = Store.create(user.getId(), "Doceria", Slug.of("doceria"), PhoneNumber.of("11999998888"));
        when(userRepository.findByEmail(Email.of("ana@loja.com"))).thenReturn(Optional.of(user));
        when(passwordHasher.matches("secret123", "hashed")).thenReturn(true);
        when(storeRepository.findByOwnerId(user.getId())).thenReturn(Optional.of(store));
        when(tokenGenerator.generateAccessToken(user, store)).thenReturn("jwt-ok");

        AuthUseCase.AuthResult res = service.login(new AuthUseCase.LoginCommand("ana@loja.com", "secret123"));
        assertThat(res.accessToken()).isEqualTo("jwt-ok");
    }

    @Test
    void loginWithUnknownEmailShouldStillInvokeDummyHashCheck() {
        when(userRepository.findByEmail(Email.of("naoexiste@loja.com"))).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.login(new AuthUseCase.LoginCommand("naoexiste@loja.com", "secret123")))
                .isInstanceOf(UnauthorizedException.class);

        verify(passwordHasher).matches(eq("secret123"), any());
    }
}
