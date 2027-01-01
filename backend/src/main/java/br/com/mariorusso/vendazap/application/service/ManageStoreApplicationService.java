package br.com.mariorusso.vendazap.application.service;

import br.com.mariorusso.vendazap.domain.exception.ConflictException;
import br.com.mariorusso.vendazap.domain.exception.InvalidDomainValueException;
import br.com.mariorusso.vendazap.domain.exception.ResourceNotFoundException;
import br.com.mariorusso.vendazap.domain.model.DashboardMetrics;
import br.com.mariorusso.vendazap.domain.model.Store;
import br.com.mariorusso.vendazap.domain.policy.ImageSignatureValidator;
import br.com.mariorusso.vendazap.domain.port.in.ManageStoreUseCase;
import br.com.mariorusso.vendazap.domain.port.out.FileStoragePort;
import br.com.mariorusso.vendazap.domain.port.out.OrderRepository;
import br.com.mariorusso.vendazap.domain.port.out.StoreRepository;
import br.com.mariorusso.vendazap.domain.port.out.TransactionPort;
import br.com.mariorusso.vendazap.domain.vo.HexColor;
import br.com.mariorusso.vendazap.domain.vo.Money;
import br.com.mariorusso.vendazap.domain.vo.PhoneNumber;
import br.com.mariorusso.vendazap.domain.vo.Slug;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Set;
import java.util.UUID;

public final class ManageStoreApplicationService implements ManageStoreUseCase {

    private static final long MAX_IMAGE_BYTES = 5L * 1024 * 1024; // 5MB
    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "image/jpeg", "image/jpg", "image/png", "image/webp"
    );
    private static final ZoneId BRAZIL_ZONE = ZoneId.of("America/Sao_Paulo");

    private final StoreRepository storeRepository;
    private final OrderRepository orderRepository;
    private final FileStoragePort fileStoragePort;
    private final TransactionPort transactionPort;
    private final Clock clock;

    public ManageStoreApplicationService(
            StoreRepository storeRepository,
            OrderRepository orderRepository,
            FileStoragePort fileStoragePort,
            TransactionPort transactionPort,
            Clock clock
    ) {
        this.storeRepository = storeRepository;
        this.orderRepository = orderRepository;
        this.fileStoragePort = fileStoragePort;
        this.transactionPort = transactionPort;
        this.clock = clock;
    }

    @Override
    public Store getStore(UUID storeId) {
        return storeRepository.findById(storeId)
                .orElseThrow(() -> new ResourceNotFoundException("Loja não encontrada."));
    }

    @Override
    public Store updateStore(UUID storeId, UpdateStoreCommand command) {
        if (command == null) {
            throw new InvalidDomainValueException("Dados da loja são obrigatórios.");
        }
        return transactionPort.runInTransaction(() -> {
            Store store = getStore(storeId);
            Slug newSlug = Slug.of(command.slug());

            if (!newSlug.equals(store.getSlug())
                    && storeRepository.existsBySlugExcludingStore(newSlug, store.getId())) {
                throw new ConflictException("SLUG_ALREADY_EXISTS", "Este endereço de loja já está em uso.");
            }

            store.updateSettings(
                    command.name(),
                    newSlug,
                    PhoneNumber.of(command.whatsapp()),
                    command.description(),
                    command.logoUrl(),
                    HexColor.of(command.primaryColor()),
                    Money.ofCents(command.deliveryFeeCents()),
                    command.pixKey(),
                    command.open()
            );

            return storeRepository.save(store);
        });
    }

    @Override
    public String uploadImage(UUID storeId, String originalFilename, String contentType, byte[] data) {
        if (data == null || data.length == 0) {
            throw new InvalidDomainValueException("Arquivo de imagem vazio.");
        }
        if (data.length > MAX_IMAGE_BYTES) {
            throw new InvalidDomainValueException("Imagem excede o tamanho máximo permitido de 5MB.");
        }
        String normalizedType = contentType == null ? "" : contentType.toLowerCase().trim();
        if (!ALLOWED_CONTENT_TYPES.contains(normalizedType)) {
            throw new InvalidDomainValueException("Formato de imagem inválido. Use PNG, JPG ou WEBP.");
        }
        // Verify real file signature (magic bytes) to prevent spoofed Content-Type payloads
        String verifiedMimeType = ImageSignatureValidator.detectAndValidateMimeType(data);
        // Intentionally outside DB transaction so disk/object I/O does not hold DB connections
        getStore(storeId);
        return fileStoragePort.storeImage(storeId, originalFilename, verifiedMimeType, data);
    }

    @Override
    public DashboardMetrics getDashboard(UUID storeId) {
        Store store = getStore(storeId);
        store.assertCanViewDashboard(clock.instant());
        LocalDate today = LocalDate.now(clock.withZone(BRAZIL_ZONE));
        Instant todayStart = today.atStartOfDay(BRAZIL_ZONE).toInstant();
        Instant monthStart = today.withDayOfMonth(1).atStartOfDay(BRAZIL_ZONE).toInstant();
        return orderRepository.getDashboardMetrics(storeId, todayStart, monthStart);
    }
}
