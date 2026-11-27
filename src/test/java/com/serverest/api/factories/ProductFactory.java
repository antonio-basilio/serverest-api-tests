package com.serverest.api.factories;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class ProductFactory {

    private ProductFactory() { }

    public static Map<String, Object> validProduct() {
        Map<String, Object> product = new HashMap<>();
        product.put("nome", "QA Product " + UUID.randomUUID());
        product.put("preco", 100);
        product.put("descricao", "Product created by API tests");
        product.put("quantidade", 10);
        return product;
    }
}
