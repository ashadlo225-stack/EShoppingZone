package com.eshoppingzone.order.repository;

import com.eshoppingzone.order.entity.Order;
import com.eshoppingzone.order.entity.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByCustomerIdOrderByOrderDateDesc(Long customerId);
    List<Order> findByCustomerId(Long customerId);
    List<Order> findByOrderStatusOrderByOrderDateDesc(OrderStatus orderStatus);

    List<Order> findByDeliveryAgentIdOrderByOrderDateDesc(Long deliveryAgentId);
    List<Order> findByDeliveryAgentIdAndOrderStatusOrderByOrderDateDesc(Long deliveryAgentId, OrderStatus orderStatus);

    @Query("SELECT o FROM Order o JOIN o.orderItems item WHERE item.productId = :productId ORDER BY o.orderDate DESC")
    List<Order> findOrdersByProductId(@Param("productId") Long productId);
}
