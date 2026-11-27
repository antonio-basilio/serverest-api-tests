package com.serverest.api;

import com.serverest.api.clients.CartClient;
import com.serverest.api.clients.ProductClient;
import com.serverest.api.clients.UserClient;
import io.restassured.RestAssured;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;

public abstract class BaseTest {

    private static final String BASE_URI = "https://serverest.dev";

    protected final UserClient users = new UserClient();
    protected final ProductClient products = new ProductClient();
    protected final CartClient carts = new CartClient();

    @BeforeAll
    static void setUp() {
        RestAssured.baseURI = BASE_URI;
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }

    @AfterEach
    void cleanUp() {
        carts.cancelCreatedCarts();
        products.deleteCreatedProducts();
        users.deleteCreatedUsers();
    }
}
