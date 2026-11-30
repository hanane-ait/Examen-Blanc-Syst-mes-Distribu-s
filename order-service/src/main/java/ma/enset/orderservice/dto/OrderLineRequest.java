package ma.enset.orderservice.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record OrderLineRequest(

        @NotBlank(message = "Le SKU est obligatoire")
        String sku,

        @NotBlank(message = "Le nom du produit est obligatoire")
        String productName,

        @NotNull
        @Positive(message = "La quantité doit être supérieure à zéro")
        Integer quantity,

        @NotNull
        @DecimalMin(value = "0.01", message = "Le prix doit être positif")
        BigDecimal unitPrice

) {
}