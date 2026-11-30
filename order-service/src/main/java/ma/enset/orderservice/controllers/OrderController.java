package ma.enset.orderservice.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import ma.enset.orderservice.dto.*;
import ma.enset.orderservice.services.OrderService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    // Créer une commande
    @PostMapping
    public ResponseEntity<Map<String, String>> createOrder(
            @Valid @RequestBody CreateOrderRequest request) {

        String orderId = orderService.createOrder(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of(
                        "orderId", orderId,
                        "message", "Commande créée avec succès"
                ));
    }

    // Récupérer toutes les commandes
    @GetMapping
    public ResponseEntity<List<OrderResponse>> getAllOrders() {

        return ResponseEntity.ok(orderService.getAllOrders());
    }

    // Récupérer une commande par ID
    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getOrderById(
            @PathVariable String id) {

        return ResponseEntity.ok(orderService.getOrderById(id));
    }

    // Récupérer les commandes d'un client
    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<OrderResponse>> getOrdersByCustomer(
            @PathVariable Long customerId) {

        return ResponseEntity.ok(
                orderService.getOrdersByCustomer(customerId)
        );
    }

    // Récupérer les commandes par statut
    @GetMapping("/status/{status}")
    public ResponseEntity<List<OrderResponse>> getOrdersByStatus(
            @PathVariable String status) {

        return ResponseEntity.ok(
                orderService.getOrdersByStatus(status)
        );
    }

    // Confirmer une commande
    @PutMapping("/{id}/confirm")
    public ResponseEntity<Map<String, String>> confirmOrder(
            @PathVariable String id) {

        orderService.confirmOrder(id);

        return ResponseEntity.ok(
                Map.of("message", "Commande confirmée", "orderId", id)
        );
    }

    // Annuler une commande
    @PutMapping("/{id}/cancel")
    public ResponseEntity<Map<String, String>> cancelOrder(
            @PathVariable String id) {

        orderService.cancelOrder(id);

        return ResponseEntity.ok(
                Map.of("message", "Commande annulée", "orderId", id)
        );
    }

    @PutMapping("/{id}/prepare")
    public ResponseEntity<Map<String, String>> prepareOrder(@PathVariable String id) {
        orderService.prepareOrder(id);
        return ResponseEntity.ok(Map.of("message", "Commande en préparation", "orderId", id));
    }

    @PutMapping("/{id}/ship")
    public ResponseEntity<Map<String, String>> shipOrder(@PathVariable String id) {
        orderService.shipOrder(id);
        return ResponseEntity.ok(Map.of("message", "Commande expédiée", "orderId", id));
    }

    @PutMapping("/{id}/deliver")
    public ResponseEntity<Map<String, String>> deliverOrder(@PathVariable String id) {
        orderService.deliverOrder(id);
        return ResponseEntity.ok(Map.of("message", "Commande livrée", "orderId", id));
    }
}
