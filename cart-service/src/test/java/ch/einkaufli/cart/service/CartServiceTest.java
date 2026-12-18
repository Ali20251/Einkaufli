package ch.einkaufli.cart.service;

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

import ch.einkaufli.cart.client.ProductClient;
import ch.einkaufli.cart.dto.ProductDto;
import ch.einkaufli.cart.model.CartItem;
import ch.einkaufli.cart.repository.CartItemRepository;
import feign.FeignException;

/** Unit tests: repository and product-service are replaced by Mockito mocks. No Spring, no DB. */
class CartServiceTest {

    private CartItemRepository repository;
    private ProductClient productClient;
    private CartService cartService;

    @BeforeEach
    void setUp() {
        repository = mock(CartItemRepository.class);
        productClient = mock(ProductClient.class);
        cartService = new CartService(repository, productClient);
    }

    @Test
    void totalOfEmptyCartIsZero() {
        assertThat(cartService.calculateTotal(List.of())).isEqualByComparingTo("0");
    }

    @Test
    void totalIsSumOfPriceTimesQuantity() {
        List<CartItem> items = List.of(
                new CartItem("anna", 1L, "Milch", new BigDecimal("1.60"), 2),   // 3.20
                new CartItem("anna", 2L, "Brot", new BigDecimal("3.50"), 1));   // 3.50

        assertThat(cartService.calculateTotal(items)).isEqualByComparingTo("6.70");
    }

    @Test
    void addNewItemSavesNameAndPriceFromProductService() {
        when(repository.findByCustomerIdAndProductId("anna", 1L)).thenReturn(Optional.empty());
        when(productClient.getProduct(1L)).thenReturn(new ProductDto(1L, "Milch", new BigDecimal("1.60")));

        cartService.addItem("anna", 1L, 2);

        ArgumentCaptor<CartItem> saved = ArgumentCaptor.forClass(CartItem.class);
        verify(repository).save(saved.capture());
        assertThat(saved.getValue().getProductName()).isEqualTo("Milch");
        assertThat(saved.getValue().getPrice()).isEqualByComparingTo("1.60");
        assertThat(saved.getValue().getQuantity()).isEqualTo(2);
    }

    @Test
    void addSameProductAgainIncreasesQuantity() {
        CartItem existing = new CartItem("anna", 1L, "Milch", new BigDecimal("1.60"), 2);
        when(repository.findByCustomerIdAndProductId("anna", 1L)).thenReturn(Optional.of(existing));

        cartService.addItem("anna", 1L, 3);

        assertThat(existing.getQuantity()).isEqualTo(5);
        verify(productClient, never()).getProduct(any());
    }

    @Test
    void addUnknownProductThrowsNotFound() {
        when(repository.findByCustomerIdAndProductId("anna", 99L)).thenReturn(Optional.empty());
        when(productClient.getProduct(99L)).thenThrow(FeignException.NotFound.class);

        assertThatThrownBy(() -> cartService.addItem("anna", 99L, 1))
                .isInstanceOf(NotFoundException.class);
        verify(repository, never()).save(any());
    }

    @Test
    void addWithQuantityZeroOrNegativeIsRejected() {
        assertThatThrownBy(() -> cartService.addItem("anna", 1L, 0))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> cartService.addItem("anna", 1L, -1))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void removeItemThatIsNotInCartThrowsNotFound() {
        when(repository.findByCustomerIdAndProductId("anna", 1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> cartService.removeItem("anna", 1L))
                .isInstanceOf(NotFoundException.class);
    }
}
