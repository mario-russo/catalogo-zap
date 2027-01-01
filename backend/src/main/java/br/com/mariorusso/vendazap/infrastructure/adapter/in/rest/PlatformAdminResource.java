package br.com.mariorusso.vendazap.infrastructure.adapter.in.rest;

import br.com.mariorusso.vendazap.domain.exception.ForbiddenOperationException;
import br.com.mariorusso.vendazap.domain.exception.InvalidDomainValueException;
import br.com.mariorusso.vendazap.domain.model.Store;
import br.com.mariorusso.vendazap.domain.pagination.PageQuery;
import br.com.mariorusso.vendazap.domain.port.in.PlatformAdminUseCase;
import br.com.mariorusso.vendazap.domain.port.out.PlatformAdminPolicy;
import br.com.mariorusso.vendazap.domain.vo.Email;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.jwt.JsonWebToken;
import org.jboss.logging.Logger;

import java.util.UUID;

@Path("/api/platform")
@Produces(MediaType.APPLICATION_JSON)
@RolesAllowed("SUPER_ADMIN")
public class PlatformAdminResource {

    private static final Logger LOG = Logger.getLogger(PlatformAdminResource.class);

    @Inject
    PlatformAdminUseCase platformAdminUseCase;

    @Inject
    PlatformAdminPolicy platformAdminPolicy;

    @Inject
    JsonWebToken jwt;

    @GET
    @Path("/overview")
    public RestDtos.PlatformOverviewResponse getOverview() {
        requireActiveSuperAdminEmail();
        return RestDtos.PlatformOverviewResponse.from(platformAdminUseCase.getOverview());
    }

    @GET
    @Path("/stores")
    public RestDtos.PageResponse<RestDtos.PlatformStoreResponse> listStores(
            @QueryParam("search") String search,
            @QueryParam("filter") String filter,
            @QueryParam("page") Integer page,
            @QueryParam("size") Integer size
    ) {
        requireActiveSuperAdminEmail();
        return RestDtos.PageResponse.from(
                platformAdminUseCase.listStores(search, filter, PageQuery.of(page, size))
                        .map(RestDtos.PlatformStoreResponse::from)
        );
    }

    @POST
    @Path("/stores/{storeId}/activate-pro")
    @Consumes(MediaType.APPLICATION_JSON)
    public RestDtos.StoreResponse activatePro(
            @PathParam("storeId") UUID storeId,
            @Valid RestDtos.ActivateProRequest request
    ) {
        String adminEmail = requireActiveSuperAdminEmail();
        Integer days = request == null ? null : request.days();
        Store updated = platformAdminUseCase.activatePro(storeId, days);
        LOG.infof(
                "AUDIT superAdmin=%s action=ACTIVATE_PRO storeId=%s slug=%s days=%s expiresAt=%s",
                adminEmail, storeId, updated.getSlug().value(), days == null ? "LIFETIME" : days, updated.getPlanExpiresAt()
        );
        return RestDtos.StoreResponse.from(updated);
    }

    @POST
    @Path("/stores/{storeId}/downgrade")
    public RestDtos.StoreResponse downgradeToFree(@PathParam("storeId") UUID storeId) {
        String adminEmail = requireActiveSuperAdminEmail();
        Store updated = platformAdminUseCase.downgradeToFree(storeId);
        LOG.infof(
                "AUDIT superAdmin=%s action=DOWNGRADE_FREE storeId=%s slug=%s",
                adminEmail, storeId, updated.getSlug().value()
        );
        return RestDtos.StoreResponse.from(updated);
    }

    private String requireActiveSuperAdminEmail() {
        String rawEmail = jwt.getName();
        if (rawEmail == null || rawEmail.isBlank()) {
            throw new ForbiddenOperationException("Acesso restrito a administradores da plataforma.");
        }
        try {
            Email email = Email.of(rawEmail);
            if (!platformAdminPolicy.isSuperAdmin(email)) {
                throw new ForbiddenOperationException("Acesso restrito a administradores da plataforma.");
            }
            return email.value();
        } catch (InvalidDomainValueException ex) {
            throw new ForbiddenOperationException("Acesso restrito a administradores da plataforma.");
        }
    }
}
