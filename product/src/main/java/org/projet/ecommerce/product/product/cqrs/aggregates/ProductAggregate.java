package org.projet.ecommerce.product.product.cqrs.aggregates;

import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;
import org.projet.ecommerce.product.product.cqrs.commands.CreateProductCommand;
import org.projet.ecommerce.product.product.cqrs.commands.UpdateProductQuantityCommand;
import org.projet.ecommerce.product.product.cqrs.events.ProductCreatedEvent;
import org.projet.ecommerce.product.product.cqrs.events.ProductQuantityUpdatedEvent;

import java.math.BigDecimal;

@Aggregate
public class ProductAggregate {

    @AggregateIdentifier
    private Integer id;
    private String name;
    private String description;
    private double availableQuantity;
    private BigDecimal price;
    private Integer categoryId;

    public ProductAggregate() {
        System.out.println("🏗️ ProductAggregate: Empty constructor called");
    }

    @CommandHandler
    public ProductAggregate(CreateProductCommand command) {
        System.out.println("========================================");
        System.out.println("📦 ProductAggregate: Handling CreateProductCommand");
        System.out.println("  ID: " + command.id());
        System.out.println("  Name: " + command.name());
        System.out.println("  CategoryId: " + command.categoryId());
        System.out.println("========================================");

        try {
            ProductCreatedEvent event = ProductCreatedEvent.builder()
                    .id(command.id())
                    .name(command.name())
                    .description(command.description())
                    .availableQuantity(command.availableQuantity())
                    .price(command.price())
                    .categoryId(command.categoryId())
                    .build();

            System.out.println("🚀 Applying ProductCreatedEvent: " + event);
            AggregateLifecycle.apply(event);
            System.out.println("✅ Event applied successfully");

        } catch (Exception e) {
            System.err.println("❌ ERROR in ProductAggregate CommandHandler:");
            e.printStackTrace();
            throw e;
        }
    }

    @CommandHandler
    public void handle(UpdateProductQuantityCommand command) {
        System.out.println("📦 Handling UpdateProductQuantityCommand for ID: " + command.id());

        if (this.availableQuantity < command.quantity()) {
            throw new RuntimeException("Insufficient stock");
        }
        AggregateLifecycle.apply(new ProductQuantityUpdatedEvent(command.id(), command.quantity()));
    }

    @EventSourcingHandler
    public void on(ProductCreatedEvent event) {
        System.out.println("========================================");
        System.out.println("📥 ProductAggregate: Handling ProductCreatedEvent");
        System.out.println("  ID: " + event.id());
        System.out.println("  Name: " + event.name());
        System.out.println("========================================");

        this.id = event.id();
        this.name = event.name();
        this.description = event.description();
        this.availableQuantity = event.availableQuantity();
        this.price = event.price();
        this.categoryId = event.categoryId();

        System.out.println("✅ Aggregate state updated");
    }

    @EventSourcingHandler
    public void on(ProductQuantityUpdatedEvent event) {
        this.availableQuantity -= event.quantity();
    }
}
