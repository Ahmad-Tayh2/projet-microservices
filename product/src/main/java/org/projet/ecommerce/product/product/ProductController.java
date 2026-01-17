package org.projet.ecommerce.product.product;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.github.resilience4j.retry.annotation.Retry;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.List;

@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
@Tag(name = "Product", description = "Product management APIs with CQRS pattern")
public class ProductController {

    private final ProductService service;
    private final org.axonframework.commandhandling.gateway.CommandGateway commandGateway;
    private final org.axonframework.queryhandling.QueryGateway queryGateway;


    @PostMapping
    @Operation(
        summary = "Create a new product",
        description = "Creates a new product using CQRS command pattern. Sends CreateProductCommand to Axon Server."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Product created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid input"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<Integer> createProduct(
            @RequestBody @Valid ProductRequest request
    ) {
        // return ResponseEntity.ok(service.createProduct(request));
        // Using CQRS
        Integer id = (Integer) new java.util.Random().nextInt(1000000); // Simple ID generation for demo
        commandGateway.sendAndWait(org.projet.ecommerce.product.product.cqrs.commands.CreateProductCommand.builder()
                .id(id)
                .name(request.name())
                .description(request.description())
                .availableQuantity(request.availableQuantity())
                .price(request.price())
                .categoryId(request.categoryId())
                .build());
        return ResponseEntity.ok(id);
    }

    @PostMapping("/purchase")
    @Operation(
        summary = "Purchase products",
        description = "Updates product quantities using CQRS command pattern for bulk purchase"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Products purchased successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid purchase request"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<List<ProductPurchaseResponse>> purchaseProducts(
            @RequestBody List<ProductPurchaseRequest> request
    ) {
        // For purchase, we might want to keep the service logic or use commands for each product
        // To keep it simple and consistent with CQRS, we can send commands
        for (ProductPurchaseRequest purchaseRequest : request) {
            commandGateway.sendAndWait(new org.projet.ecommerce.product.product.cqrs.commands.UpdateProductQuantityCommand(
                    purchaseRequest.productId(),
                    purchaseRequest.quantity()
            ));
        }
        return ResponseEntity.ok(service.purchaseProducts(request)); // Still using service for the response mapping for now
    }

    @GetMapping("/{product-id}")
    @Operation(
        summary = "Get product by ID",
        description = "Retrieves a product by ID using CQRS query pattern"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Product found"),
        @ApiResponse(responseCode = "404", description = "Product not found"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<ProductResponse> findById(
            @PathVariable("product-id") Integer productId
    ) {
        // return ResponseEntity.ok(service.findById(productId));
        // Using CQRS
        return ResponseEntity.ok(queryGateway.query(
                new org.projet.ecommerce.product.product.cqrs.projections.GetProductByIdQuery(productId),
                org.axonframework.messaging.responsetypes.ResponseTypes.instanceOf(ProductResponse.class)
        ).join());
    }

    @GetMapping
    @Operation(
        summary = "Get all products",
        description = "Retrieves all products using CQRS query pattern"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Products retrieved successfully"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<List<ProductResponse>> findAll() {
        return ResponseEntity.ok(service.findAll());
    }

    public ResponseEntity<List<ProductResponse>> fallback(Exception e) {
        // Log the exception for debugging
        System.err.println("Fallback triggered: " + e.getMessage());
        // Return an empty list as fallback
        return ResponseEntity.ok(Collections.emptyList());
    }
}
