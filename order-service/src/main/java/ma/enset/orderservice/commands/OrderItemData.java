
package ma.enset.orderservice.commands;

import java.math.BigDecimal;

public record OrderItemData(

        String sku,

        String productName,

        Integer quantity,

        BigDecimal unitPrice,

        BigDecimal discount

) {
    public OrderItemData {
        if (discount == null) {
            discount = BigDecimal.ZERO;
        }
    }
}
