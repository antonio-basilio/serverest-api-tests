package com.serverest.api.clients;

import io.restassured.http.ContentType;
import io.restassured.response.Response;

import java.util.Map;

import static io.restassured.RestAssured.given;

public class UserClient {

    private static final String USERS_ENDPOINT = "/usuarios";
    private static final String USER_BY_ID_ENDPOINT = "/usuarios/{id}";

    public Response createUser(Map<String, String> user) {
        return given()
                .contentType(ContentType.JSON)
                .body(user)
            .when()
                .post(USERS_ENDPOINT);
    }

    public Response listUsers() {
        return given()
            .when()
                .get(USERS_ENDPOINT);
    }

    public Response listUsersBy(String field, String value) {
        return given()
                .queryParam(field, value)
            .when()
                .get(USERS_ENDPOINT);
    }

    public Response getUserById(String userId) {
        return given()
                .pathParam("id", userId)
            .when()
                .get(USER_BY_ID_ENDPOINT);
    }

    public Response updateUser(String userId, Map<String, String> user) {
        return given()
                .contentType(ContentType.JSON)
                .pathParam("id", userId)
                .body(user)
            .when()
                .put(USER_BY_ID_ENDPOINT);
    }

    public Response deleteUser(String userId) {
        return given()
                .pathParam("id", userId)
            .when()
                .delete(USER_BY_ID_ENDPOINT);
    }
}
