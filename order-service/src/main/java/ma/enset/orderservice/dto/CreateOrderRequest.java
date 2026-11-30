
package ma.enset.orderservice.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.time.LocalDateTime;
import java.util.List;

public record CreateOrderRequest(

        @NotNull(message = "Le client est obligatoire")
        @Positive(message = "L'identifiant du client doit être positif")
        Long customerId,

        @NotNull(message = "La date de livraison est obligatoire")
        @Future(message = "La date de livraison doit être dans le futur")
        LocalDateTime deliveryDate,

        @NotBlank(message = "L'adresse de livraison est obligatoire")
        @Size(max = 500, message = "L'adresse ne doit pas dépasser 500 caractères")
        String deliveryAddress,

        @NotEmpty(message = "La commande doit contenir au moins un produit")
        List<@Valid OrderLineRequest> items

) {
}
