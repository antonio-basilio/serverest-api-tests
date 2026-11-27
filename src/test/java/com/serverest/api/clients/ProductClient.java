package com.serverest.api.clients;

import io.restassured.http.ContentType;
import io.restassured.response.Response;

import java.util.LinkedHashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;

public class ProductClient {

    private static final String PRODUCTS_ENDPOINT = "/produtos";
    private static final String PRODUCT_BY_ID_ENDPOINT = "/produtos/{id}";
    private static final int CREATED = 201;

    private final Map<String, String> createdProductTokens = new LinkedHashMap<>();

    public Response createProduct(String token, Map<String, Object> product) {
        Response response = given()
                .contentType(ContentType.JSON)
                .header("Authorization", token)
                .body(product)
            .when()
                .post(PRODUCTS_ENDPOINT);

        if (response.statusCode() == CREATED) {
            createdProductTokens.put(response.path("_id"), token);
        }
        return response;
    }

    public Response deleteProduct(String token, String productId) {
        return given()
                .header("Authorization", token)
                .pathParam("id", productId)
            .when()
                .delete(PRODUCT_BY_ID_ENDPOINT);
    }

    public void deleteCreatedProducts() {
        createdProductTokens.forEach((productId, token) -> deleteProduct(token, productId));
        createdProductTokens.clear();
    }
}
