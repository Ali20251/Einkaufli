package ch.einkaufli.product;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import ch.einkaufli.product.model.Product;
import ch.einkaufli.product.repository.ProductRepository;

class DataSeederTest {

    private final ProductRepository repository = mock(ProductRepository.class);
    private final DataSeeder seeder = new DataSeeder(repository);

    @Test
    @SuppressWarnings("unchecked")
    void emptyDatabaseGetsSeedProducts() {
        when(repository.count()).thenReturn(0L);

        seeder.run();

        ArgumentCaptor<List<Product>> saved = ArgumentCaptor.forClass(List.class);
        verify(repository).saveAll(saved.capture());
        assertThat(saved.getValue()).extracting(Product::getName).contains("Milch", "Brot", "Äpfel");
        assertThat(saved.getValue()).allSatisfy(product -> assertThat(product.getPrice()).isPositive());
    }

    @Test
    void existingProductsAreNotSeededAgain() {
        when(repository.count()).thenReturn(5L);

        seeder.run();

        verify(repository, never()).saveAll(any());
    }
}
