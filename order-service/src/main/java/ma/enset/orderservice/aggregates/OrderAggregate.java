package ma.enset.orderservice.aggregates;

import ma.enset.orderservice.commands.*;
import ma.enset.orderservice.events.*;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;
import java.time.LocalDateTime;
import static org.axonframework.modelling.command.AggregateLifecycle.apply;

@Aggregate
public class OrderAggregate {
    @AggregateIdentifier private String orderId;
    private Long customerId;
    private String status;
    private LocalDateTime deliveryDate;
    private String deliveryAddress;

    public OrderAggregate() {}

    @CommandHandler
    public OrderAggregate(CreateOrderCommand command) {
        if (command.orderId() == null || command.orderId().isBlank()) throw new IllegalArgumentException("L'identifiant de la commande est obligatoire");
        if (command.customerId() == null || command.customerId() <= 0) throw new IllegalArgumentException("L'identifiant du client est invalide");
        if (command.items() == null || command.items().isEmpty()) throw new IllegalArgumentException("Une commande doit contenir au moins un produit");
        if (command.deliveryDate() == null || !command.deliveryDate().isAfter(LocalDateTime.now())) throw new IllegalArgumentException("La date de livraison doit être dans le futur");
        if (command.deliveryAddress() == null || command.deliveryAddress().isBlank()) throw new IllegalArgumentException("L'adresse de livraison est obligatoire");
        apply(new OrderCreatedEvent(command.orderId(), command.customerId(), command.items(), command.totalAmount(), command.deliveryDate(), command.deliveryAddress()));
    }

    // CREATED -> ACTIVATED
    @CommandHandler public void handle(ConfirmOrderCommand command) {
        requireStatus("CREATED", "Seule une commande CREATED peut être activée");
        apply(new OrderConfirmedEvent(orderId));
    }
    // CREATED ou ACTIVATED -> ABANDONED
    @CommandHandler public void handle(CancelOrderCommand command) {
        if (!"CREATED".equals(status) && !"ACTIVATED".equals(status)) throw new IllegalStateException("Cette commande ne peut plus être abandonnée");
        apply(new OrderCancelledEvent(orderId));
    }
    // ACTIVATED -> PREPARING
    @CommandHandler public void handle(PrepareOrderCommand command) {
        requireStatus("ACTIVATED", "Seule une commande ACTIVATED peut être préparée");
        apply(new OrderPreparingEvent(orderId));
    }
    // PREPARING -> SHIPPED
    @CommandHandler public void handle(ShipOrderCommand command) {
        requireStatus("PREPARING", "Seule une commande PREPARING peut être expédiée");
        apply(new OrderShippedEvent(orderId));
    }
    // SHIPPED -> DELIVERED
    @CommandHandler public void handle(DeliverOrderCommand command) {
        requireStatus("SHIPPED", "Seule une commande SHIPPED peut être livrée");
        apply(new OrderDeliveredEvent(orderId));
    }
    private void requireStatus(String expected, String message) {
        if (!expected.equals(status)) throw new IllegalStateException(message);
    }

    @EventSourcingHandler public void on(OrderCreatedEvent event) {
        orderId=event.orderId(); customerId=event.customerId(); status="CREATED"; deliveryDate=event.deliveryDate(); deliveryAddress=event.deliveryAddress();
    }
    @EventSourcingHandler public void on(OrderConfirmedEvent event) { status="ACTIVATED"; }
    @EventSourcingHandler public void on(OrderCancelledEvent event) { status="ABANDONED"; }
    @EventSourcingHandler public void on(OrderPreparingEvent event) { status="PREPARING"; }
    @EventSourcingHandler public void on(OrderShippedEvent event) { status="SHIPPED"; }
    @EventSourcingHandler public void on(OrderDeliveredEvent event) { status="DELIVERED"; }
}
