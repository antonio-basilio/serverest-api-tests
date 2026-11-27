package com.serverest.api.clients;

import io.restassured.http.ContentType;
import io.restassured.response.Response;

import java.util.Map;

import static io.restassured.RestAssured.given;

public class AuthClient {

    private static final String LOGIN_ENDPOINT = "/login";

    public Response login(String email, String password) {
        return given()
                .contentType(ContentType.JSON)
                .body(Map.of("email", email, "password", password))
            .when()
                .post(LOGIN_ENDPOINT);
    }
}
