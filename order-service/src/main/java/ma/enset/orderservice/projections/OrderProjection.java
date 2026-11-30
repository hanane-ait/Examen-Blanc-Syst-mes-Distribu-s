package ma.enset.orderservice.projections;

import lombok.RequiredArgsConstructor;

import ma.enset.orderservice.entities.OrderLineView;
import ma.enset.orderservice.entities.OrderView;
import ma.enset.orderservice.events.OrderCreatedEvent;
import ma.enset.orderservice.events.OrderConfirmedEvent;
import ma.enset.orderservice.events.OrderCancelledEvent;
import ma.enset.orderservice.events.OrderPreparingEvent;
import ma.enset.orderservice.events.OrderShippedEvent;
import ma.enset.orderservice.events.OrderDeliveredEvent;
import ma.enset.orderservice.repositories.OrderViewRepository;

import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class OrderProjection {

    private final OrderViewRepository repository;

    // Événement : création d'une commande
    @EventHandler
    public void on(OrderCreatedEvent event) {

        // Transformer les lignes de commande
        List<OrderLineView> items = event.items()
                .stream()
                .map(item -> OrderLineView.builder()
                        .sku(item.sku())
                        .productName(item.productName())
                        .quantity(item.quantity())
                        .unitPrice(item.unitPrice())
                        .discount(item.discount())
                        .build())
                .toList();

        // Construire la vue de la commande
        OrderView order = OrderView.builder()
                .id(event.orderId())
                .customerId(event.customerId())
                .status("CREATED")
                .totalAmount(event.totalAmount())
                .createdAt(LocalDateTime.now())
                .deliveryDate(event.deliveryDate())
                .deliveryAddress(event.deliveryAddress())
                .items(items)
                .build();

        // Sauvegarder dans MySQL
        repository.save(order);
    }

    // Événement : confirmation d'une commande
    @EventHandler
    public void on(OrderConfirmedEvent event) {

        OrderView order = repository.findById(event.orderId())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Commande introuvable : " + event.orderId()
                        )
                );

        order.setStatus("ACTIVATED");

        repository.save(order);
    }

    // Événement : annulation d'une commande
    @EventHandler
    public void on(OrderCancelledEvent event) {

        OrderView order = repository.findById(event.orderId())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Commande introuvable : " + event.orderId()
                        )
                );

        order.setStatus("ABANDONED");

        repository.save(order);
    }

    @EventHandler
    public void on(OrderPreparingEvent event) { updateStatus(event.orderId(), "PREPARING"); }

    @EventHandler
    public void on(OrderShippedEvent event) { updateStatus(event.orderId(), "SHIPPED"); }

    @EventHandler
    public void on(OrderDeliveredEvent event) { updateStatus(event.orderId(), "DELIVERED"); }

    private void updateStatus(String orderId, String status) {
        OrderView order = repository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Commande introuvable : " + orderId));
        order.setStatus(status);
        repository.save(order);
    }
}
