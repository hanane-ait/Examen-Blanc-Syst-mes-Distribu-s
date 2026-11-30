
package ma.enset.orderservice.events;

import ma.enset.orderservice.commands.OrderItemData;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderCreatedEvent(

        String orderId,

        Long customerId,

        List<OrderItemData> items,

        BigDecimal totalAmount,

        LocalDateTime deliveryDate,

        String deliveryAddress

) {
}
