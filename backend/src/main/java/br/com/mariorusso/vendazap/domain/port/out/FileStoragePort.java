package br.com.mariorusso.vendazap.domain.port.out;

import java.util.UUID;

public interface FileStoragePort {
    String storeImage(UUID storeId, String originalFilename, String contentType, byte[] data);
}
