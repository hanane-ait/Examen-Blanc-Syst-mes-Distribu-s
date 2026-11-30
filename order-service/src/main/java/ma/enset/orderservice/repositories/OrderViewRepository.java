package ma.enset.orderservice.repositories;

import ma.enset.orderservice.entities.OrderView;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderViewRepository
        extends JpaRepository<OrderView, String> {

    List<OrderView> findByCustomerId(Long customerId);

    List<OrderView> findByStatus(String status);
}