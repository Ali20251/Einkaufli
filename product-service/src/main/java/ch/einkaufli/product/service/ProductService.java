package ch.einkaufli.product.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ch.einkaufli.product.dto.ProductRequest;
import ch.einkaufli.product.dto.ProductResponse;
import ch.einkaufli.product.model.Product;
import ch.einkaufli.product.repository.ProductRepository;

/** Business logic of the product catalogue. The controller only calls these methods. */
@Service
public class ProductService {

    private final ProductRepository repository;

    public ProductService(ProductRepository repository) {
        this.repository = repository;
    }

    public List<ProductResponse> findAll() {
        return repository.findAll().stream()
                .map(ProductResponse::from)
                .toList();
    }

    public ProductResponse findById(Long id) {
        return ProductResponse.from(load(id));
    }

    @Transactional
    public ProductResponse create(ProductRequest request) {
        validate(request);
        Product product = new Product(request.name(), request.category(), request.price(), request.unit());
        return ProductResponse.from(repository.save(product));
    }

    @Transactional
    public ProductResponse update(Long id, ProductRequest request) {
        Product product = load(id);
        validate(request);
        product.update(request.name(), request.category(), request.price(), request.unit());
        return ProductResponse.from(repository.save(product));
    }

    @Transactional
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new NotFoundException("Product " + id + " does not exist");
        }
        repository.deleteById(id);
    }

    private Product load(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Product " + id + " does not exist"));
    }

    // Checked here too (not only with @Valid), so the rules hold for every caller of the service
    private void validate(ProductRequest request) {
        if (request.name() == null || request.name().isBlank()) {
            throw new InvalidProductException("Name must not be blank");
        }
        if (request.price() == null || request.price().compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidProductException("Price must be greater than 0");
        }
    }
}
