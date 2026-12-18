package ch.einkaufli.product.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ch.einkaufli.product.service.ProductService;

/** REST API of the product catalogue. Paths start with /products because the gateway forwards /products/** here. */
@RestController
@RequestMapping("/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }
}
