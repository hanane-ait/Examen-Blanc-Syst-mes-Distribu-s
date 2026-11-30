package ma.enset.inventoryservice.services;

import lombok.RequiredArgsConstructor;
import ma.enset.inventoryservice.dto.*;
import ma.enset.inventoryservice.entities.InventoryItem;
import ma.enset.inventoryservice.exceptions.*;
import ma.enset.inventoryservice.repositories.InventoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class InventoryService {

    private final InventoryRepository inventoryRepository;

    // Conversion Entity vers DTO
    private InventoryResponse toResponse(InventoryItem item) {
        return new InventoryResponse(
                item.getId(),
                item.getSku(),
                item.getProductName(),
                item.getDescription(),
                item.getQuantity(),
                item.getPrice()
        );
    }

    // Ajouter un produit
    public InventoryResponse createItem(InventoryRequest request) {

        if (inventoryRepository.existsBySku(request.sku())) {
            throw new DuplicateSkuException(request.sku());
        }

        InventoryItem item = InventoryItem.builder()
                .sku(request.sku())
                .productName(request.productName())
                .description(request.description())
                .quantity(request.quantity())
                .price(request.price())
                .build();

        return toResponse(inventoryRepository.save(item));
    }

    // Récupérer tous les produits
    @Transactional(readOnly = true)
    public List<InventoryResponse> getAllItems() {

        return inventoryRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // Récupérer un produit par ID
    @Transactional(readOnly = true)
    public InventoryResponse getItemById(Long id) {

        InventoryItem item = inventoryRepository.findById(id)
                .orElseThrow(() -> new InventoryNotFoundException(id));

        return toResponse(item);
    }

    // Récupérer un produit par SKU
    @Transactional(readOnly = true)
    public InventoryResponse getItemBySku(String sku) {

        InventoryItem item = inventoryRepository.findBySku(sku)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Produit introuvable avec le SKU : " + sku
                        ));

        return toResponse(item);
    }

    // Modifier un produit
    public InventoryResponse updateItem(
            Long id, InventoryRequest request) {

        InventoryItem item = inventoryRepository.findById(id)
                .orElseThrow(() -> new InventoryNotFoundException(id));

        inventoryRepository.findBySku(request.sku())
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new DuplicateSkuException(request.sku());
                });

        item.setSku(request.sku());
        item.setProductName(request.productName());
        item.setDescription(request.description());
        item.setQuantity(request.quantity());
        item.setPrice(request.price());

        return toResponse(inventoryRepository.save(item));
    }

    // Supprimer un produit
    public void deleteItem(Long id) {

        InventoryItem item = inventoryRepository.findById(id)
                .orElseThrow(() -> new InventoryNotFoundException(id));

        inventoryRepository.delete(item);
    }

    // Vérifier la disponibilité du stock
    @Transactional(readOnly = true)
    public StockAvailabilityResponse checkAvailability(
            String sku, Integer requestedQuantity) {

        if (requestedQuantity == null || requestedQuantity <= 0) {
            throw new IllegalArgumentException(
                    "La quantité demandée doit être supérieure à zéro"
            );
        }

        InventoryItem item = inventoryRepository.findBySku(sku)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Produit introuvable avec le SKU : " + sku
                        ));

        boolean available =
                item.getQuantity() >= requestedQuantity;

        return new StockAvailabilityResponse(
                sku,
                requestedQuantity,
                item.getQuantity(),
                available
        );
    }

    // Diminuer le stock après une commande
    public InventoryResponse decreaseStock(
            Long id, Integer quantity) {

        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException(
                    "La quantité doit être supérieure à zéro"
            );
        }

        InventoryItem item = inventoryRepository.findById(id)
                .orElseThrow(() -> new InventoryNotFoundException(id));

        if (item.getQuantity() < quantity) {
            throw new InsufficientStockException(item.getSku());
        }

        item.setQuantity(item.getQuantity() - quantity);

        return toResponse(inventoryRepository.save(item));
    }

    // Augmenter le stock après un réapprovisionnement
    public InventoryResponse increaseStock(
            Long id, Integer quantity) {

        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException(
                    "La quantité doit être supérieure à zéro"
            );
        }

        InventoryItem item = inventoryRepository.findById(id)
                .orElseThrow(() -> new InventoryNotFoundException(id));

        item.setQuantity(item.getQuantity() + quantity);

        return toResponse(inventoryRepository.save(item));
    }
}