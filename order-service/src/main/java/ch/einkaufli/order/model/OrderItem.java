package ch.einkaufli.order.model;

import java.math.BigDecimal;

import jakarta.persistence.Embeddable;

/** One line of an order. Copied from the cart, so the order keeps the price at order time. */
@Embeddable
public class OrderItem {

    private Long productId;
    private String productName;
    private BigDecimal price;
    private int quantity;

    protected OrderItem() {
        // for JPA
    }

    public OrderItem(Long productId, String productName, BigDecimal price, int quantity) {
        this.productId = productId;
        this.productName = productName;
        this.price = price;
        this.quantity = quantity;
    }

    public Long getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public int getQuantity() {
        return quantity;
    }
}
