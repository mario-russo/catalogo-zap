package br.com.mariorusso.vendazap.infrastructure.adapter.in.rest;

import br.com.mariorusso.vendazap.domain.model.Category;
import br.com.mariorusso.vendazap.domain.model.Product;
import br.com.mariorusso.vendazap.domain.pagination.PageQuery;
import br.com.mariorusso.vendazap.domain.pagination.PageResult;
import br.com.mariorusso.vendazap.domain.port.in.ManageCatalogUseCase;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;
import java.util.UUID;

@Path("/api/admin")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@RolesAllowed("MERCHANT")
public class AdminCatalogResource {

    @Inject
    ManageCatalogUseCase catalogUseCase;

    @Inject
    AuthenticatedStoreContext storeContext;

    @GET
    @Path("/categories")
    public List<RestDtos.CategoryResponse> listCategories() {
        return catalogUseCase.listCategories(storeContext.currentStoreId())
                .stream()
                .map(RestDtos.CategoryResponse::from)
                .toList();
    }

    @POST
    @Path("/categories")
    public Response createCategory(@Valid RestDtos.CategoryRequest request) {
        Category created = catalogUseCase.createCategory(
                storeContext.currentStoreId(), request.name(), request.sortOrder()
        );
        return Response.status(Response.Status.CREATED)
                .entity(RestDtos.CategoryResponse.from(created))
                .build();
    }

    @PUT
    @Path("/categories/{id}")
    public RestDtos.CategoryResponse updateCategory(
            @PathParam("id") UUID categoryId,
            @Valid RestDtos.CategoryRequest request
    ) {
        Category updated = catalogUseCase.updateCategory(
                storeContext.currentStoreId(), categoryId, request.name(), request.sortOrder()
        );
        return RestDtos.CategoryResponse.from(updated);
    }

    @DELETE
    @Path("/categories/{id}")
    public Response deleteCategory(@PathParam("id") UUID categoryId) {
        catalogUseCase.deleteCategory(storeContext.currentStoreId(), categoryId);
        return Response.noContent().build();
    }

    @GET
    @Path("/products")
    public RestDtos.PageResponse<RestDtos.ProductResponse> listProducts(
            @QueryParam("categoryId") UUID categoryId,
            @QueryParam("search") String search,
            @QueryParam("page") Integer page,
            @QueryParam("size") Integer size
    ) {
        PageResult<Product> result = catalogUseCase.listProducts(
                storeContext.currentStoreId(),
                categoryId,
                search,
                PageQuery.of(page, size)
        );
        return RestDtos.PageResponse.from(result.map(RestDtos.ProductResponse::from));
    }

    @POST
    @Path("/products")
    public Response createProduct(@Valid RestDtos.ProductRequest request) {
        Product created = catalogUseCase.createProduct(
                storeContext.currentStoreId(),
                toCommand(request)
        );
        return Response.status(Response.Status.CREATED)
                .entity(RestDtos.ProductResponse.from(created))
                .build();
    }

    @PUT
    @Path("/products/{id}")
    public RestDtos.ProductResponse updateProduct(
            @PathParam("id") UUID productId,
            @Valid RestDtos.ProductRequest request
    ) {
        Product updated = catalogUseCase.updateProduct(
                storeContext.currentStoreId(),
                productId,
                toCommand(request)
        );
        return RestDtos.ProductResponse.from(updated);
    }

    @DELETE
    @Path("/products/{id}")
    public Response deleteProduct(@PathParam("id") UUID productId) {
        catalogUseCase.deleteProduct(storeContext.currentStoreId(), productId);
        return Response.noContent().build();
    }

    private static ManageCatalogUseCase.SaveProductCommand toCommand(RestDtos.ProductRequest r) {
        return new ManageCatalogUseCase.SaveProductCommand(
                r.categoryId(),
                r.name(),
                r.description(),
                r.priceCents(),
                r.imageUrl(),
                r.available(),
                r.sortOrder()
        );
    }
}
