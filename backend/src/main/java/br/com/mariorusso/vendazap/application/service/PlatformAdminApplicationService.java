package br.com.mariorusso.vendazap.application.service;

import br.com.mariorusso.vendazap.domain.exception.ResourceNotFoundException;
import br.com.mariorusso.vendazap.domain.model.PlatformOverview;
import br.com.mariorusso.vendazap.domain.model.PlatformStoreSummary;
import br.com.mariorusso.vendazap.domain.model.Store;
import br.com.mariorusso.vendazap.domain.pagination.PageQuery;
import br.com.mariorusso.vendazap.domain.pagination.PageResult;
import br.com.mariorusso.vendazap.domain.port.in.PlatformAdminUseCase;
import br.com.mariorusso.vendazap.domain.port.out.StoreRepository;
import br.com.mariorusso.vendazap.domain.port.out.TransactionPort;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

public final class PlatformAdminApplicationService implements PlatformAdminUseCase {

    private static final Set<String> VALID_FILTERS = Set.of("ALL", "PRO_ACTIVE", "EXPIRING_SOON", "EXPIRED", "FREE");

    private final StoreRepository storeRepository;
    private final TransactionPort transactionPort;
    private final Clock clock;

    public PlatformAdminApplicationService(
            StoreRepository storeRepository,
            TransactionPort transactionPort,
            Clock clock
    ) {
        this.storeRepository = storeRepository;
        this.transactionPort = transactionPort;
        this.clock = clock;
    }

    @Override
    public PlatformOverview getOverview() {
        Instant now = clock.instant();
        Instant warningThreshold = now.plus(Duration.ofDays(Store.RENEWAL_WARNING_DAYS));
        return storeRepository.getPlatformOverview(now, warningThreshold);
    }

    @Override
    public PageResult<PlatformStoreSummary> listStores(String search, String filter, PageQuery pageQuery) {
        Instant now = clock.instant();
        Instant warningThreshold = now.plus(Duration.ofDays(Store.RENEWAL_WARNING_DAYS));
        String normalizedSearch = normalizeSearch(search);
        String normalizedFilter = normalizeFilter(filter);
        return storeRepository.findPlatformStores(normalizedSearch, normalizedFilter, now, warningThreshold, pageQuery);
    }

    @Override
    public Store activatePro(UUID storeId, Integer days) {
        return transactionPort.runInTransaction(() -> {
            Store store = storeRepository.findById(storeId)
                    .orElseThrow(() -> new ResourceNotFoundException("Loja não encontrada."));
            if (days == null) {
                store.activateProLifetime();
            } else {
                store.activateProForDays(days, clock.instant());
            }
            return storeRepository.save(store);
        });
    }

    @Override
    public Store downgradeToFree(UUID storeId) {
        return transactionPort.runInTransaction(() -> {
            Store store = storeRepository.findById(storeId)
                    .orElseThrow(() -> new ResourceNotFoundException("Loja não encontrada."));
            store.downgradeToFree();
            return storeRepository.save(store);
        });
    }

    private static String normalizeSearch(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        String trimmed = raw.trim();
        return trimmed.length() > 80 ? trimmed.substring(0, 80) : trimmed;
    }

    private static String normalizeFilter(String raw) {
        if (raw == null || raw.isBlank()) {
            return "ALL";
        }
        String upper = raw.trim().toUpperCase(Locale.ROOT);
        return VALID_FILTERS.contains(upper) ? upper : "ALL";
    }
}
