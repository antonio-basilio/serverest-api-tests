package com.serverest.api.users;

import com.serverest.api.BaseTest;
import com.serverest.api.clients.UserClient;
import com.serverest.api.factories.UserFactory;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Map;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

public class UpdateUserTest extends BaseTest {

    private static final String MESSAGE_SCHEMA = "schemas/message-response.schema.json";
    private static final String CREATE_SCHEMA = "schemas/create-user-success.schema.json";
    private static final String ERROR_SCHEMA = "schemas/error-response.schema.json";
    private static final String NON_EXISTENT_USER_ID = "nonExistentId001";

    private final UserClient users = new UserClient();

    @Test
    @DisplayName("Update an existing user")
    void shouldUpdateExistingUser() {
        String userId = users.createUser(UserFactory.validUser())
            .then()
                .statusCode(201)
                .extract().path("_id");

        Map<String, String> updatedUser = UserFactory.validUser();
        updatedUser.put("nome", "QA Automation User Updated");
        updatedUser.put("administrador", "false");

        users.updateUser(userId, updatedUser)
        .then()
            .statusCode(200)
            .contentType(ContentType.JSON)
            .body(matchesJsonSchemaInClasspath(MESSAGE_SCHEMA))
            .body("message", equalTo("Registro alterado com sucesso"));

        users.getUserById(userId)
        .then()
            .statusCode(200)
            .body("nome", equalTo(updatedUser.get("nome")))
            .body("email", equalTo(updatedUser.get("email")))
            .body("password", equalTo(updatedUser.get("password")))
            .body("administrador", equalTo(updatedUser.get("administrador")));

        users.deleteUser(userId);
    }

    @Test
    @DisplayName("Create a new user when updating a non-existent id")
    void shouldCreateUserWhenIdDoesNotExist() {
        String userId = users.updateUser(NON_EXISTENT_USER_ID, UserFactory.validUser())
        .then()
            .statusCode(201)
            .contentType(ContentType.JSON)
            .body(matchesJsonSchemaInClasspath(CREATE_SCHEMA))
            .body("message", equalTo("Cadastro realizado com sucesso"))
            .body("_id", notNullValue())
            .extract().path("_id");

        users.deleteUser(userId);
    }

    @Test
    @DisplayName("Do not update a user with an email already in use")
    void shouldNotUpdateUserWithDuplicateEmail() {
        Map<String, String> firstUser = UserFactory.validUser();
        String firstUserId = users.createUser(firstUser)
            .then()
                .statusCode(201)
                .extract().path("_id");

        String secondUserId = users.createUser(UserFactory.validUser())
            .then()
                .statusCode(201)
                .extract().path("_id");

        Map<String, String> updatedUser = UserFactory.validUser();
        updatedUser.put("email", firstUser.get("email"));

        users.updateUser(secondUserId, updatedUser)
        .then()
            .statusCode(400)
            .contentType(ContentType.JSON)
            .body(matchesJsonSchemaInClasspath(ERROR_SCHEMA))
            .body("message", equalTo("Este email já está sendo usado"));

        users.deleteUser(firstUserId);
        users.deleteUser(secondUserId);
    }

    @Test
    @DisplayName("Do not update a user with an invalid email")
    void shouldNotUpdateUserWithInvalidEmail() {
        String userId = users.createUser(UserFactory.validUser())
            .then()
                .statusCode(201)
                .extract().path("_id");

        Map<String, String> updatedUser = UserFactory.validUser();
        updatedUser.put("email", "invalid-email");

        users.updateUser(userId, updatedUser)
        .then()
            .statusCode(400)
            .contentType(ContentType.JSON)
            .body(matchesJsonSchemaInClasspath(ERROR_SCHEMA))
            .body("email", equalTo("email deve ser um email válido"));

        users.deleteUser(userId);
    }

    @ParameterizedTest(name = "Do not update a user without the required field \"{0}\"")
    @ValueSource(strings = {"nome", "email", "password", "administrador"})
    void shouldNotUpdateUserWithoutRequiredField(String field) {
        String userId = users.createUser(UserFactory.validUser())
            .then()
                .statusCode(201)
                .extract().path("_id");

        Map<String, String> updatedUser = UserFactory.validUser();
        updatedUser.remove(field);

        users.updateUser(userId, updatedUser)
        .then()
            .statusCode(400)
            .contentType(ContentType.JSON)
            .body(matchesJsonSchemaInClasspath(ERROR_SCHEMA))
            .body(field, equalTo(field + " é obrigatório"));

        users.deleteUser(userId);
    }
}
