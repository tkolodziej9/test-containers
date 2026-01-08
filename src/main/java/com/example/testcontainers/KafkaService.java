package com.example.testcontainers;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.concurrent.ExecutionException;

@Service
public class KafkaService {

    private final KafkaTemplate<String, Product> kafkaTemplate;
    private final ProductService productService;

    public KafkaService(KafkaTemplate<String, Product> kafkaTemplate, ProductService productService) {
        this.kafkaTemplate = kafkaTemplate;
        this.productService = productService;
    }

    public RecordMetadata send(Product product) throws ExecutionException, InterruptedException {
        return kafkaTemplate.send("products", product).get().getRecordMetadata();
    }

    @KafkaListener(topics = "products")
    public void consume(ConsumerRecord<String, Product> productRecord) {
        Product productEvent = productRecord.value();

        Product dbProduct = productService.getProduct(productEvent.getName());
        dbProduct.setConsumedAt(LocalDateTime.now());
        Product updatedProduct = productService.saveProduct(dbProduct);

        System.out.println("consumed: " + updatedProduct);
    }

}
