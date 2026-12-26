package br.com.mariorusso.vendazap.domain.port.in;

import br.com.mariorusso.vendazap.domain.model.Category;
import br.com.mariorusso.vendazap.domain.model.Product;
import br.com.mariorusso.vendazap.domain.pagination.PageQuery;
import br.com.mariorusso.vendazap.domain.pagination.PageResult;

import java.util.List;
import java.util.UUID;

public interface ManageCatalogUseCase {

    List<Category> listCategories(UUID storeId);

    Category createCategory(UUID storeId, String name, int sortOrder);

    Category updateCategory(UUID storeId, UUID categoryId, String name, int sortOrder);

    void deleteCategory(UUID storeId, UUID categoryId);

    PageResult<Product> listProducts(UUID storeId, UUID categoryId, String search, PageQuery pageQuery);

    Product createProduct(UUID storeId, SaveProductCommand command);

    Product updateProduct(UUID storeId, UUID productId, SaveProductCommand command);

    void deleteProduct(UUID storeId, UUID productId);

    record SaveProductCommand(
            UUID categoryId,
            String name,
            String description,
            long priceCents,
            String imageUrl,
            boolean available,
            int sortOrder
    ) {}
}
