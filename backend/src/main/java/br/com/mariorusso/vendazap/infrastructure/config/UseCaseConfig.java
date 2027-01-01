package br.com.mariorusso.vendazap.infrastructure.config;

import br.com.mariorusso.vendazap.application.service.AuthApplicationService;
import br.com.mariorusso.vendazap.application.service.ManageCatalogApplicationService;
import br.com.mariorusso.vendazap.application.service.ManageOrdersApplicationService;
import br.com.mariorusso.vendazap.application.service.ManageStoreApplicationService;
import br.com.mariorusso.vendazap.application.service.ManageSubscriptionApplicationService;
import br.com.mariorusso.vendazap.application.service.PlatformAdminApplicationService;
import br.com.mariorusso.vendazap.application.service.StorefrontApplicationService;
import br.com.mariorusso.vendazap.domain.model.PlatformBillingSettings;
import br.com.mariorusso.vendazap.domain.port.in.AuthUseCase;
import br.com.mariorusso.vendazap.domain.port.in.ManageCatalogUseCase;
import br.com.mariorusso.vendazap.domain.port.in.ManageOrdersUseCase;
import br.com.mariorusso.vendazap.domain.port.in.ManageStoreUseCase;
import br.com.mariorusso.vendazap.domain.port.in.ManageSubscriptionUseCase;
import br.com.mariorusso.vendazap.domain.port.in.PlatformAdminUseCase;
import br.com.mariorusso.vendazap.domain.port.in.StorefrontUseCase;
import br.com.mariorusso.vendazap.domain.port.out.CategoryRepository;
import br.com.mariorusso.vendazap.domain.port.out.FileStoragePort;
import br.com.mariorusso.vendazap.domain.port.out.OrderRepository;
import br.com.mariorusso.vendazap.domain.port.out.PasswordHasher;
import br.com.mariorusso.vendazap.domain.port.out.PlatformAdminPolicy;
import br.com.mariorusso.vendazap.domain.port.out.ProductRepository;
import br.com.mariorusso.vendazap.domain.port.out.StoreRepository;
import br.com.mariorusso.vendazap.domain.port.out.TokenGenerator;
import br.com.mariorusso.vendazap.domain.port.out.TransactionPort;
import br.com.mariorusso.vendazap.domain.port.out.UserRepository;
import br.com.mariorusso.vendazap.domain.vo.BillingCycle;
import br.com.mariorusso.vendazap.domain.vo.PhoneNumber;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;
import jakarta.inject.Singleton;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.time.Clock;
import java.util.Optional;

@ApplicationScoped
public class UseCaseConfig {

    @Produces
    @ApplicationScoped
    public Clock clock() {
        return Clock.systemUTC();
    }

    @Produces
    @Singleton
    public PlatformBillingSettings platformBillingSettings(
            @ConfigProperty(name = "vendazap.platform.pix-key") Optional<String> pixKey,
            @ConfigProperty(name = "vendazap.platform.pix-name", defaultValue = "CATALOGOZAP") String pixName,
            @ConfigProperty(name = "vendazap.platform.whatsapp") Optional<String> whatsapp
    ) {
        String normalizedPixKey = pixKey.map(String::trim).filter(s -> !s.isEmpty()).orElse(null);
        String normalizedWhatsapp = whatsapp
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(raw -> PhoneNumber.of(raw).digits())
                .orElse(null);
        return new PlatformBillingSettings(
                normalizedPixKey,
                pixName == null || pixName.isBlank() ? "CATALOGOZAP" : pixName.trim(),
                normalizedWhatsapp,
                BillingCycle.MONTHLY.price(),
                BillingCycle.ANNUAL.price()
        );
    }

    @Produces
    @ApplicationScoped
    public AuthUseCase authUseCase(
            UserRepository userRepository,
            StoreRepository storeRepository,
            PasswordHasher passwordHasher,
            TokenGenerator tokenGenerator,
            PlatformAdminPolicy platformAdminPolicy,
            TransactionPort transactionPort
    ) {
        return new AuthApplicationService(
                userRepository, storeRepository, passwordHasher, tokenGenerator, platformAdminPolicy, transactionPort
        );
    }

    @Produces
    @ApplicationScoped
    public ManageStoreUseCase manageStoreUseCase(
            StoreRepository storeRepository,
            OrderRepository orderRepository,
            FileStoragePort fileStoragePort,
            TransactionPort transactionPort,
            Clock clock
    ) {
        return new ManageStoreApplicationService(storeRepository, orderRepository, fileStoragePort, transactionPort, clock);
    }

    @Produces
    @ApplicationScoped
    public ManageCatalogUseCase manageCatalogUseCase(
            StoreRepository storeRepository,
            CategoryRepository categoryRepository,
            ProductRepository productRepository,
            TransactionPort transactionPort,
            Clock clock
    ) {
        return new ManageCatalogApplicationService(storeRepository, categoryRepository, productRepository, transactionPort, clock);
    }

    @Produces
    @ApplicationScoped
    public ManageOrdersUseCase manageOrdersUseCase(
            OrderRepository orderRepository,
            TransactionPort transactionPort
    ) {
        return new ManageOrdersApplicationService(orderRepository, transactionPort);
    }

    @Produces
    @ApplicationScoped
    public StorefrontUseCase storefrontUseCase(
            StoreRepository storeRepository,
            CategoryRepository categoryRepository,
            ProductRepository productRepository,
            OrderRepository orderRepository,
            TransactionPort transactionPort
    ) {
        return new StorefrontApplicationService(storeRepository, categoryRepository, productRepository, orderRepository, transactionPort);
    }

    @Produces
    @ApplicationScoped
    public ManageSubscriptionUseCase manageSubscriptionUseCase(
            StoreRepository storeRepository,
            PlatformBillingSettings platformBillingSettings
    ) {
        return new ManageSubscriptionApplicationService(storeRepository, platformBillingSettings);
    }

    @Produces
    @ApplicationScoped
    public PlatformAdminUseCase platformAdminUseCase(
            StoreRepository storeRepository,
            TransactionPort transactionPort,
            Clock clock
    ) {
        return new PlatformAdminApplicationService(storeRepository, transactionPort, clock);
    }
}
