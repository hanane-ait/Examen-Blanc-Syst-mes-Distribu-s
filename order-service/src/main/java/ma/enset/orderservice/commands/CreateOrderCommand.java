
package ma.enset.orderservice.commands;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record CreateOrderCommand(

        @TargetAggregateIdentifier
        String orderId,

        Long customerId,

        List<OrderItemData> items,

        BigDecimal totalAmount,

        LocalDateTime deliveryDate,

        String deliveryAddress

) {
}
