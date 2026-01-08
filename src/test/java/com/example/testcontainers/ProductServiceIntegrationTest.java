package com.example.testcontainers;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;
import org.testcontainers.containers.MongoDBContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.utility.DockerImageName;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
@RunWith(SpringRunner.class)
public class ProductServiceIntegrationTest {

    @Container
    private static MongoDBContainer MONGO = new MongoDBContainer(DockerImageName.parse("mongo:8-noble"));

    @Autowired
    private ProductService productService;

    @Autowired
    private ProductRepository productRepository;

    @Test
    public void getProduct_test() {
        productRepository.deleteAll();

        productService.saveProduct(new Product("name1", "description1"));
        productService.saveProduct(new Product("name2", "description2"));

        Product product = productService.getProduct("name1");

        assertNotNull(product.getId());
        assertEquals("name1", product.getName());
        assertEquals("description1", product.getDescription());
    }

}
