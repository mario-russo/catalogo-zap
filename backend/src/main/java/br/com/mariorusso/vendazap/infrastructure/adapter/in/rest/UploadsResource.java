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
        String contentType = Files.probeContentType(filePath);
        CacheControl cc = new CacheControl();
        cc.setMaxAge(2592000);
        return Response.ok(filePath.toFile())
                .type(contentType != null ? contentType : "application/octet-stream")
                .cacheControl(cc)
                .build();
    }
}
