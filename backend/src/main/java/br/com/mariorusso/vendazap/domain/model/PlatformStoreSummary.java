package br.com.mariorusso.vendazap.domain.model;

import br.com.mariorusso.vendazap.domain.vo.Plan;

import java.time.Instant;
import java.util.UUID;

public record PlatformStoreSummary(
        UUID storeId,
        String storeName,
        String slug,
        String whatsapp,
        String ownerName,
        String ownerEmail,
        Plan storedPlan,
        Plan effectivePlan,
        Instant planExpiresAt,
        boolean proExpired,
        boolean expiringSoon,
        Integer daysUntilExpiration,
        long productsCount,
        Instant createdAt
) {}
