package ma.enset.inventoryservice.dto;

import java.math.BigDecimal;

public record InventoryResponse(
        Long id,
        String sku,
        String productName,
        String description,
        Integer quantity,
        BigDecimal price
) {}