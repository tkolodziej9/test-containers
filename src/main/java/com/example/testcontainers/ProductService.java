package com.example.testcontainers;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public Product saveProduct(Product product) {
        return productRepository.save(product);
    }

    public Product getProduct(String name) {
        return productRepository.findByName(name).orElse(null);
    }

    public List<Product> getAllProducts() {
        List<Product> products = new ArrayList<>();
        productRepository.findAll().forEach(it -> products.add(it));
        return products;
    }

    public void printAllProducts() {
        productRepository.findAll().forEach(it -> System.out.println(it));
    }

}
