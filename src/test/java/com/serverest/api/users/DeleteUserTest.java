package com.serverest.api.users;

import com.serverest.api.BaseTest;
import com.serverest.api.clients.AuthClient;
import com.serverest.api.clients.CartClient;
import com.serverest.api.clients.ProductClient;
import com.serverest.api.clients.UserClient;
import com.serverest.api.factories.CartFactory;
import com.serverest.api.factories.ProductFactory;
import com.serverest.api.factories.UserFactory;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.equalTo;

public class DeleteUserTest extends BaseTest {

    private static final String MESSAGE_SCHEMA = "schemas/message-response.schema.json";
    private static final String ERROR_SCHEMA = "schemas/error-response.schema.json";
    private static final String NON_EXISTENT_USER_ID = "nonExistentId001";

    private final UserClient users = new UserClient();
    private final AuthClient auth = new AuthClient();
    private final ProductClient products = new ProductClient();
    private final CartClient carts = new CartClient();

    @Test
    @DisplayName("Delete an existing user")
    void shouldDeleteExistingUser() {
        String userId = users.createUser(UserFactory.validUser())
            .then()
                .statusCode(201)
                .extract().path("_id");

        users.deleteUser(userId)
        .then()
            .statusCode(200)
            .contentType(ContentType.JSON)
            .body(matchesJsonSchemaInClasspath(MESSAGE_SCHEMA))
            .body("message", equalTo("Registro excluído com sucesso"));

        users.getUserById(userId)
        .then()
            .statusCode(400)
            .body("message", equalTo("Usuário não encontrado"));
    }

    @Test
    @DisplayName("Delete a non-existent user returns no record deleted")
    void shouldNotDeleteNonExistentUser() {
        users.deleteUser(NON_EXISTENT_USER_ID)
        .then()
            .statusCode(200)
            .contentType(ContentType.JSON)
            .body(matchesJsonSchemaInClasspath(MESSAGE_SCHEMA))
            .body("message", equalTo("Nenhum registro excluído"));
    }

    @Test
    @DisplayName("Do not delete a user with a registered cart")
    void shouldNotDeleteUserWithCart() {
        Map<String, String> user = UserFactory.validUser();
        String userId = users.createUser(user)
            .then()
                .statusCode(201)
                .extract().path("_id");

        String token = auth.login(user.get("email"), user.get("password"))
            .then()
                .statusCode(200)
                .extract().path("authorization");

        String productId = products.createProduct(token, ProductFactory.validProduct())
            .then()
                .statusCode(201)
                .extract().path("_id");

        String cartId = carts.createCart(token, CartFactory.cartWithProduct(productId))
            .then()
                .statusCode(201)
                .extract().path("_id");

        users.deleteUser(userId)
        .then()
            .statusCode(400)
            .contentType(ContentType.JSON)
            .body(matchesJsonSchemaInClasspath(ERROR_SCHEMA))
            .body("message", equalTo("Não é permitido excluir usuário com carrinho cadastrado"))
            .body("idCarrinho", equalTo(cartId));

        carts.cancelPurchase(token);
        products.deleteProduct(token, productId);
        users.deleteUser(userId);
    }
}
