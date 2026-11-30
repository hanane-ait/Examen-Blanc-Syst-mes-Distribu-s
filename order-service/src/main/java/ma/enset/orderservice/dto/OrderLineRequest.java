package ma.enset.orderservice.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record OrderLineRequest(

        @NotBlank(message = "Le SKU est obligatoire")
        String sku,

        @NotNull(message = "La quantité est obligatoire")
        @Positive(message = "La quantité doit être supérieure à zéro")
        Integer quantity,

        @DecimalMin(
                value = "0.0",
                message = "La remise ne peut pas être négative"
        )
        @DecimalMax(
                value = "100.0",
                message = "La remise ne peut pas dépasser 100 %"
        )
        BigDecimal discount

) {
        public OrderLineRequest {
                if (discount == null) {
                        discount = BigDecimal.ZERO;
                }
        }
}