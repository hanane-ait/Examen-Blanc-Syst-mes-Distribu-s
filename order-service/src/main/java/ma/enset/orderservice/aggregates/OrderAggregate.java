package ma.enset.orderservice.aggregates;

import ma.enset.orderservice.commands.*;
import ma.enset.orderservice.events.*;

import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;

import static org.axonframework.modelling.command.AggregateLifecycle.apply;

@Aggregate
public class OrderAggregate {

    @AggregateIdentifier
    private String orderId;

    private Long customerId;

    private String status;

    // Constructeur qui traite la commande de création
    public OrderAggregate() {
    }

    @CommandHandler
    public OrderAggregate(CreateOrderCommand command) {

        apply(new OrderCreatedEvent(
                command.orderId(),
                command.customerId(),
                command.items(),
                command.totalAmount()
        ));
    }

    // Confirmer une commande
    @CommandHandler
    public void handle(ConfirmOrderCommand command) {

        if (!"CREATED".equals(status)) {
            throw new IllegalStateException(
                    "Seule une commande CREATED peut être confirmée"
            );
        }

        apply(new OrderConfirmedEvent(orderId));
    }

    // Annuler une commande
    @CommandHandler
    public void handle(CancelOrderCommand command) {

        if (!"CREATED".equals(status)) {
            throw new IllegalStateException(
                    "Seule une commande CREATED peut être annulée"
            );
        }

        apply(new OrderCancelledEvent(orderId));
    }

    // Reconstruction de l'état après création
    @EventSourcingHandler
    public void on(OrderCreatedEvent event) {

        this.orderId = event.orderId();
        this.customerId = event.customerId();
        this.status = "CREATED";
    }

    // Reconstruction après confirmation
    @EventSourcingHandler
    public void on(OrderConfirmedEvent event) {

        this.status = "CONFIRMED";
    }

    // Reconstruction après annulation
    @EventSourcingHandler
    public void on(OrderCancelledEvent event) {

        this.status = "CANCELLED";
    }
}