package com.serverest.api.clients;

import io.restassured.http.ContentType;
import io.restassured.response.Response;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;

public class UserClient {

    private static final String USERS_ENDPOINT = "/usuarios";
    private static final String USER_BY_ID_ENDPOINT = "/usuarios/{id}";
    private static final int CREATED = 201;

    private final List<String> createdUserIds = new ArrayList<>();

    public Response createUser(Map<String, String> user) {
        Response response = given()
                .contentType(ContentType.JSON)
                .body(user)
            .when()
                .post(USERS_ENDPOINT);

        trackCreatedUser(response);
        return response;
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
        Response response = given()
                .contentType(ContentType.JSON)
                .pathParam("id", userId)
                .body(user)
            .when()
                .put(USER_BY_ID_ENDPOINT);

        trackCreatedUser(response);
        return response;
    }

    public Response deleteUser(String userId) {
        return given()
                .pathParam("id", userId)
            .when()
                .delete(USER_BY_ID_ENDPOINT);
    }

    public void deleteCreatedUsers() {
        createdUserIds.forEach(this::deleteUser);
        createdUserIds.clear();
    }

    private void trackCreatedUser(Response response) {
        if (response.statusCode() == CREATED) {
            createdUserIds.add(response.path("_id"));
        }
    }
}
