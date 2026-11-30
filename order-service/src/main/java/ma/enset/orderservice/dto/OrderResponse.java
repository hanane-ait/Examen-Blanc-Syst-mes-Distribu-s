package ma.enset.orderservice.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderResponse(
        String id,
        Long customerId,
        String status,
        BigDecimal totalAmount,
        LocalDateTime createdAt,
        LocalDateTime deliveryDate,
        String deliveryAddress,
        List<OrderLineResponse> items
) {
}