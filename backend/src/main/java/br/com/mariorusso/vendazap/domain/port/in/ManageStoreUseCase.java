package br.com.mariorusso.vendazap.domain.port.in;

import br.com.mariorusso.vendazap.domain.model.DashboardMetrics;
import br.com.mariorusso.vendazap.domain.model.Store;

import java.util.UUID;

public interface ManageStoreUseCase {

    Store getStore(UUID storeId);

    Store updateStore(UUID storeId, UpdateStoreCommand command);

    String uploadImage(UUID storeId, String originalFilename, String contentType, byte[] data);

    DashboardMetrics getDashboard(UUID storeId);

    record UpdateStoreCommand(
            String name,
            String slug,
            String whatsapp,
            String description,
            String logoUrl,
            String primaryColor,
            long deliveryFeeCents,
            String pixKey,
            boolean open
    ) {}
}
