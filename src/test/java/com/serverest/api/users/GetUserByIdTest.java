package com.serverest.api.users;

import com.serverest.api.BaseTest;
import com.serverest.api.clients.UserClient;
import com.serverest.api.factories.UserFactory;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.equalTo;

public class GetUserByIdTest extends BaseTest {

    private static final String USER_SCHEMA = "schemas/user.schema.json";
    private static final String ERROR_SCHEMA = "schemas/error-response.schema.json";
    private static final String NON_EXISTENT_USER_ID = "nonExistentId001";

    private final UserClient users = new UserClient();

    @Test
    @DisplayName("Retrieve an existing user by id")
    void shouldRetrieveUserById() {
        Map<String, String> user = UserFactory.validUser();
        String userId = users.createUser(user)
            .then()
                .statusCode(201)
                .extract().path("_id");

        users.getUserById(userId)
        .then()
            .statusCode(200)
            .contentType(ContentType.JSON)
            .body(matchesJsonSchemaInClasspath(USER_SCHEMA))
            .body("_id", equalTo(userId))
            .body("nome", equalTo(user.get("nome")))
            .body("email", equalTo(user.get("email")))
            .body("password", equalTo(user.get("password")))
            .body("administrador", equalTo(user.get("administrador")));

        users.deleteUser(userId);
    }

    @Test
    @DisplayName("Do not retrieve a non-existent user")
    void shouldNotRetrieveNonExistentUser() {
        users.getUserById(NON_EXISTENT_USER_ID)
        .then()
            .statusCode(400)
            .contentType(ContentType.JSON)
            .body(matchesJsonSchemaInClasspath(ERROR_SCHEMA))
            .body("message", equalTo("Usuário não encontrado"));
    }
}
