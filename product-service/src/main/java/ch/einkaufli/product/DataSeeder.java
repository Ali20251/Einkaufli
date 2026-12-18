package ch.einkaufli.product;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import ch.einkaufli.product.model.Product;
import ch.einkaufli.product.repository.ProductRepository;

/** Fills an empty database with a few groceries, so the frontend shows something right after start. */
@Component
public class DataSeeder implements CommandLineRunner {

    private final ProductRepository repository;

    public DataSeeder(ProductRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        // Only on an empty table: a restart must not add the products a second time
        if (repository.count() > 0) {
            return;
        }
        repository.saveAll(List.of(
                new Product("Milch", "Milchprodukte", new BigDecimal("1.85"), "Liter"),
                new Product("Brot", "Backwaren", new BigDecimal("3.50"), "Stück"),
                new Product("Äpfel", "Früchte", new BigDecimal("4.20"), "kg"),
                new Product("Eier", "Milchprodukte", new BigDecimal("5.90"), "6 Stück"),
                new Product("Tomaten", "Gemüse", new BigDecimal("3.80"), "kg")));
    }
}
