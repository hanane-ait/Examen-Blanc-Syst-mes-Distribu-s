
package ma.enset.orderservice.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record OrderLineRequest(

        @NotBlank(message = "Le SKU est obligatoire")
        String sku,

        @NotBlank(message = "Le nom du produit est obligatoire")
        String productName,

        @NotNull(message = "La quantité est obligatoire")
        @Positive(message = "La quantité doit être supérieure à zéro")
        Integer quantity,

        @NotNull(message = "Le prix est obligatoire")
        @DecimalMin(value = "0.01", message = "Le prix doit être positif")
        BigDecimal unitPrice,

        @DecimalMin(value = "0.0", message = "La remise ne peut pas être négative")
        @DecimalMax(value = "100.0", message = "La remise ne peut pas dépasser 100 %")
        BigDecimal discount

) {
        public OrderLineRequest {
                if (discount == null) {
                        discount = BigDecimal.ZERO;
                }
        }
}
