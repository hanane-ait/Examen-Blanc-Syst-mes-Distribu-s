package ma.enset.inventoryservice.dto;

public record StockAvailabilityResponse(
        String sku,
        Integer requestedQuantity,
        Integer availableQuantity,
        boolean available
) {}