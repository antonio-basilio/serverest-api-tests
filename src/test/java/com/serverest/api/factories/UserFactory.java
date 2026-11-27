package com.serverest.api.factories;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class UserFactory {

    private UserFactory() {
    }

    public static Map<String, String> validUser() {
        Map<String, String> user = new HashMap<>();
        user.put("nome", "QA Automation User");
        user.put("email", "qa_" + UUID.randomUUID() + "@test.com");
        user.put("password", "Test@123");
        user.put("administrador", "true");
        return user;
    }
}
