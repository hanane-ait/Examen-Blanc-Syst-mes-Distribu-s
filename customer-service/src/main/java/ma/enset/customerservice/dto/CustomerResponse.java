package ma.enset.customerservice.dto;

public record CustomerResponse(
        Long id,
        String name,
        String email
) {}