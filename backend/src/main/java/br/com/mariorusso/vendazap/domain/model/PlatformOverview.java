package br.com.mariorusso.vendazap.domain.model;

public record PlatformOverview(
        long totalStores,
        long activeProStores,
        long expiringSoonStores,
        long freeStores
) {}
