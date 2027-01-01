package br.com.mariorusso.vendazap.infrastructure.adapter.in.rest;

import br.com.mariorusso.vendazap.domain.port.in.ManageSubscriptionUseCase;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Path("/api/admin/subscription")
@Produces(MediaType.APPLICATION_JSON)
@RolesAllowed("MERCHANT")
public class AdminSubscriptionResource {

    @Inject
    ManageSubscriptionUseCase manageSubscriptionUseCase;

    @Inject
    AuthenticatedStoreContext storeContext;

    @GET
    public RestDtos.SubscriptionInfoResponse getSubscription() {
        return RestDtos.SubscriptionInfoResponse.from(
                manageSubscriptionUseCase.getSubscriptionInfo(storeContext.currentStoreId())
        );
    }

    @POST
    @Path("/pix")
    @Consumes(MediaType.APPLICATION_JSON)
    public RestDtos.UpgradePixResponse generateUpgradePix(@Valid RestDtos.UpgradePixRequest request) {
        return RestDtos.UpgradePixResponse.from(
                manageSubscriptionUseCase.generateUpgradePix(storeContext.currentStoreId(), request.cycle())
        );
    }
}
