package ch.einkaufli.product.dto;

import java.math.BigDecimal;

import ch.einkaufli.product.model.Product;

/** JSON answer for one product. cart-service reads id, name and price from it. */
public record ProductResponse(Long id, String name, String category, BigDecimal price, String unit) {

    public static ProductResponse from(Product product) {
        return new ProductResponse(product.getId(), product.getName(), product.getCategory(),
                product.getPrice(), product.getUnit());
    }
}
