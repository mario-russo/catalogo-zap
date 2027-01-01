package br.com.mariorusso.vendazap.application.service;

import br.com.mariorusso.vendazap.domain.exception.InvalidDomainValueException;
import br.com.mariorusso.vendazap.domain.exception.ResourceNotFoundException;
import br.com.mariorusso.vendazap.domain.model.Category;
import br.com.mariorusso.vendazap.domain.model.Product;
import br.com.mariorusso.vendazap.domain.model.Store;
import br.com.mariorusso.vendazap.domain.pagination.PageQuery;
import br.com.mariorusso.vendazap.domain.pagination.PageResult;
import br.com.mariorusso.vendazap.domain.port.in.ManageCatalogUseCase;
import br.com.mariorusso.vendazap.domain.port.out.CategoryRepository;
import br.com.mariorusso.vendazap.domain.port.out.ProductRepository;
import br.com.mariorusso.vendazap.domain.port.out.StoreRepository;
import br.com.mariorusso.vendazap.domain.port.out.TransactionPort;
import br.com.mariorusso.vendazap.domain.vo.Money;

import java.time.Clock;
import java.util.List;
import java.util.UUID;

public final class ManageCatalogApplicationService implements ManageCatalogUseCase {

    private final StoreRepository storeRepository;
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final TransactionPort transactionPort;
    private final Clock clock;

    public ManageCatalogApplicationService(
            StoreRepository storeRepository,
            CategoryRepository categoryRepository,
            ProductRepository productRepository,
            TransactionPort transactionPort,
            Clock clock
    ) {
        this.storeRepository = storeRepository;
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
        this.transactionPort = transactionPort;
        this.clock = clock;
    }

    @Override
    public List<Category> listCategories(UUID storeId) {
        return categoryRepository.findAllByStoreId(storeId);
    }

    @Override
    public Category createCategory(UUID storeId, String name, int sortOrder) {
        return transactionPort.runInTransaction(() -> {
            requireStore(storeId);
            Category category = Category.create(storeId, name, sortOrder);
            return categoryRepository.save(category);
        });
    }

    @Override
    public Category updateCategory(UUID storeId, UUID categoryId, String name, int sortOrder) {
        return transactionPort.runInTransaction(() -> {
            Category category = categoryRepository.findById(categoryId)
                    .orElseThrow(() -> new ResourceNotFoundException("Categoria não encontrada."));
            category.assertBelongsTo(storeId);
            category.update(name, sortOrder);
            return categoryRepository.save(category);
        });
    }

    @Override
    public void deleteCategory(UUID storeId, UUID categoryId) {
        transactionPort.runInTransaction(() -> {
            Category category = categoryRepository.findById(categoryId)
                    .orElseThrow(() -> new ResourceNotFoundException("Categoria não encontrada."));
            category.assertBelongsTo(storeId);
            productRepository.clearCategoryReferences(storeId, categoryId);
            categoryRepository.deleteById(categoryId);
        });
    }

    @Override
    public PageResult<Product> listProducts(UUID storeId, UUID categoryId, String search, PageQuery pageQuery) {
        return productRepository.findPageByStore(storeId, categoryId, normalizeSearch(search), false, pageQuery);
    }

    @Override
    public Product createProduct(UUID storeId, SaveProductCommand command) {
        if (command == null) {
            throw new InvalidDomainValueException("Dados do produto são obrigatórios.");
        }
        return transactionPort.runInTransaction(() -> {
            Store store = requireStore(storeId);
            long currentCount = productRepository.countByStoreId(storeId);
            store.assertCanAddProduct(currentCount, clock.instant());

            validateCategoryOwnership(storeId, command.categoryId());

            Product product = Product.create(
                    storeId,
                    command.categoryId(),
                    command.name(),
                    command.description(),
                    Money.ofCents(command.priceCents()),
                    command.imageUrl(),
                    command.available(),
                    command.sortOrder()
            );
            return productRepository.save(product);
        });
    }

    @Override
    public Product updateProduct(UUID storeId, UUID productId, SaveProductCommand command) {
        if (command == null) {
            throw new InvalidDomainValueException("Dados do produto são obrigatórios.");
        }
        return transactionPort.runInTransaction(() -> {
            Product product = productRepository.findById(productId)
                    .orElseThrow(() -> new ResourceNotFoundException("Produto não encontrado."));
            product.assertBelongsTo(storeId);
            validateCategoryOwnership(storeId, command.categoryId());

            product.update(
                    command.categoryId(),
                    command.name(),
                    command.description(),
                    Money.ofCents(command.priceCents()),
                    command.imageUrl(),
                    command.available(),
                    command.sortOrder()
            );
            return productRepository.save(product);
        });
    }

    @Override
    public void deleteProduct(UUID storeId, UUID productId) {
        transactionPort.runInTransaction(() -> {
            Product product = productRepository.findById(productId)
                    .orElseThrow(() -> new ResourceNotFoundException("Produto não encontrado."));
            product.assertBelongsTo(storeId);
            productRepository.deleteById(productId);
        });
    }

    private Store requireStore(UUID storeId) {
        return storeRepository.findById(storeId)
                .orElseThrow(() -> new ResourceNotFoundException("Loja não encontrada."));
    }

    private void validateCategoryOwnership(UUID storeId, UUID categoryId) {
        if (categoryId == null) {
            return;
        }
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Categoria informada não encontrada."));
        category.assertBelongsTo(storeId);
    }

    private static String normalizeSearch(String search) {
        if (search == null || search.isBlank()) {
            return null;
        }
        String trimmed = search.trim();
        return trimmed.length() > 80 ? trimmed.substring(0, 80) : trimmed;
    }
}
