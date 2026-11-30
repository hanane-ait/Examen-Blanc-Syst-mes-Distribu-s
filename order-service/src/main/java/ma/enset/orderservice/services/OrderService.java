package ma.enset.orderservice.services;

import lombok.RequiredArgsConstructor;

import ma.enset.orderservice.commands.*;
import ma.enset.orderservice.dto.*;
import ma.enset.orderservice.entities.OrderView;
import ma.enset.orderservice.repositories.OrderViewRepository;

import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final CommandGateway commandGateway;
    private final OrderViewRepository repository;

    // Créer une commande
    public String createOrder(CreateOrderRequest request) {

        String orderId = UUID.randomUUID().toString();

        // Transformer les lignes en OrderItemData
        List<OrderItemData> items = new ArrayList<>(
                request.items()
                        .stream()
                        .map(item -> new OrderItemData(
                                item.sku(),
                                item.productName(),
                                item.quantity(),
                                item.unitPrice(),
                                item.discount()
                        ))
                        .toList()
        );

        // Calculer le montant total après remise
        BigDecimal totalAmount = items.stream()
                .map(item -> {
                    BigDecimal subtotal = item.unitPrice()
                            .multiply(BigDecimal.valueOf(item.quantity()));

                    BigDecimal discountAmount = subtotal
                            .multiply(item.discount())
                            .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);

                    return subtotal.subtract(discountAmount);
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);

        // Créer la commande Axon
        CreateOrderCommand command = new CreateOrderCommand(
                orderId,
                request.customerId(),
                items,
                totalAmount,
                request.deliveryDate(),
                request.deliveryAddress()
        );

        commandGateway.sendAndWait(command);

        return orderId;
    }

    // Confirmer une commande
    public void confirmOrder(String orderId) {
        commandGateway.sendAndWait(new ConfirmOrderCommand(orderId));
    }

    // Annuler une commande
    public void cancelOrder(String orderId) {
        commandGateway.sendAndWait(new CancelOrderCommand(orderId));
    }

    public void prepareOrder(String orderId) {
        commandGateway.sendAndWait(new PrepareOrderCommand(orderId));
    }

    public void shipOrder(String orderId) {
        commandGateway.sendAndWait(new ShipOrderCommand(orderId));
    }

    public void deliverOrder(String orderId) {
        commandGateway.sendAndWait(new DeliverOrderCommand(orderId));
    }

    // Convertir la projection en DTO
    private OrderResponse toResponse(OrderView order) {

        List<OrderLineResponse> items = order.getItems()
                .stream()
                .map(item -> new OrderLineResponse(
                        item.getSku(),
                        item.getProductName(),
                        item.getQuantity(),
                        item.getUnitPrice(),
                        item.getDiscount()
                ))
                .toList();

        return new OrderResponse(
                order.getId(),
                order.getCustomerId(),
                order.getStatus(),
                order.getTotalAmount(),
                order.getCreatedAt(),
                order.getDeliveryDate(),
                order.getDeliveryAddress(),
                items
        );
    }

    // Récupérer toutes les commandes
    @Transactional(readOnly = true)
    public List<OrderResponse> getAllOrders() {
        return repository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // Récupérer une commande par son identifiant
    @Transactional(readOnly = true)
    public OrderResponse getOrderById(String id) {

        OrderView order = repository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Commande introuvable : " + id
                        )
                );

        return toResponse(order);
    }

    // Récupérer les commandes d'un client
    @Transactional(readOnly = true)
    public List<OrderResponse> getOrdersByCustomer(Long customerId) {
        return repository.findByCustomerId(customerId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // Récupérer les commandes par statut
    @Transactional(readOnly = true)
    public List<OrderResponse> getOrdersByStatus(String status) {
        return repository.findByStatus(status.toUpperCase())
                .stream()
                .map(this::toResponse)
                .toList();
    }
}