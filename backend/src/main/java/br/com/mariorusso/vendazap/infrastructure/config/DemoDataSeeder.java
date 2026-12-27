package br.com.mariorusso.vendazap.infrastructure.config;

import br.com.mariorusso.vendazap.domain.model.Category;
import br.com.mariorusso.vendazap.domain.port.in.AuthUseCase;
import br.com.mariorusso.vendazap.domain.port.in.ManageCatalogUseCase;
import br.com.mariorusso.vendazap.domain.port.in.ManageStoreUseCase;
import br.com.mariorusso.vendazap.domain.port.out.StoreRepository;
import br.com.mariorusso.vendazap.domain.vo.Slug;
import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.util.UUID;

@ApplicationScoped
public class DemoDataSeeder {

    @ConfigProperty(name = "vendazap.seed-demo", defaultValue = "false")
    boolean seedDemo;

    @Inject StoreRepository storeRepository;
    @Inject AuthUseCase authUseCase;
    @Inject ManageStoreUseCase manageStoreUseCase;
    @Inject ManageCatalogUseCase manageCatalogUseCase;

    void onStart(@Observes StartupEvent event) {
        if (!seedDemo || storeRepository.existsBySlug(Slug.of("doceria-demo"))) {
            return;
        }

        AuthUseCase.AuthResult created = authUseCase.register(new AuthUseCase.RegisterCommand(
                "Ana Confeiteira",
                "demo@vendazap.com.br",
                "demo1234",
                "Doceria da Ana",
                "doceria-demo",
                "11999998888"
        ));

        UUID storeId = created.store().getId();
        manageStoreUseCase.updateStore(storeId, new ManageStoreUseCase.UpdateStoreCommand(
                "Doceria da Ana",
                "doceria-demo",
                "11999998888",
                "Bolos de pote, brownies artesanais e doces feitos no dia. Peça direto pelo WhatsApp!",
                null,
                "#059669",
                600L,
                "demo@vendazap.com.br",
                true
        ));

        Category bolos = manageCatalogUseCase.createCategory(storeId, "Bolos de Pote", 1);
        Category brownies = manageCatalogUseCase.createCategory(storeId, "Brownies & Doces", 2);
        Category bebidas = manageCatalogUseCase.createCategory(storeId, "Bebidas", 3);

        manageCatalogUseCase.createProduct(storeId, new ManageCatalogUseCase.SaveProductCommand(
                bolos.getId(), "Bolo de Pote Ninho com Nutella", "Massa fofinha de chocolate, creme de Ninho e Nutella original.", 1600, null, true, 1
        ));
        manageCatalogUseCase.createProduct(storeId, new ManageCatalogUseCase.SaveProductCommand(
                bolos.getId(), "Bolo de Pote Morango com Chantininho", "Pão de ló molhadinho, morangos frescos e chantininho leve.", 1500, null, true, 2
        ));
        manageCatalogUseCase.createProduct(storeId, new ManageCatalogUseCase.SaveProductCommand(
                bolos.getId(), "Bolo de Pote Prestígio", "Recheio cremoso de coco fresco com ganache meio amargo.", 1400, null, true, 3
        ));
        manageCatalogUseCase.createProduct(storeId, new ManageCatalogUseCase.SaveProductCommand(
                brownies.getId(), "Brownie Recheado de Doce de Leite", "Casquinha crocante, interior úmido e doce de leite artesanal.", 1200, null, true, 1
        ));
        manageCatalogUseCase.createProduct(storeId, new ManageCatalogUseCase.SaveProductCommand(
                brownies.getId(), "Caixa com 6 Brigadeiros Gourmet", "Chocolate belga ao leite, Ninho e pistache.", 2400, null, true, 2
        ));
        manageCatalogUseCase.createProduct(storeId, new ManageCatalogUseCase.SaveProductCommand(
                bebidas.getId(), "Café Gelado Cremoso 300ml", "Espresso com leite cremoso e toque de caramelo.", 1100, null, true, 1
        ));
    }
}
