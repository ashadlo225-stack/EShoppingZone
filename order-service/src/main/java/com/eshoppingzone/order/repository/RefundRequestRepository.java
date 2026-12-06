package com.eshoppingzone.order.repository;

import com.eshoppingzone.order.entity.RefundRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RefundRequestRepository extends JpaRepository<RefundRequest, Long> {
    List<RefundRequest> findByCustomerIdOrderByRequestedAtDesc(Long customerId);
    Optional<RefundRequest> findByOrderId(Long orderId);
    List<RefundRequest> findAllByOrderByRequestedAtDesc();
    Page<RefundRequest> findAllByOrderByRequestedAtDesc(Pageable pageable);
    List<RefundRequest> findByStatusOrderByRequestedAtDesc(String status);
}
