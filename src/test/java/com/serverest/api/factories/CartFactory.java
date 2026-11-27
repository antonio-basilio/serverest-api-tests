package com.serverest.api.factories;

import java.util.List;
import java.util.Map;

public final class CartFactory {

    private CartFactory() { }

    public static Map<String, Object> cartWithProduct(String productId) {
        Map<String, Object> item = Map.of("idProduto", productId, "quantidade", 1);
        return Map.of("produtos", List.of(item));
    }
}
