
package ma.enset.orderservice.entities;

import jakarta.persistence.Embeddable;
import lombok.*;

import java.math.BigDecimal;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderLineView {

    private String sku;

    private String productName;

    private Integer quantity;

    private BigDecimal unitPrice;

    private BigDecimal discount;
}
