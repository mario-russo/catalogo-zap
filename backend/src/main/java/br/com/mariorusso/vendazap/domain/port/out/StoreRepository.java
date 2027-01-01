package br.com.mariorusso.vendazap.domain.port.out;

import br.com.mariorusso.vendazap.domain.model.PlatformOverview;
import br.com.mariorusso.vendazap.domain.model.PlatformStoreSummary;
import br.com.mariorusso.vendazap.domain.model.Store;
import br.com.mariorusso.vendazap.domain.pagination.PageQuery;
import br.com.mariorusso.vendazap.domain.pagination.PageResult;
import br.com.mariorusso.vendazap.domain.vo.Slug;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface StoreRepository {
    Store save(Store store);
    Optional<Store> findById(UUID id);
    Optional<Store> findByOwnerId(UUID ownerId);
    Optional<Store> findBySlug(Slug slug);
    boolean existsBySlug(Slug slug);
    boolean existsBySlugExcludingStore(Slug slug, UUID excludedStoreId);
    PlatformOverview getPlatformOverview(Instant now, Instant warningThreshold);
    PageResult<PlatformStoreSummary> findPlatformStores(
            String search,
            String filter,
            Instant now,
            Instant warningThreshold,
            PageQuery pageQuery
    );
}
