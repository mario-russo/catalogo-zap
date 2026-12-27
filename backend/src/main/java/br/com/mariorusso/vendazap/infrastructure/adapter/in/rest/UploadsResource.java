package br.com.mariorusso.vendazap.infrastructure.adapter.in.rest;

import br.com.mariorusso.vendazap.infrastructure.adapter.out.storage.LocalFileStorageAdapter;
import jakarta.annotation.security.PermitAll;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.core.CacheControl;
import jakarta.ws.rs.core.Response;

import java.io.IOException;
import java.nio.file.Files;
import java.util.Locale;

@Path("/uploads")
@PermitAll
public class UploadsResource {

    @Inject
    LocalFileStorageAdapter storageAdapter;

    @GET
    @Path("/{storeId}/{filename}")
    public Response serveUpload(@PathParam("storeId") String storeId, @PathParam("filename") String filename) throws IOException {
        java.nio.file.Path filePath = storageAdapter.resolveForRead(storeId, filename);
        if (!Files.exists(filePath) || !Files.isRegularFile(filePath)) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        String contentType = resolveContentType(filePath, filename);
        CacheControl cc = new CacheControl();
        cc.setMaxAge(2592000);
        return Response.ok(filePath.toFile())
                .type(contentType)
                .cacheControl(cc)
                .build();
    }

    /**
     * Explicit extension fallback so minimal Native Image containers (without /etc/mime.types)
     * always return the correct image MIME type.
     */
    private static String resolveContentType(java.nio.file.Path filePath, String filename) throws IOException {
        String lower = filename.toLowerCase(Locale.ROOT);
        if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) return "image/jpeg";
        if (lower.endsWith(".png")) return "image/png";
        if (lower.endsWith(".webp")) return "image/webp";
        String probed = Files.probeContentType(filePath);
        return probed != null ? probed : "application/octet-stream";
    }
}
