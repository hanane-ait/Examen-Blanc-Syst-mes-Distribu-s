package ma.enset.orderservice.dto;

public record CustomerResponse(
        Long id,
        String name,
        String email
) {}