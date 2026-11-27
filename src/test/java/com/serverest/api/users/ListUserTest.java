package com.serverest.api.users;

import com.serverest.api.BaseTest;
import com.serverest.api.clients.UserClient;
import com.serverest.api.factories.UserFactory;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;
import java.util.Map;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasItem;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class ListUserTest extends BaseTest {

    private static final String LIST_SCHEMA = "schemas/list-users.schema.json";
    private static final String NON_EXISTENT_EMAIL = "non_existent_user@test.com";

    private final UserClient users = new UserClient();

    @Test
    @DisplayName("List all users")
    void shouldListAllUsers() {
        Response response = users.listUsers()
        .then()
            .statusCode(200)
            .contentType(ContentType.JSON)
            .body(matchesJsonSchemaInClasspath(LIST_SCHEMA))
            .extract().response();

        int quantity = response.path("quantidade");
        List<Object> userList = response.path("usuarios");

        assertEquals(quantity, userList.size());
    }

    @ParameterizedTest(name = "List users filtered by \"{0}\"")
    @ValueSource(strings = {"_id", "nome", "email", "password", "administrador"})
    void shouldListUsersFilteredByField(String field) {
        Map<String, String> user = UserFactory.validUser();
        String userId = users.createUser(user)
            .then()
                .statusCode(201)
                .extract().path("_id");
        user.put("_id", userId);

        users.listUsersBy(field, user.get(field))
        .then()
            .statusCode(200)
            .contentType(ContentType.JSON)
            .body(matchesJsonSchemaInClasspath(LIST_SCHEMA))
            .body("usuarios." + field, everyItem(equalTo(user.get(field))))
            .body("usuarios._id", hasItem(userId));

        users.deleteUser(userId);
    }

    @Test
    @DisplayName("List users with a filter that matches no user")
    void shouldReturnEmptyListWhenFilterMatchesNoUser() {
        users.listUsersBy("email", NON_EXISTENT_EMAIL)
        .then()
            .statusCode(200)
            .contentType(ContentType.JSON)
            .body(matchesJsonSchemaInClasspath(LIST_SCHEMA))
            .body("quantidade", equalTo(0))
            .body("usuarios", empty());
    }
}
