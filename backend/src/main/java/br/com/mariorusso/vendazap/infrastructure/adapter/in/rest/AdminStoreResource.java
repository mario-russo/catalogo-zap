package br.com.mariorusso.vendazap.infrastructure.adapter.in.rest;

import br.com.mariorusso.vendazap.domain.exception.InvalidDomainValueException;
import br.com.mariorusso.vendazap.domain.model.DashboardMetrics;
import br.com.mariorusso.vendazap.domain.model.Store;
import br.com.mariorusso.vendazap.domain.port.in.ManageStoreUseCase;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.jboss.resteasy.reactive.RestForm;
import org.jboss.resteasy.reactive.multipart.FileUpload;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;

@Path("/api/admin")
@Produces(MediaType.APPLICATION_JSON)
@RolesAllowed("MERCHANT")
public class AdminStoreResource {

    @Inject
    ManageStoreUseCase manageStoreUseCase;

    @Inject
    AuthenticatedStoreContext storeContext;

    @GET
    @Path("/store")
    public RestDtos.StoreResponse getStore() {
        Store store = manageStoreUseCase.getStore(storeContext.currentStoreId());
        return RestDtos.StoreResponse.from(store);
    }

    @PUT
    @Path("/store")
    @Consumes(MediaType.APPLICATION_JSON)
    public RestDtos.StoreResponse updateStore(@Valid RestDtos.UpdateStoreRequest request) {
        Store updated = manageStoreUseCase.updateStore(
                storeContext.currentStoreId(),
                new ManageStoreUseCase.UpdateStoreCommand(
                        request.name(),
                        request.slug(),
                        request.whatsapp(),
                        request.description(),
                        request.logoUrl(),
                        request.primaryColor(),
                        request.deliveryFeeCents(),
                        request.pixKey(),
                        request.open()
                )
        );
        return RestDtos.StoreResponse.from(updated);
    }

    @GET
    @Path("/dashboard")
    public RestDtos.DashboardResponse getDashboard() {
        DashboardMetrics metrics = manageStoreUseCase.getDashboard(storeContext.currentStoreId());
        return RestDtos.DashboardResponse.from(metrics);
    }

    private static final long MAX_UPLOAD_BYTES = 5L * 1024 * 1024;

    @POST
    @Path("/uploads")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    public RestDtos.UploadResponse uploadImage(@RestForm("file") FileUpload file) {
        if (file == null || file.uploadedFile() == null) {
            throw new InvalidDomainValueException("Arquivo de imagem é obrigatório.");
        }
        if (file.size() <= 0) {
            throw new InvalidDomainValueException("Arquivo de imagem vazio.");
        }
        if (file.size() > MAX_UPLOAD_BYTES) {
            throw new InvalidDomainValueException("Imagem excede o tamanho máximo permitido de 5MB.");
        }
        try {
            byte[] bytes = Files.readAllBytes(file.uploadedFile());
            String url = manageStoreUseCase.uploadImage(
                    storeContext.currentStoreId(),
                    file.fileName(),
                    file.contentType(),
                    bytes
            );
            return new RestDtos.UploadResponse(url);
        } catch (IOException e) {
            throw new UncheckedIOException("Erro ao ler arquivo enviado.", e);
        }
    }
}
