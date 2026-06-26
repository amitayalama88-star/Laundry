package com.laundro.orders.repository;

import com.laundro.common.model.LifecycleStatus;
import com.laundro.orders.domain.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface OrderRepository extends JpaRepository<Order, UUID> {
    @Query("""
            select o
            from LaundryOrder o
            where o.status = :status
              and o.serviceRegion = :region
            order by o.createdAt asc
            """)
    List<Order> findRegionalDispatchPool(String region, LifecycleStatus status);

    List<Order> findByCustomerIdOrderByCreatedAtDesc(UUID customerId);

    List<Order> findByDriverIdOrderByUpdatedAtDesc(UUID driverId);

    List<Order> findByServicerIdAndStatusOrderByUpdatedAtAsc(UUID servicerId, LifecycleStatus status);
}
