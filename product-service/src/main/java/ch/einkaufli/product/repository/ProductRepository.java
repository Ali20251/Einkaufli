package ch.einkaufli.product.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import ch.einkaufli.product.model.Product;

/** Spring Data generates findAll, findById, save, deleteById etc. */
public interface ProductRepository extends JpaRepository<Product, Long> {
}
