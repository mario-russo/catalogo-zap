package br.com.mariorusso.vendazap.integration;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.startsWith;

@QuarkusTest
class VendaZapIntegrationTest {

    @Test
    void shouldRunCompleteMultiTenantCatalogPaginationAndOrderFlow() {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        String slugA = "loja-alpha-" + suffix;
        String emailA = "alpha-" + suffix + "@test.com";

        // 1. Unauthenticated access to admin endpoint is rejected
        given()
                .when().get("/api/admin/store")
                .then().statusCode(401);

        // 2. Register Merchant A
        String tokenA = given()
                .contentType(ContentType.JSON)
                .body(Map.of(
                        "ownerName", "Ana Alpha",
                        "email", emailA,
                        "password", "secret123",
                        "storeName", "Doceria Alpha",
                        "storeSlug", slugA,
                        "whatsapp", "(11) 98888-7777"
                ))
                .when().post("/api/auth/register")
                .then()
                .statusCode(201)
                .body("accessToken", notNullValue())
                .body("store.slug", equalTo(slugA))
                .body("store.plan", equalTo("FREE"))
                .extract().path("accessToken");

        // 3. Configure Store A (Pix + delivery fee)
        given()
                .header("Authorization", "Bearer " + tokenA)
                .contentType(ContentType.JSON)
                .body(Map.of(
                        "name", "Doceria Alpha",
                        "slug", slugA,
                        "whatsapp", "11988887777",
                        "description", "Doces artesanais feitos no dia",
                        "primaryColor", "#059669",
                        "deliveryFeeCents", 500,
                        "pixKey", "pix@alpha.com.br",
                        "open", true
                ))
                .when().put("/api/admin/store")
                .then()
                .statusCode(200)
                .body("deliveryFeeCents", equalTo(500))
                .body("hasPixConfigured", equalTo(true));

        // 4. Create category & 3 products (1 unavailable)
        String categoryId = given()
                .header("Authorization", "Bearer " + tokenA)
                .contentType(ContentType.JSON)
                .body(Map.of("name", "Bolos", "sortOrder", 1))
                .when().post("/api/admin/categories")
                .then().statusCode(201)
                .extract().path("id");

        String product1Id = createProduct(tokenA, categoryId, "Bolo Ninho", 1600, true, 1);
        createProduct(tokenA, categoryId, "Bolo Chocolate Belga", 1800, true, 2);
        createProduct(tokenA, categoryId, "Bolo Esgotado", 1500, false, 3);

        // 5. Verify admin pagination (all 3 products, page size 2)
        given()
                .header("Authorization", "Bearer " + tokenA)
                .queryParam("page", 0)
                .queryParam("size", 2)
                .when().get("/api/admin/products")
                .then()
                .statusCode(200)
                .body("items", hasSize(2))
                .body("totalElements", equalTo(3))
                .body("totalPages", equalTo(2))
                .body("hasNext", equalTo(true));

        // 6. Verify pg_trgm search filter
        given()
                .header("Authorization", "Bearer " + tokenA)
                .queryParam("search", "belga")
                .when().get("/api/admin/products")
                .then()
                .statusCode(200)
                .body("items", hasSize(1))
                .body("items[0].name", equalTo("Bolo Chocolate Belga"));

        // 7. Register Merchant B and verify strict tenant isolation (403)
        String tokenB = given()
                .contentType(ContentType.JSON)
                .body(Map.of(
                        "ownerName", "Bruno Beta",
                        "email", "beta-" + suffix + "@test.com",
                        "password", "secret123",
                        "storeName", "Loja Beta",
                        "storeSlug", "loja-beta-" + suffix,
                        "whatsapp", "21977776666"
                ))
                .when().post("/api/auth/register")
                .then().statusCode(201)
                .extract().path("accessToken");

        given()
                .header("Authorization", "Bearer " + tokenB)
                .when().delete("/api/admin/products/" + product1Id)
                .then().statusCode(403);

        // 8. Public storefront lists only available products (2 of 3) & OpenGraph works
        given()
                .when().get("/api/public/stores/" + slugA)
                .then()
                .statusCode(200)
                .body("store.name", equalTo("Doceria Alpha"))
                .body("products.items", hasSize(2))
                .body("categories", hasSize(1));

        given()
                .when().get("/api/public/og/" + slugA)
                .then()
                .statusCode(200)
                .body(containsString("og:title"))
                .body(containsString("Doceria Alpha"));

        // 9. Public checkout places order -> computes total, WhatsApp URL & Pix Copia e Cola (with Idempotency-Key)
        String idempotencyKey = UUID.randomUUID().toString();
        Map<String, Object> orderPayload = Map.of(
                "customerName", "Carlos Cliente",
                "customerPhone", "11966665555",
                "deliveryType", "DELIVERY",
                "address", "Rua das Palmeiras, 42",
                "paymentMethod", "PIX",
                "notes", "Sem talheres",
                "items", List.of(Map.of(
                        "productId", product1Id,
                        "quantity", 2,
                        "notes", "Extra leite condensado"
                ))
        );

        var firstOrderResponse = given()
                .contentType(ContentType.JSON)
                .header("Idempotency-Key", idempotencyKey)
                .body(orderPayload)
                .when().post("/api/public/stores/" + slugA + "/orders")
                .then()
                .statusCode(201)
                .body("order.subtotalCents", equalTo(3200))
                .body("order.deliveryFeeCents", equalTo(500))
                .body("order.totalCents", equalTo(3700))
                .body("order.status", equalTo("NEW"))
                .body("whatsappUrl", startsWith("https://wa.me/5511988887777?text="))
                .body("pixPayload", containsString("pix@alpha.com.br"))
                .extract();

        String orderId = firstOrderResponse.path("order.id");
        int orderCode = firstOrderResponse.path("order.code");
        String pixPayload = firstOrderResponse.path("pixPayload");

        // 9b. Retrying the exact same request with the same Idempotency-Key returns the SAME order without duplicating
        given()
                .contentType(ContentType.JSON)
                .header("Idempotency-Key", idempotencyKey)
                .body(orderPayload)
                .when().post("/api/public/stores/" + slugA + "/orders")
                .then()
                .statusCode(201)
                .body("order.id", equalTo(orderId))
                .body("order.code", equalTo(orderCode))
                .body("pixPayload", equalTo(pixPayload));

        // 9c. Invalid Idempotency-Key header is rejected with 400
        given()
                .contentType(ContentType.JSON)
                .header("Idempotency-Key", "abc")
                .body(orderPayload)
                .when().post("/api/public/stores/" + slugA + "/orders")
                .then()
                .statusCode(400);

        // 10. Merchant A lists orders, checks dashboard, transitions status & blocks invalid transition
        given()
                .header("Authorization", "Bearer " + tokenA)
                .when().get("/api/admin/orders")
                .then()
                .statusCode(200)
                .body("items", hasSize(1))
                .body("items[0].items", hasSize(1));

        given()
                .header("Authorization", "Bearer " + tokenA)
                .when().get("/api/admin/dashboard")
                .then()
                .statusCode(200)
                .body("ordersToday", equalTo(1))
                .body("revenueTodayCents", equalTo(3700))
                .body("activeProductsCount", equalTo(2))
                .body("totalProductsCount", equalTo(3));

        given()
                .header("Authorization", "Bearer " + tokenA)
                .contentType(ContentType.JSON)
                .body(Map.of("status", "DELIVERED"))
                .when().patch("/api/admin/orders/" + orderId + "/status")
                .then()
                .statusCode(200)
                .body("status", equalTo("DELIVERED"));

        // Invalid transition DELIVERED -> CANCELED returns 422
        given()
                .header("Authorization", "Bearer " + tokenA)
                .contentType(ContentType.JSON)
                .body(Map.of("status", "CANCELED"))
                .when().patch("/api/admin/orders/" + orderId + "/status")
                .then()
                .statusCode(422)
                .body("code", equalTo("INVALID_ORDER_TRANSITION"));
    }

    private String createProduct(String token, String categoryId, String name, long priceCents, boolean available, int sortOrder) {
        return given()
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .body(Map.of(
                        "categoryId", categoryId,
                        "name", name,
                        "description", "Descrição de " + name,
                        "priceCents", priceCents,
                        "available", available,
                        "sortOrder", sortOrder
                ))
                .when().post("/api/admin/products")
                .then().statusCode(201)
                .extract().path("id");
    }
}
