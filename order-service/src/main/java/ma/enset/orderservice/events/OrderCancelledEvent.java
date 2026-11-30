package ma.enset.orderservice.events;

public record OrderCancelledEvent(
        String orderId
) {
}