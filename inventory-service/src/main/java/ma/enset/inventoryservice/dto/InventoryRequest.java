package ma.enset.inventoryservice.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record InventoryRequest(

        @NotBlank(message = "Le SKU est obligatoire")
        String sku,

        @NotBlank(message = "Le nom du produit est obligatoire")
        String productName,

        String description,

        @NotNull(message = "La quantité est obligatoire")
        @PositiveOrZero(message = "La quantité doit être positive ou nulle")
        Integer quantity,

        @NotNull(message = "Le prix est obligatoire")
        @DecimalMin(value = "0.0", inclusive = false,
                message = "Le prix doit être supérieur à zéro")
        BigDecimal price

) {}