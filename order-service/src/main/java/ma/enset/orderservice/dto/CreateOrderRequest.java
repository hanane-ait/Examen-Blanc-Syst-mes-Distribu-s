package ma.enset.orderservice.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.util.List;

public record CreateOrderRequest(

        @NotNull(message = "Le client est obligatoire")
        @Positive(message = "L'identifiant du client doit être positif")
        Long customerId,

        @NotEmpty(message = "La commande doit contenir au moins un produit")
        List<@Valid OrderLineRequest> items

) {
}