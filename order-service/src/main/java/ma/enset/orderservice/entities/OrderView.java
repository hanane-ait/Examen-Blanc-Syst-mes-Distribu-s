
package ma.enset.orderservice.entities;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "order_views")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderView {

    @Id
    private String id;

    @Column(nullable = false)
    private Long customerId;

    @Column(nullable = false)
    private String status;

    @Column(nullable = false)
    private BigDecimal totalAmount;

    private LocalDateTime createdAt;

    // Informations de livraison
    private LocalDateTime deliveryDate;

    @Column(length = 500)
    private String deliveryAddress;

    // Lignes de commande
    @ElementCollection
    @CollectionTable(
            name = "order_lines",
            joinColumns = @JoinColumn(name = "order_id")
    )
    @Builder.Default
    private List<OrderLineView> items = new ArrayList<>();
}
