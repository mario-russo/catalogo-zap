package br.com.mariorusso.vendazap.infrastructure.adapter.in.rest;

import br.com.mariorusso.vendazap.domain.model.Order;
import br.com.mariorusso.vendazap.domain.pagination.PageQuery;
import br.com.mariorusso.vendazap.domain.pagination.PageResult;
import br.com.mariorusso.vendazap.domain.port.in.ManageOrdersUseCase;
import br.com.mariorusso.vendazap.domain.vo.OrderStatus;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;

import java.util.UUID;

@Path("/api/admin/orders")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@RolesAllowed("MERCHANT")
public class AdminOrderResource {

    @Inject
    ManageOrdersUseCase ordersUseCase;

    @Inject
    AuthenticatedStoreContext storeContext;

    @GET
    public RestDtos.PageResponse<RestDtos.OrderResponse> listOrders(
            @QueryParam("status") OrderStatus status,
            @QueryParam("page") Integer page,
            @QueryParam("size") Integer size
    ) {
        PageResult<Order> result = ordersUseCase.listOrders(
                storeContext.currentStoreId(),
                status,
                PageQuery.of(page, size)
        );
        return RestDtos.PageResponse.from(result.map(RestDtos.OrderResponse::from));
    }

    @GET
    @Path("/{id}")
    public RestDtos.OrderResponse getOrder(@PathParam("id") UUID orderId) {
        return RestDtos.OrderResponse.from(ordersUseCase.getOrder(storeContext.currentStoreId(), orderId));
    }

    @PATCH
    @Path("/{id}/status")
    public RestDtos.OrderResponse updateStatus(
            @PathParam("id") UUID orderId,
            @Valid RestDtos.UpdateOrderStatusRequest request
    ) {
        Order updated = ordersUseCase.updateOrderStatus(
                storeContext.currentStoreId(), orderId, request.status()
        );
        return RestDtos.OrderResponse.from(updated);
    }
}
