package ch.einkaufli.product.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import ch.einkaufli.product.dto.ProductRequest;
import ch.einkaufli.product.dto.ProductResponse;
import ch.einkaufli.product.model.Product;
import ch.einkaufli.product.repository.ProductRepository;

/** Unit tests: the repository is a Mockito mock. No Spring, no DB. */
class ProductServiceTest {

    private ProductRepository repository;
    private ProductService productService;

    @BeforeEach
    void setUp() {
        repository = mock(ProductRepository.class);
        productService = new ProductService(repository);
        // save() returns the product it gets, like the real repository
        when(repository.save(any(Product.class))).thenAnswer(call -> call.getArgument(0));
    }

    @Test
    void findAllReturnsEveryProduct() {
        when(repository.findAll()).thenReturn(List.of(
                new Product("Milch", "Milchprodukte", new BigDecimal("1.85"), "Liter"),
                new Product("Brot", "Backwaren", new BigDecimal("3.50"), "Stück")));

        List<ProductResponse> products = productService.findAll();

        assertThat(products).extracting(ProductResponse::name).containsExactly("Milch", "Brot");
    }

    @Test
    void findByIdReturnsTheProduct() {
        when(repository.findById(1L)).thenReturn(Optional.of(
                new Product("Milch", "Milchprodukte", new BigDecimal("1.85"), "Liter")));

        ProductResponse product = productService.findById(1L);

        assertThat(product.name()).isEqualTo("Milch");
        assertThat(product.price()).isEqualByComparingTo("1.85");
    }

    @Test
    void findByIdOfUnknownProductThrowsNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.findById(99L))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void createSavesAllFields() {
        productService.create(new ProductRequest("Äpfel", "Früchte", new BigDecimal("4.20"), "kg"));

        ArgumentCaptor<Product> saved = ArgumentCaptor.forClass(Product.class);
        verify(repository).save(saved.capture());
        assertThat(saved.getValue().getName()).isEqualTo("Äpfel");
        assertThat(saved.getValue().getCategory()).isEqualTo("Früchte");
        assertThat(saved.getValue().getPrice()).isEqualByComparingTo("4.20");
        assertThat(saved.getValue().getUnit()).isEqualTo("kg");
    }

    @Test
    void createWithPriceZeroIsRejected() {
        ProductRequest request = new ProductRequest("Milch", "Milchprodukte", BigDecimal.ZERO, "Liter");

        assertThatThrownBy(() -> productService.create(request))
                .isInstanceOf(InvalidProductException.class);
        verify(repository, never()).save(any());
    }

    @Test
    void createWithNegativePriceIsRejected() {
        ProductRequest request = new ProductRequest("Milch", "Milchprodukte", new BigDecimal("-1.00"), "Liter");

        assertThatThrownBy(() -> productService.create(request))
                .isInstanceOf(InvalidProductException.class);
        verify(repository, never()).save(any());
    }

    @Test
    void createWithoutPriceIsRejected() {
        ProductRequest request = new ProductRequest("Milch", "Milchprodukte", null, "Liter");

        assertThatThrownBy(() -> productService.create(request))
                .isInstanceOf(InvalidProductException.class);
        verify(repository, never()).save(any());
    }

    @Test
    void createWithBlankNameIsRejected() {
        ProductRequest request = new ProductRequest("   ", "Milchprodukte", new BigDecimal("1.85"), "Liter");

        assertThatThrownBy(() -> productService.create(request))
                .isInstanceOf(InvalidProductException.class);
        verify(repository, never()).save(any());
    }

    @Test
    void updateChangesAllFields() {
        Product milch = new Product("Milch", "Milchprodukte", new BigDecimal("1.85"), "Liter");
        when(repository.findById(1L)).thenReturn(Optional.of(milch));

        ProductResponse updated = productService.update(1L,
                new ProductRequest("Bio-Milch", "Milchprodukte", new BigDecimal("2.10"), "Liter"));

        assertThat(updated.name()).isEqualTo("Bio-Milch");
        assertThat(updated.price()).isEqualByComparingTo("2.10");
        assertThat(milch.getName()).isEqualTo("Bio-Milch");
    }

    @Test
    void updateOfUnknownProductThrowsNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        ProductRequest request = new ProductRequest("Milch", "Milchprodukte", new BigDecimal("1.85"), "Liter");

        assertThatThrownBy(() -> productService.update(99L, request))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void updateWithPriceZeroIsRejected() {
        when(repository.findById(1L)).thenReturn(Optional.of(
                new Product("Milch", "Milchprodukte", new BigDecimal("1.85"), "Liter")));
        ProductRequest request = new ProductRequest("Milch", "Milchprodukte", BigDecimal.ZERO, "Liter");

        assertThatThrownBy(() -> productService.update(1L, request))
                .isInstanceOf(InvalidProductException.class);
    }

    @Test
    void deleteOfUnknownProductThrowsNotFound() {
        when(repository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> productService.delete(99L))
                .isInstanceOf(NotFoundException.class);
        verify(repository, never()).deleteById(any());
    }

    @Test
    void deleteRemovesExistingProduct() {
        when(repository.existsById(1L)).thenReturn(true);

        productService.delete(1L);

        verify(repository).deleteById(1L);
    }
}
