package ch.einkaufli.product.model;

import java.math.BigDecimal;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/** One grocery in the shop, e.g. "Milch, Milchprodukte, 1.85 per Liter". */
@Entity
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String category;
    private BigDecimal price;
    private String unit;

    // JPA needs an empty constructor
    protected Product() {
    }

    public Product(String name, String category, BigDecimal price, String unit) {
        this.name = name;
        this.category = category;
        this.price = price;
        this.unit = unit;
    }

    /** Overwrites all fields except the id (used by PUT /products/{id}). */
    public void update(String name, String category, BigDecimal price, String unit) {
        this.name = name;
        this.category = category;
        this.price = price;
        this.unit = unit;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public String getUnit() {
        return unit;
    }
}
