
package ma.enset.orderservice.commands;

import java.math.BigDecimal;

public record OrderItemData(
        String sku,
        String productName,
        Integer quantity,
        BigDecimal unitPrice
) {
}
