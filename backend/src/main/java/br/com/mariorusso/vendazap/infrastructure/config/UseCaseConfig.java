package br.com.mariorusso.vendazap.infrastructure.config;

import br.com.mariorusso.vendazap.application.service.AuthApplicationService;
import br.com.mariorusso.vendazap.application.service.ManageCatalogApplicationService;
import br.com.mariorusso.vendazap.application.service.ManageOrdersApplicationService;
import br.com.mariorusso.vendazap.application.service.ManageStoreApplicationService;
import br.com.mariorusso.vendazap.application.service.StorefrontApplicationService;
import br.com.mariorusso.vendazap.domain.port.in.AuthUseCase;
import br.com.mariorusso.vendazap.domain.port.in.ManageCatalogUseCase;
import br.com.mariorusso.vendazap.domain.port.in.ManageOrdersUseCase;
import br.com.mariorusso.vendazap.domain.port.in.ManageStoreUseCase;
import br.com.mariorusso.vendazap.domain.port.in.StorefrontUseCase;
import br.com.mariorusso.vendazap.domain.port.out.CategoryRepository;
import br.com.mariorusso.vendazap.domain.port.out.FileStoragePort;
import br.com.mariorusso.vendazap.domain.port.out.OrderRepository;
import br.com.mariorusso.vendazap.domain.port.out.PasswordHasher;
import br.com.mariorusso.vendazap.domain.port.out.ProductRepository;
import br.com.mariorusso.vendazap.domain.port.out.StoreRepository;
import br.com.mariorusso.vendazap.domain.port.out.TokenGenerator;
import br.com.mariorusso.vendazap.domain.port.out.TransactionPort;
import br.com.mariorusso.vendazap.domain.port.out.UserRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;

import java.time.Clock;

@ApplicationScoped
public class UseCaseConfig {

    @Produces
    @ApplicationScoped
    public Clock clock() {
        return Clock.systemUTC();
    }

    @Produces
    @ApplicationScoped
    public AuthUseCase authUseCase(
            UserRepository userRepository,
            StoreRepository storeRepository,
            PasswordHasher passwordHasher,
            TokenGenerator tokenGenerator,
            TransactionPort transactionPort
    ) {
        return new AuthApplicationService(userRepository, storeRepository, passwordHasher, tokenGenerator, transactionPort);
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
            TransactionPort transactionPort
    ) {
        return new ManageCatalogApplicationService(storeRepository, categoryRepository, productRepository, transactionPort);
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
}
