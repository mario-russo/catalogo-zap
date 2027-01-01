package br.com.mariorusso.vendazap.infrastructure.adapter.in.rest;

import br.com.mariorusso.vendazap.domain.model.Store;
import br.com.mariorusso.vendazap.domain.pagination.PageQuery;
import br.com.mariorusso.vendazap.domain.port.in.StorefrontUseCase;
import jakarta.annotation.security.PermitAll;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.CacheControl;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.UriInfo;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.jboss.resteasy.reactive.RestResponse;

import java.util.UUID;

@Path("/api/public")
@PermitAll
public class PublicStorefrontResource {

    @Inject
    StorefrontUseCase storefrontUseCase;

    @ConfigProperty(name = "vendazap.public.base-url", defaultValue = "")
    String configuredPublicBaseUrl;

    @GET
    @Path("/stores/{slug}")
    @Produces(MediaType.APPLICATION_JSON)
    public RestResponse<RestDtos.StorefrontCatalogResponse> getCatalog(
            @PathParam("slug") String slug,
            @QueryParam("categoryId") UUID categoryId,
            @QueryParam("search") String search,
            @QueryParam("page") Integer page,
            @QueryParam("size") Integer size
    ) {
        StorefrontUseCase.StorefrontCatalog catalog = storefrontUseCase.getPublicCatalog(
                slug, categoryId, search, PageQuery.of(page, size)
        );
        CacheControl cc = new CacheControl();
        cc.setMaxAge(15);
        return RestResponse.ResponseBuilder
                .ok(RestDtos.StorefrontCatalogResponse.from(catalog))
                .cacheControl(cc)
                .build();
    }

    @POST
    @Path("/stores/{slug}/orders")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public RestResponse<RestDtos.PlacedOrderResponse> placeOrder(
            @PathParam("slug") String slug,
            @HeaderParam("Idempotency-Key") String idempotencyKey,
            @Valid RestDtos.PlaceOrderRequest request
    ) {
        StorefrontUseCase.PlacedOrderResult result = storefrontUseCase.placeOrder(
                slug,
                new StorefrontUseCase.PlaceOrderCommand(
                        request.customerName(),
                        request.customerPhone(),
                        request.deliveryType(),
                        request.address(),
                        request.paymentMethod(),
                        request.changeForCents(),
                        request.notes(),
                        request.items().stream()
                                .map(i -> new StorefrontUseCase.PlaceOrderItemCommand(i.productId(), i.quantity(), i.notes()))
                                .toList(),
                        idempotencyKey
                )
        );
        return RestResponse.status(RestResponse.Status.CREATED, RestDtos.PlacedOrderResponse.from(result));
    }

    @GET
    @Path("/og/{slug}")
    @Produces(MediaType.TEXT_HTML + ";charset=UTF-8")
    public RestResponse<String> getOpenGraphPreview(@PathParam("slug") String slug, @Context UriInfo uriInfo) {
        Store store = storefrontUseCase.getStoreHeader(slug);
        String baseUrl = resolveTrustedBaseUrl(uriInfo);
        String siteName = escapeHtml(store.getName());
        String title = escapeHtml(store.getName() + " — Catálogo Online");
        String description = escapeHtml(store.getDescription() != null
                ? store.getDescription()
                : "Faça seu pedido online direto pelo WhatsApp!");
        String storeUrl = escapeHtml(baseUrl + "/loja/" + store.getSlug().value());

        String imageTags = "";
        if (store.getLogoUrl() != null) {
            String imageUrl = escapeHtml(baseUrl + store.getLogoUrl());
            String mimeType = detectImageMimeType(store.getLogoUrl());
            imageTags = """
                      <meta property="og:image" content="%s"/>
                      <meta property="og:image:secure_url" content="%s"/>
                      <meta property="og:image:type" content="%s"/>
                      <meta property="og:image:width" content="512"/>
                      <meta property="og:image:height" content="512"/>
                      <meta name="twitter:card" content="summary_large_image"/>
                      <meta name="twitter:image" content="%s"/>
                    """.formatted(imageUrl, imageUrl, mimeType, imageUrl);
        }

        String html = """
                <!doctype html>
                <html lang="pt-BR">
                <head>
                  <meta charset="utf-8"/>
                  <title>%s</title>
                  <meta name="description" content="%s"/>
                  <meta property="og:site_name" content="%s"/>
                  <meta property="og:type" content="website"/>
                  <meta property="og:title" content="%s"/>
                  <meta property="og:description" content="%s"/>
                  <meta property="og:url" content="%s"/>
                  <meta name="twitter:title" content="%s"/>
                  <meta name="twitter:description" content="%s"/>
                %s</head>
                <body><a href="%s">%s</a></body>
                </html>
                """.formatted(title, description, siteName, title, description, storeUrl, title, description, imageTags, storeUrl, title);

        return RestResponse.ok(html);
    }

    private String resolveTrustedBaseUrl(UriInfo uriInfo) {
        if (configuredPublicBaseUrl != null && !configuredPublicBaseUrl.isBlank()) {
            return configuredPublicBaseUrl.trim().replaceAll("/+$", "");
        }
        return uriInfo.getBaseUri().toString().replaceAll("/+$", "");
    }

    private static String detectImageMimeType(String url) {
        String lower = url.toLowerCase();
        if (lower.endsWith(".png")) return "image/png";
        if (lower.endsWith(".webp")) return "image/webp";
        return "image/jpeg";
    }

    private static String escapeHtml(String input) {
        return input
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }
}
