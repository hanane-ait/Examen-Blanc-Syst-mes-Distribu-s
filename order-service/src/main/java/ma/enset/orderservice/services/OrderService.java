package ma.enset.orderservice.services;
import ma.enset.orderservice.dto.CustomerResponse;
import ma.enset.orderservice.dto.InventoryResponse;
import ma.enset.orderservice.dto.StockAvailabilityResponse;
import lombok.RequiredArgsConstructor;

import ma.enset.orderservice.clients.CustomerClient;
import ma.enset.orderservice.clients.InventoryClient;
import ma.enset.orderservice.dto.InventoryResponse;
import ma.enset.orderservice.dto.StockAvailabilityResponse;

import ma.enset.orderservice.commands.*;
import ma.enset.orderservice.dto.*;
import ma.enset.orderservice.entities.OrderView;
import ma.enset.orderservice.repositories.OrderViewRepository;

import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final CommandGateway commandGateway;
    private final OrderViewRepository repository;

    private final CustomerClient customerClient;
    private final InventoryClient inventoryClient;

    // Créer une commande avec validation des autres microservices
    public String createOrder(CreateOrderRequest request) {

        // 1. Vérifier que le client existe
        customerClient.getCustomer(request.customerId());

        // 2. Regrouper les quantités par SKU
        Map<String, Integer> quantitiesBySku = new LinkedHashMap<>();

        for (OrderLineRequest item : request.items()) {
            quantitiesBySku.merge(
                    item.sku(),
                    item.quantity(),
                    Integer::sum
            );
        }

        // 3. Récupérer les produits et vérifier les stocks
        Map<String, InventoryResponse> productsBySku =
                new HashMap<>();

        for (Map.Entry<String, Integer> entry
                : quantitiesBySku.entrySet()) {

            String sku = entry.getKey();
            Integer requestedQuantity = entry.getValue();

            InventoryResponse product =
                    inventoryClient.getProductBySku(sku);

            StockAvailabilityResponse availability =
                    inventoryClient.checkAvailability(
                            sku,
                            requestedQuantity
                    );

            if (!availability.available()) {
                throw new IllegalStateException(
                        "Stock insuffisant pour le produit " + sku
                                + ". Quantité demandée : "
                                + requestedQuantity
                                + ", quantité disponible : "
                                + availability.availableQuantity()
                );
            }

            productsBySku.put(sku, product);
        }

        // 4. Construire les lignes avec les vrais prix du stock
        List<OrderItemData> items = request.items()
                .stream()
                .map(item -> {

                    InventoryResponse product =
                            productsBySku.get(item.sku());

                    return new OrderItemData(
                            product.sku(),
                            product.productName(),
                            item.quantity(),
                            product.price(),
                            item.discount()
                    );
                })
                .toList();

        // 5. Calculer le montant total après remise
        BigDecimal totalAmount = items.stream()
                .map(item -> {

                    BigDecimal subtotal = item.unitPrice()
                            .multiply(
                                    BigDecimal.valueOf(item.quantity())
                            );

                    BigDecimal discountAmount = subtotal
                            .multiply(item.discount())
                            .divide(
                                    new BigDecimal("100"),
                                    2,
                                    RoundingMode.HALF_UP
                            );

                    return subtotal.subtract(discountAmount);
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);

        // 6. Préparer la commande Axon
        String orderId = UUID.randomUUID().toString();

        CreateOrderCommand command = new CreateOrderCommand(
                orderId,
                request.customerId(),
                items,
                totalAmount,
                request.deliveryDate(),
                request.deliveryAddress()
        );

        // 7. Diminuer le stock et créer la commande
        // En cas d'échec, restaurer les stocks déjà diminués.

        List<Map.Entry<Long, Integer>> decreasedStocks =
                new ArrayList<>();

        try {

            for (Map.Entry<String, Integer> entry
                    : quantitiesBySku.entrySet()) {

                InventoryResponse product =
                        productsBySku.get(entry.getKey());

                Integer quantity = entry.getValue();

                inventoryClient.decreaseStock(
                        product.id(),
                        quantity
                );

                decreasedStocks.add(
                        new AbstractMap.SimpleEntry<>(
                                product.id(),
                                quantity
                        )
                );
            }

            // Envoyer la commande à Axon
            commandGateway.sendAndWait(command);

            return orderId;

        } catch (RuntimeException exception) {

            // Compensation : restaurer les stocks diminués
            for (int i = decreasedStocks.size() - 1; i >= 0; i--) {

                Map.Entry<Long, Integer> stock =
                        decreasedStocks.get(i);

                try {

                    inventoryClient.increaseStock(
                            stock.getKey(),
                            stock.getValue()
                    );

                } catch (RuntimeException compensationException) {

                    exception.addSuppressed(compensationException);
                }
            }

            throw exception;
        }
    }

    // Confirmer une commande
    public void confirmOrder(String orderId) {
        commandGateway.sendAndWait(
                new ConfirmOrderCommand(orderId)
        );
    }

    // Annuler une commande
    public void cancelOrder(String orderId) {
        commandGateway.sendAndWait(
                new CancelOrderCommand(orderId)
        );
    }

    public void prepareOrder(String orderId) {
        commandGateway.sendAndWait(
                new PrepareOrderCommand(orderId)
        );
    }

    public void shipOrder(String orderId) {
        commandGateway.sendAndWait(
                new ShipOrderCommand(orderId)
        );
    }

    public void deliverOrder(String orderId) {
        commandGateway.sendAndWait(
                new DeliverOrderCommand(orderId)
        );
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