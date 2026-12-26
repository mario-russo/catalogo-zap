package br.com.mariorusso.vendazap.domain.port.out;

import br.com.mariorusso.vendazap.domain.model.Product;
import br.com.mariorusso.vendazap.domain.pagination.PageQuery;
import br.com.mariorusso.vendazap.domain.pagination.PageResult;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface ProductRepository {
    Product save(Product product);
    Optional<Product> findById(UUID id);
    List<Product> findAllByStoreIdAndIds(UUID storeId, Set<UUID> ids);
    long countByStoreId(UUID storeId);
    PageResult<Product> findPageByStore(
            UUID storeId,
            UUID categoryId,
            String search,
            boolean availableOnly,
            PageQuery pageQuery
    );
    void clearCategoryReferences(UUID storeId, UUID categoryId);
    void deleteById(UUID id);
}
