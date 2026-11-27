package com.serverest.api.clients;

import io.restassured.http.ContentType;
import io.restassured.response.Response;

import java.util.Map;

import static io.restassured.RestAssured.given;

public class ProductClient {

    private static final String PRODUCTS_ENDPOINT = "/produtos";
    private static final String PRODUCT_BY_ID_ENDPOINT = "/produtos/{id}";

    public Response createProduct(String token, Map<String, Object> product) {
        return given()
                .contentType(ContentType.JSON)
                .header("Authorization", token)
                .body(product)
            .when()
                .post(PRODUCTS_ENDPOINT);
    }

    public Response deleteProduct(String token, String productId) {
        return given()
                .header("Authorization", token)
                .pathParam("id", productId)
            .when()
                .delete(PRODUCT_BY_ID_ENDPOINT);
    }
}
