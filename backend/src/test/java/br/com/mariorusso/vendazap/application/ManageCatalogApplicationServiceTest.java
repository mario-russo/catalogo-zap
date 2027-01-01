package br.com.mariorusso.vendazap.application;

import br.com.mariorusso.vendazap.application.service.ManageCatalogApplicationService;
import br.com.mariorusso.vendazap.domain.exception.BusinessRuleException;
import br.com.mariorusso.vendazap.domain.exception.ForbiddenOperationException;
import br.com.mariorusso.vendazap.domain.model.Product;
import br.com.mariorusso.vendazap.domain.model.Store;
import br.com.mariorusso.vendazap.domain.port.in.ManageCatalogUseCase;
import br.com.mariorusso.vendazap.domain.port.out.CategoryRepository;
import br.com.mariorusso.vendazap.domain.port.out.ProductRepository;
import br.com.mariorusso.vendazap.domain.port.out.StoreRepository;
import br.com.mariorusso.vendazap.domain.port.out.TransactionPort;
import br.com.mariorusso.vendazap.domain.vo.Money;
import br.com.mariorusso.vendazap.domain.vo.PhoneNumber;
import br.com.mariorusso.vendazap.domain.vo.Slug;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ManageCatalogApplicationServiceTest {

    @Mock StoreRepository storeRepository;
    @Mock CategoryRepository categoryRepository;
    @Mock ProductRepository productRepository;

    private final TransactionPort directTx = new TransactionPort() {
        @Override
        public <T> T runInTransaction(Supplier<T> action) {
            return action.get();
        }
    };

    private final Clock fixedClock = Clock.fixed(Instant.parse("2027-01-01T12:00:00Z"), ZoneOffset.UTC);
    private ManageCatalogApplicationService service;

    @BeforeEach
    void setUp() {
        service = new ManageCatalogApplicationService(
                storeRepository, categoryRepository, productRepository, directTx, fixedClock
        );
    }

    @Test
    void freePlanShouldBlock11thProduct() {
        Store store = Store.create(UUID.randomUUID(), "Loja Free", Slug.of("loja-free"), PhoneNumber.of("11988887777"));
        when(storeRepository.findById(store.getId())).thenReturn(Optional.of(store));
        when(productRepository.countByStoreId(store.getId())).thenReturn(10L);

        ManageCatalogUseCase.SaveProductCommand cmd = new ManageCatalogUseCase.SaveProductCommand(
                null, "Produto 11", "Desc", 1500, null, true, 0
        );

        assertThatThrownBy(() -> service.createProduct(store.getId(), cmd))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("Limite de 10 produtos");
    }

    @Test
    void proPlanShouldAllowUnlimitedProducts() {
        Store store = Store.create(UUID.randomUUID(), "Loja Pro", Slug.of("loja-pro"), PhoneNumber.of("11988887777"));
        store.activateProForDays(30, fixedClock.instant());
        when(storeRepository.findById(store.getId())).thenReturn(Optional.of(store));
        when(productRepository.countByStoreId(store.getId())).thenReturn(50L);
        when(productRepository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

        Product saved = service.createProduct(store.getId(), new ManageCatalogUseCase.SaveProductCommand(
                null, "Produto 51", "Desc", 2500, null, true, 0
        ));

        assertThat(saved.getName()).isEqualTo("Produto 51");
        assertThat(saved.getPrice().cents()).isEqualTo(2500);
    }

    @Test
    void expiredProPlanShouldBlockAddingProductsAboveFreeLimit() {
        Store store = Store.create(UUID.randomUUID(), "Loja Expirada", Slug.of("loja-expirada"), PhoneNumber.of("11988887777"));
        store.activateProForDays(30, Instant.parse("2026-11-01T12:00:00Z"));
        when(storeRepository.findById(store.getId())).thenReturn(Optional.of(store));
        when(productRepository.countByStoreId(store.getId())).thenReturn(12L);

        ManageCatalogUseCase.SaveProductCommand cmd = new ManageCatalogUseCase.SaveProductCommand(
                null, "Produto 13", "Desc", 1500, null, true, 0
        );

        assertThatThrownBy(() -> service.createProduct(store.getId(), cmd))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("Limite de 10 produtos");
    }

    @Test
    void shouldForbidUpdatingProductFromAnotherStore() {
        UUID storeA = UUID.randomUUID();
        UUID storeB = UUID.randomUUID();
        Product productOfStoreB = Product.create(storeB, null, "Item B", null, Money.ofCents(1000), null, true, 0);
        when(productRepository.findById(productOfStoreB.getId())).thenReturn(Optional.of(productOfStoreB));

        assertThatThrownBy(() -> service.updateProduct(storeA, productOfStoreB.getId(),
                new ManageCatalogUseCase.SaveProductCommand(null, "Hack", null, 100, null, true, 0)))
                .isInstanceOf(ForbiddenOperationException.class);
    }
}
