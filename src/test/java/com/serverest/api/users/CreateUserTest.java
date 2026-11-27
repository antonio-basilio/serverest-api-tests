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

public class CreateUserTest extends BaseTest {

    private static final String SUCCESS_SCHEMA = "schemas/create-user-success.schema.json";
    private static final String ERROR_SCHEMA = "schemas/error-response.schema.json";

    private final UserClient users = new UserClient();

    @Test
    @DisplayName("Create a user with valid data")
    void shouldCreateUserWithValidData() {
        Map<String, String> user = UserFactory.validUser();

        String userId = users.createUser(user)
        .then()
            .statusCode(201)
            .contentType(ContentType.JSON)
            .body(matchesJsonSchemaInClasspath(SUCCESS_SCHEMA))
            .body("message", equalTo("Cadastro realizado com sucesso"))
            .body("_id", notNullValue())
            .extract().path("_id");

        users.deleteUser(userId);
    }

    @Test
    @DisplayName("Do not create a user with an email already in use")
    void shouldNotCreateUserWithDuplicateEmail() {
        Map<String, String> user = UserFactory.validUser();
        String userId = users.createUser(user)
            .then()
                .statusCode(201)
                .extract().path("_id");

        users.createUser(user)
        .then()
            .statusCode(400)
            .contentType(ContentType.JSON)
            .body(matchesJsonSchemaInClasspath(ERROR_SCHEMA))
            .body("message", equalTo("Este email já está sendo usado"));

        users.deleteUser(userId);
    }

    @Test
    @DisplayName("Do not create a user with an invalid email")
    void shouldNotCreateUserWithInvalidEmail() {
        Map<String, String> user = UserFactory.validUser();
        user.put("email", "invalid-email");

        users.createUser(user)
        .then()
            .statusCode(400)
            .contentType(ContentType.JSON)
            .body(matchesJsonSchemaInClasspath(ERROR_SCHEMA))
            .body("email", equalTo("email deve ser um email válido"));
    }

    @Test
    @DisplayName("Do not create a user with an invalid admin value")
    void shouldNotCreateUserWithInvalidAdminValue() {
        Map<String, String> user = UserFactory.validUser();
        user.put("administrador", "yes");

        users.createUser(user)
        .then()
            .statusCode(400)
            .contentType(ContentType.JSON)
            .body(matchesJsonSchemaInClasspath(ERROR_SCHEMA))
            .body("administrador", equalTo("administrador deve ser 'true' ou 'false'"));
    }

    @ParameterizedTest(name = "Do not create a user without the required field \"{0}\"")
    @ValueSource(strings = {"nome", "email", "password", "administrador"})
    void shouldNotCreateUserWithoutRequiredField(String field) {
        Map<String, String> user = UserFactory.validUser();
        user.remove(field);

        users.createUser(user)
        .then()
            .statusCode(400)
            .contentType(ContentType.JSON)
            .body(matchesJsonSchemaInClasspath(ERROR_SCHEMA))
            .body(field, equalTo(field + " é obrigatório"));
    }
}
