package ma.enset.inventoryservice.controllers;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import ma.enset.inventoryservice.dto.*;
import ma.enset.inventoryservice.services.InventoryService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    // Ajouter un produit
    @PostMapping
    public ResponseEntity<InventoryResponse> createItem(
            @Valid @RequestBody InventoryRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(inventoryService.createItem(request));
    }

    // Récupérer tous les produits
    @GetMapping
    public ResponseEntity<List<InventoryResponse>> getAllItems() {

        return ResponseEntity.ok(inventoryService.getAllItems());
    }

    // Récupérer un produit par ID
    @GetMapping("/{id}")
    public ResponseEntity<InventoryResponse> getItemById(
            @PathVariable Long id) {

        return ResponseEntity.ok(inventoryService.getItemById(id));
    }

    // Récupérer un produit par SKU
    @GetMapping("/sku/{sku}")
    public ResponseEntity<InventoryResponse> getItemBySku(
            @PathVariable String sku) {

        return ResponseEntity.ok(inventoryService.getItemBySku(sku));
    }

    // Modifier un produit
    @PutMapping("/{id}")
    public ResponseEntity<InventoryResponse> updateItem(
            @PathVariable Long id,
            @Valid @RequestBody InventoryRequest request) {

        return ResponseEntity.ok(
                inventoryService.updateItem(id, request)
        );
    }

    // Supprimer un produit
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteItem(
            @PathVariable Long id) {

        inventoryService.deleteItem(id);

        return ResponseEntity.noContent().build();
    }

    // Vérifier la disponibilité
    @GetMapping("/check")
    public ResponseEntity<StockAvailabilityResponse> checkAvailability(
            @RequestParam String sku,
            @RequestParam @Positive Integer quantity) {

        return ResponseEntity.ok(
                inventoryService.checkAvailability(sku, quantity)
        );
    }

    // Diminuer le stock
    @PostMapping("/{id}/decrease")
    public ResponseEntity<InventoryResponse> decreaseStock(
            @PathVariable Long id,
            @RequestParam @Positive Integer quantity) {

        return ResponseEntity.ok(
                inventoryService.decreaseStock(id, quantity)
        );
    }

    // Augmenter le stock
    @PostMapping("/{id}/increase")
    public ResponseEntity<InventoryResponse> increaseStock(
            @PathVariable Long id,
            @RequestParam @Positive Integer quantity) {

        return ResponseEntity.ok(
                inventoryService.increaseStock(id, quantity)
        );
    }
}