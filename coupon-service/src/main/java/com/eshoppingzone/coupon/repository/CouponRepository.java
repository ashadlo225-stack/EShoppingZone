package com.eshoppingzone.coupon.repository;

import com.eshoppingzone.coupon.entity.Coupon;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface CouponRepository extends JpaRepository<Coupon, Long> {

    Optional<Coupon> findByCodeIgnoreCase(String code);

    boolean existsByCodeIgnoreCase(String code);

    boolean existsByCodeIgnoreCaseAndCouponIdNot(String code, Long couponId);

    @Query("SELECT c FROM Coupon c WHERE c.active = true AND (c.startDate IS NULL OR :now >= c.startDate) AND (c.endDate IS NULL OR :now <= c.endDate) AND (c.usageLimit IS NULL OR c.usedCount < c.usageLimit) ORDER BY c.discountPercentage DESC")
    List<Coupon> findActiveAndValidCoupons(@Param("now") LocalDateTime now);

    List<Coupon> findAllByOrderByCreatedAtDesc();
}
