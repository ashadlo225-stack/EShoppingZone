package com.eshoppingzone.coupon.repository;

import com.eshoppingzone.coupon.entity.CouponUsage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CouponUsageRepository extends JpaRepository<CouponUsage, Long> {

    long countByCouponIdAndCustomerId(Long couponId, Long customerId);

    List<CouponUsage> findByCustomerIdOrderByUsedAtDesc(Long customerId);

    List<CouponUsage> findByCouponIdOrderByUsedAtDesc(Long couponId);
}
