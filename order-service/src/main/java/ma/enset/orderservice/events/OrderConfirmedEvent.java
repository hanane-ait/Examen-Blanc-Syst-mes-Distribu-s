package ma.enset.orderservice.events;

public record OrderConfirmedEvent(
        String orderId
) {
}