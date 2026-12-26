package br.com.mariorusso.vendazap.domain.port.out;

import br.com.mariorusso.vendazap.domain.model.Category;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CategoryRepository {
    Category save(Category category);
    Optional<Category> findById(UUID id);
    List<Category> findAllByStoreId(UUID storeId);
    void deleteById(UUID id);
}
