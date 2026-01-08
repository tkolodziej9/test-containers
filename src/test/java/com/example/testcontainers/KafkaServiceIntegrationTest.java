package com.example.testcontainers;

import org.apache.kafka.clients.producer.RecordMetadata;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.junit4.SpringRunner;
import org.testcontainers.containers.MongoDBContainer;
import org.testcontainers.containers.output.OutputFrame;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.kafka.KafkaContainer;
import org.testcontainers.utility.DockerImageName;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.function.Function;

import static java.util.Objects.nonNull;
import static org.awaitility.Awaitility.await;

@SpringBootTest
@Testcontainers
@RunWith(SpringRunner.class)
@ActiveProfiles("test")
public class KafkaServiceIntegrationTest {

    @Container
    private static MongoDBContainer MONGO;

    @Container
    private static final KafkaContainer KAFKA;

    static {
        MONGO = new MongoDBContainer(DockerImageName.parse("mongo:8-noble"));

        KAFKA = new KafkaContainer(DockerImageName.parse("apache/kafka-native:3.8.0"))
                .dependsOn(MONGO);
        KAFKA.start();
    }

    @DynamicPropertySource
    static void overrideProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.kafka.bootstrap-servers", KAFKA::getBootstrapServers);
    }

    @Autowired
    private ProductService productService;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private KafkaService kafkaService;

    @Test
    public void send_test() throws ExecutionException, InterruptedException {
        productRepository.deleteAll();

        for (int idx = 0; idx < 10; idx++) {
            Product product = new Product("id-" + idx, "Name-" + idx, "Description-" + idx);
            Product dbProduct = productService.saveProduct(product);
            RecordMetadata recordMetadata = kafkaService.send(dbProduct);
            System.out.println("recordMetaData: " + recordMetadata + ", product: " + dbProduct);
        }

        Function<List<Product>, Boolean> allProductsConsumedFunction = list -> list.stream()
                .allMatch(it -> nonNull(it.getConsumedAt()));

        await()
                .atMost(Duration.ofSeconds(15))
                .pollInterval(Duration.ofSeconds(1))
                .until(() -> allProductsConsumedFunction.apply(productService.getAllProducts()));

        productService.printAllProducts();

//        System.out.println("kafka container logs:");
//        System.out.println(KAFKA.getLogs(OutputFrame.OutputType.STDOUT));
    }

}
