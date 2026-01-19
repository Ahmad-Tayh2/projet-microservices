package org.projet.ecommerce.order.order.cqrs.projections;

import lombok.RequiredArgsConstructor;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.queryhandling.QueryHandler;
import org.projet.ecommerce.order.order.*;
import org.projet.ecommerce.order.order.cqrs.events.OrderCreatedEvent;
import org.projet.ecommerce.order.orderline.OrderLineRequest;
import org.projet.ecommerce.order.orderline.OrderLineService;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class OrderProjection {

    private final OrderRepository repository;
    private final OrderMapper mapper;
    private final OrderLineService orderLineService;

    @EventHandler
    @Transactional  // ✅ AJOUTÉ
    public void on(OrderCreatedEvent event) {
        System.out.println("========================================");
        System.out.println("📦 PROJECTION: Processing OrderCreatedEvent");
        System.out.println("  Order ID: " + event.id());
        System.out.println("  Reference: " + event.reference());
        System.out.println("========================================");

        // 1. Créer et sauvegarder l'Order
        Order order = Order.builder()
                .id(event.id())
                .reference(event.reference())
                .totalAmount(event.amount())
                .paymentMethod(event.paymentMethod())
                .customerId(event.customerId())
                .build();

        repository.save(order);
        System.out.println("✅ Order saved");

        // 2. Créer les OrderLines
        System.out.println("📝 Creating " + event.products().size() + " order lines...");
        event.products().forEach(product -> {
            orderLineService.saveOrderLine(new OrderLineRequest(
                    null,
                    event.id(),
                    product.productId(),
                    product.quantity()
            ));
        });

        System.out.println("✅ All order lines created");
        System.out.println("========================================");
    }

    @QueryHandler
    @Transactional(readOnly = true)
    public OrderListResponse handle(GetAllOrdersQuery query) {  // ✅ CHANGÉ : Retourne OrderListResponse
        List<OrderResponse> orders = repository.findAll().stream()
                .map(mapper::fromOrder)
                .collect(Collectors.toList());

        return new OrderListResponse(orders);
    }

    @QueryHandler
    @Transactional(readOnly = true)
    public OrderResponse handle(GetOrderByIdQuery query) {
        return repository.findById(query.id())
                .map(mapper::fromOrder)
                .orElseThrow(() -> new RuntimeException("Order not found"));
    }
}
