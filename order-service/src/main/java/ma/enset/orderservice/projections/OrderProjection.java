package ma.enset.orderservice.projections;

import lombok.RequiredArgsConstructor;

import ma.enset.orderservice.events.*;
import ma.enset.orderservice.entities.*;
import ma.enset.orderservice.repositories.OrderViewRepository;

import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class OrderProjection {

    private final OrderViewRepository repository;

    // Quand une commande est créée
    @EventHandler
    @Transactional
    public void on(OrderCreatedEvent event) {

        OrderView order = OrderView.builder()
                .id(event.orderId())
                .customerId(event.customerId())
                .status("CREATED")
                .totalAmount(event.totalAmount())
                .createdAt(LocalDateTime.now())
                .build();

        event.items().forEach(item -> {

            OrderLineView line = OrderLineView.builder()
                    .sku(item.sku())
                    .productName(item.productName())
                    .quantity(item.quantity())
                    .unitPrice(item.unitPrice())
                    .discount(item.discount())
                    .build();
            order.getItems().add(line);
        });

        repository.save(order);
    }

    // Quand une commande est confirmée
    @EventHandler
    @Transactional
    public void on(OrderConfirmedEvent event) {

        repository.findById(event.orderId()).ifPresent(order -> {
            order.setStatus("CONFIRMED");
            repository.save(order);
        });
    }

    // Quand une commande est annulée
    @EventHandler
    @Transactional
    public void on(OrderCancelledEvent event) {

        repository.findById(event.orderId()).ifPresent(order -> {
            order.setStatus("CANCELLED");
            repository.save(order);
        });
    }
}