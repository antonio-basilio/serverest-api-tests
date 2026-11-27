package com.serverest.api.clients;

import io.restassured.http.ContentType;
import io.restassured.response.Response;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;

public class CartClient {

    private static final String CARTS_ENDPOINT = "/carrinhos";
    private static final String CANCEL_PURCHASE_ENDPOINT = "/carrinhos/cancelar-compra";
    private static final int CREATED = 201;

    private final List<String> cartOwnerTokens = new ArrayList<>();

    public Response createCart(String token, Map<String, Object> cart) {
        Response response = given()
                .contentType(ContentType.JSON)
                .header("Authorization", token)
                .body(cart)
            .when()
                .post(CARTS_ENDPOINT);

        if (response.statusCode() == CREATED) {
            cartOwnerTokens.add(token);
        }
        return response;
    }

    public Response cancelPurchase(String token) {
        return given()
                .header("Authorization", token)
            .when()
                .delete(CANCEL_PURCHASE_ENDPOINT);
    }

    public void cancelCreatedCarts() {
        cartOwnerTokens.forEach(this::cancelPurchase);
        cartOwnerTokens.clear();
    }
}
