package ma.enset.orderservice.dto;


public record StockAvailabilityResponse(
        String sku,
        Integer requestedQuantity,
        Integer availableQuantity,
        boolean available
) {}