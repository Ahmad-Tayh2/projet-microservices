package org.projet.ecommerce.product.product.cqrs.projections;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.queryhandling.QueryHandler;
import org.projet.ecommerce.product.category.Category;
import org.projet.ecommerce.product.product.Product;
import org.projet.ecommerce.product.product.ProductRepository;
import org.projet.ecommerce.product.product.ProductResponse;
import org.projet.ecommerce.product.product.ProductMapper;
import org.projet.ecommerce.product.product.cqrs.events.ProductCreatedEvent;
import org.projet.ecommerce.product.product.cqrs.events.ProductQuantityUpdatedEvent;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class ProductProjection {

    private final ProductRepository repository;
    private final ProductMapper mapper;

    @EventHandler
    @org.springframework.transaction.annotation.Transactional
    public void on(ProductCreatedEvent event) {
        log.info("=================================================");
        log.info("Processing ProductCreatedEvent:");
        log.info("  ID: {}", event.id());
        log.info("  Name: {}", event.name());
        log.info("  CategoryId: {}", event.categoryId());
        log.info("=================================================");

        if (event.categoryId() == null || event.categoryId() == 0) {
            log.error("❌ INVALID CATEGORY ID: {}", event.categoryId());
            throw new IllegalArgumentException("Category ID cannot be null or zero");
        }

        Product product = Product.builder()
                .id(event.id())
                .name(event.name())
                .description(event.description())
                .availableQuantity(event.availableQuantity())
                .price(event.price())
                .categoryId(event.categoryId())
                .build();

        repository.save(product);
        log.info("✅ Product saved successfully with ID: {}", product.getId());
    }

    @EventHandler
    public void on(ProductQuantityUpdatedEvent event) {
        Product product = repository.findById(event.id())
                .orElseThrow(() -> new RuntimeException("Product not found"));
        product.setAvailableQuantity(product.getAvailableQuantity() - event.quantity());
        repository.save(product);
    }

    @QueryHandler
    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public java.util.List<ProductResponse> handle(GetAllProductsQuery query) {
        return repository.findAll().stream()
                .map(mapper::toProductResponse)
                .collect(Collectors.toList());
    }

    @QueryHandler
    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public ProductResponse handle(GetProductByIdQuery query) {
        return repository.findById(query.id())
                .map(mapper::toProductResponse)
                .orElseThrow(() -> new RuntimeException("Product not found"));
    }
}
