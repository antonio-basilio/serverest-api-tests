package com.serverest.api.clients;

import io.restassured.http.ContentType;
import io.restassured.response.Response;

import java.util.Map;

import static io.restassured.RestAssured.given;

public class CartClient {

    private static final String CARTS_ENDPOINT = "/carrinhos";
    private static final String CANCEL_PURCHASE_ENDPOINT = "/carrinhos/cancelar-compra";

    public Response createCart(String token, Map<String, Object> cart) {
        return given()
                .contentType(ContentType.JSON)
                .header("Authorization", token)
                .body(cart)
            .when()
                .post(CARTS_ENDPOINT);
    }

    public Response cancelPurchase(String token) {
        return given()
                .header("Authorization", token)
            .when()
                .delete(CANCEL_PURCHASE_ENDPOINT);
    }
}
