package br.com.mariorusso.vendazap.infrastructure.adapter.out.storage;

import br.com.mariorusso.vendazap.domain.exception.InvalidDomainValueException;
import br.com.mariorusso.vendazap.domain.port.out.FileStoragePort;
import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

@ApplicationScoped
public class LocalFileStorageAdapter implements FileStoragePort {

    private final Path rootDir;

    public LocalFileStorageAdapter(@ConfigProperty(name = "vendazap.storage.dir", defaultValue = "uploads") String storageDir) {
        this.rootDir = Path.of(storageDir).toAbsolutePath().normalize();
    }

    @Override
    public String storeImage(UUID storeId, String originalFilename, String contentType, byte[] data) {
        String ext = extensionFromContentType(contentType);
        String filename = UUID.randomUUID() + "." + ext;
        Path storeDir = rootDir.resolve(storeId.toString()).normalize();
        Path target = storeDir.resolve(filename).normalize();

        if (!target.startsWith(rootDir)) {
            throw new InvalidDomainValueException("Caminho de arquivo inválido.");
        }

        try {
            Files.createDirectories(storeDir);
            Files.write(target, data);
        } catch (IOException e) {
            throw new UncheckedIOException("Erro ao salvar imagem no armazenamento local.", e);
        }

        return "/uploads/" + storeId + "/" + filename;
    }

    public Path resolveForRead(String storeId, String filename) {
        Path path = rootDir.resolve(storeId).resolve(filename).normalize();
        if (!path.startsWith(rootDir)) {
            throw new InvalidDomainValueException("Caminho inválido.");
        }
        return path;
    }

    private static String extensionFromContentType(String contentType) {
        return switch (contentType) {
            case "image/png" -> "png";
            case "image/webp" -> "webp";
            case "image/jpeg", "image/jpg" -> "jpg";
            default -> throw new InvalidDomainValueException("Tipo de imagem não suportado: " + contentType);
        };
    }
}
