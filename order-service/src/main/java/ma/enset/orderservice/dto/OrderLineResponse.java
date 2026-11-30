
package ma.enset.orderservice.dto;

import java.math.BigDecimal;

public record OrderLineResponse(
        String sku,
        String productName,
        Integer quantity,
        BigDecimal unitPrice,
        BigDecimal discount
) {
}
