package com.product.api.service;

import com.product.api.model.Product;
import com.product.api.repository.ProductRepository;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
@RequiredArgsConstructor
public class ProductService {

    // Hope I get the Job

    private static final Logger logger = LoggerFactory.getLogger(ProductService.class);

    private final ProductRepository repo;
    private final RabbitTemplate rabbitTemplate;

    @Cacheable(value = "product", key = "#id")
    public Product getProduct(Long id) {
        logger.info("Attempting to fetch product with ID: {}", id);
        return repo.findById(id).orElseThrow(() -> new RuntimeException("Not found"));
    }

    @CacheEvict(value = "product", key = "#id")
    public void deleteProduct(Long id) {
        repo.deleteById(id);
    }

    public Product createProduct(Product p) {
//        Product saved = repo.save(p);
//        rabbitTemplate.convertAndSend("product.queue", saved);
//        return saved;
        try {
            Product saved = repo.save(p);
            rabbitTemplate.convertAndSend("product.queue", saved);
            logger.info("Product created and sent to queue: {}", saved);
            return saved;
        } catch (Exception e) {
            logger.error("Failed to create product or send to queue", e);
            throw e;
        }
    }

    public Product updateProduct(Long id, Product p) {
        Product existing = getProduct(id);
        existing.setName(p.getName());
        existing.setDescription(p.getDescription());
        existing.setPrice(p.getPrice());
        return repo.save(existing);
    }
}

