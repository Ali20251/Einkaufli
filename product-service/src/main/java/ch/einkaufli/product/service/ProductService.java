package ch.einkaufli.product.service;

import java.util.List;

import org.springframework.stereotype.Service;

import ch.einkaufli.product.dto.ProductRequest;
import ch.einkaufli.product.dto.ProductResponse;
import ch.einkaufli.product.repository.ProductRepository;

/** Business logic of the product catalogue. The controller only calls these methods. */
@Service
public class ProductService {

    private final ProductRepository repository;

    public ProductService(ProductRepository repository) {
        this.repository = repository;
    }

    public List<ProductResponse> findAll() {
        throw new UnsupportedOperationException("not implemented yet");
    }

    public ProductResponse findById(Long id) {
        throw new UnsupportedOperationException("not implemented yet");
    }

    public ProductResponse create(ProductRequest request) {
        throw new UnsupportedOperationException("not implemented yet");
    }

    public ProductResponse update(Long id, ProductRequest request) {
        throw new UnsupportedOperationException("not implemented yet");
    }

    public void delete(Long id) {
        throw new UnsupportedOperationException("not implemented yet");
    }
}
