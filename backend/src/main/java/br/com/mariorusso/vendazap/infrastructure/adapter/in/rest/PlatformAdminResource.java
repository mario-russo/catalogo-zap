package br.com.mariorusso.vendazap.infrastructure.adapter.in.rest;

import br.com.mariorusso.vendazap.domain.model.Store;
import br.com.mariorusso.vendazap.domain.pagination.PageQuery;
import br.com.mariorusso.vendazap.domain.port.in.PlatformAdminUseCase;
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

import java.util.UUID;

@Path("/api/platform")
@Produces(MediaType.APPLICATION_JSON)
@RolesAllowed("SUPER_ADMIN")
public class PlatformAdminResource {

    @Inject
    PlatformAdminUseCase platformAdminUseCase;

    @GET
    @Path("/overview")
    public RestDtos.PlatformOverviewResponse getOverview() {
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
        Integer days = request == null ? null : request.days();
        Store updated = platformAdminUseCase.activatePro(storeId, days);
        return RestDtos.StoreResponse.from(updated);
    }

    @POST
    @Path("/stores/{storeId}/downgrade")
    public RestDtos.StoreResponse downgradeToFree(@PathParam("storeId") UUID storeId) {
        Store updated = platformAdminUseCase.downgradeToFree(storeId);
        return RestDtos.StoreResponse.from(updated);
    }
}
