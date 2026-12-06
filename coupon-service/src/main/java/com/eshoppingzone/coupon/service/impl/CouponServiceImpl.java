package com.eshoppingzone.coupon.service.impl;

import com.eshoppingzone.coupon.dto.CouponRequest;
import com.eshoppingzone.coupon.dto.CouponResponse;
import com.eshoppingzone.coupon.dto.CouponValidationRequest;
import com.eshoppingzone.coupon.dto.CouponValidationResponse;
import com.eshoppingzone.coupon.entity.Coupon;
import com.eshoppingzone.coupon.entity.CouponUsage;
import com.eshoppingzone.coupon.exception.InvalidRequestException;
import com.eshoppingzone.coupon.exception.ResourceNotFoundException;
import com.eshoppingzone.coupon.repository.CouponRepository;
import com.eshoppingzone.coupon.repository.CouponUsageRepository;
import com.eshoppingzone.coupon.service.CouponService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CouponServiceImpl implements CouponService {

    private static final Logger log = LoggerFactory.getLogger(CouponServiceImpl.class);

    private final CouponRepository couponRepository;
    private final CouponUsageRepository couponUsageRepository;

    private String normalizeCode(String code) {
        if (code == null) return null;
        return code.trim().toUpperCase();
    }

    private void validateDates(LocalDateTime start, LocalDateTime end) {
        if (start != null && end != null && end.isBefore(start)) {
            throw new InvalidRequestException("End date cannot be earlier than start date");
        }
    }

    private CouponResponse mapToResponse(Coupon coupon) {
        if (coupon == null) return null;
        LocalDateTime now = LocalDateTime.now();
        boolean isExpired = (coupon.getEndDate() != null && now.isAfter(coupon.getEndDate()));
        boolean isValidNow = coupon.isCurrentlyValid();

        return CouponResponse.builder()
                .couponId(coupon.getCouponId())
                .code(coupon.getCode())
                .name(coupon.getName())
                .discountPercentage(coupon.getDiscountPercentage())
                .minOrderAmount(coupon.getMinOrderAmount())
                .maxDiscountAmount(coupon.getMaxDiscountAmount())
                .startDate(coupon.getStartDate())
                .endDate(coupon.getEndDate())
                .usageLimit(coupon.getUsageLimit())
                .usedCount(coupon.getUsedCount())
                .perCustomerLimit(coupon.getPerCustomerLimit())
                .active(coupon.getActive())
                .isExpired(isExpired)
                .isValidNow(isValidNow)
                .createdAt(coupon.getCreatedAt())
                .updatedAt(coupon.getUpdatedAt())
                .build();
    }

    @Override
    @Transactional
    public CouponResponse createCoupon(CouponRequest request) {
        String cleanCode = normalizeCode(request.getCode());
        log.info("Creating new coupon with code: {}", cleanCode);

        if (couponRepository.existsByCodeIgnoreCase(cleanCode)) {
            throw new InvalidRequestException("Coupon code '" + cleanCode + "' already exists. Please choose a unique code.");
        }
        validateDates(request.getStartDate(), request.getEndDate());

        Coupon coupon = Coupon.builder()
                .code(cleanCode)
                .name(request.getName().trim())
                .discountPercentage(request.getDiscountPercentage())
                .minOrderAmount(request.getMinOrderAmount() != null ? request.getMinOrderAmount() : BigDecimal.ZERO)
                .maxDiscountAmount(request.getMaxDiscountAmount())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .usageLimit(request.getUsageLimit() != null ? request.getUsageLimit() : 100)
                .usedCount(0)
                .perCustomerLimit(request.getPerCustomerLimit() != null ? request.getPerCustomerLimit() : 1)
                .active(request.getActive() != null ? request.getActive() : true)
                .build();

        Coupon saved = couponRepository.save(coupon);
        log.info("Coupon created successfully with ID: {}", saved.getCouponId());
        return mapToResponse(saved);
    }

    @Override
    @Transactional
    public CouponResponse updateCoupon(Long id, CouponRequest request) {
        Coupon coupon = couponRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Coupon not found with ID: " + id));

        String cleanCode = normalizeCode(request.getCode());
        if (couponRepository.existsByCodeIgnoreCaseAndCouponIdNot(cleanCode, id)) {
            throw new InvalidRequestException("Another coupon already uses code '" + cleanCode + "'.");
        }
        validateDates(request.getStartDate(), request.getEndDate());

        coupon.setCode(cleanCode);
        coupon.setName(request.getName().trim());
        coupon.setDiscountPercentage(request.getDiscountPercentage());
        coupon.setMinOrderAmount(request.getMinOrderAmount() != null ? request.getMinOrderAmount() : BigDecimal.ZERO);
        coupon.setMaxDiscountAmount(request.getMaxDiscountAmount());
        coupon.setStartDate(request.getStartDate());
        coupon.setEndDate(request.getEndDate());
        coupon.setUsageLimit(request.getUsageLimit());
        coupon.setPerCustomerLimit(request.getPerCustomerLimit());
        if (request.getActive() != null) {
            coupon.setActive(request.getActive());
        }

        Coupon updated = couponRepository.save(coupon);
        log.info("Updated coupon ID: {}", id);
        return mapToResponse(updated);
    }

    @Override
    @Transactional(readOnly = true)
    public CouponResponse getCouponById(Long id) {
        return couponRepository.findById(id)
                .map(this::mapToResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Coupon not found with ID: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public CouponResponse getCouponByCode(String code) {
        return couponRepository.findByCodeIgnoreCase(normalizeCode(code))
                .map(this::mapToResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Coupon not found with code: " + code));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CouponResponse> getAllCoupons() {
        return couponRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<CouponResponse> getAvailableCoupons() {
        return couponRepository.findActiveAndValidCoupons(LocalDateTime.now())
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public CouponResponse toggleCouponStatus(Long id) {
        Coupon coupon = couponRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Coupon not found with ID: " + id));

        coupon.setActive(!Boolean.TRUE.equals(coupon.getActive()));
        Coupon saved = couponRepository.save(coupon);
        log.info("Toggled coupon ID {} status to active={}", id, saved.getActive());
        return mapToResponse(saved);
    }

    @Override
    @Transactional
    public void deleteCoupon(Long id) {
        if (!couponRepository.existsById(id)) {
            throw new ResourceNotFoundException("Coupon not found with ID: " + id);
        }
        couponRepository.deleteById(id);
        log.info("Deleted coupon with ID: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public CouponValidationResponse validateCoupon(CouponValidationRequest request) {
        String cleanCode = normalizeCode(request.getCouponCode());
        BigDecimal subtotal = request.getSubtotal();
        Long customerId = request.getCustomerId();

        if (cleanCode == null || cleanCode.isBlank()) {
            return CouponValidationResponse.builder()
                    .valid(false)
                    .message("Please provide a valid coupon code.")
                    .discountAmount(BigDecimal.ZERO)
                    .newTotal(subtotal != null ? subtotal : BigDecimal.ZERO)
                    .build();
        }

        if (subtotal == null || subtotal.compareTo(BigDecimal.ZERO) <= 0) {
            return CouponValidationResponse.builder()
                    .valid(false)
                    .message("Subtotal amount is invalid.")
                    .discountAmount(BigDecimal.ZERO)
                    .newTotal(BigDecimal.ZERO)
                    .build();
        }

        Coupon coupon = couponRepository.findByCodeIgnoreCase(cleanCode).orElse(null);
        if (coupon == null) {
            return CouponValidationResponse.builder()
                    .valid(false)
                    .message("Coupon code '" + cleanCode + "' does not exist.")
                    .discountAmount(BigDecimal.ZERO)
                    .newTotal(subtotal)
                    .build();
        }

        if (Boolean.FALSE.equals(coupon.getActive())) {
            return CouponValidationResponse.builder()
                    .valid(false)
                    .message("Coupon '" + cleanCode + "' is currently inactive.")
                    .discountAmount(BigDecimal.ZERO)
                    .newTotal(subtotal)
                    .build();
        }

        LocalDateTime now = LocalDateTime.now();
        if (coupon.getStartDate() != null && now.isBefore(coupon.getStartDate())) {
            return CouponValidationResponse.builder()
                    .valid(false)
                    .message("Coupon '" + cleanCode + "' has not started yet. Valid from " + coupon.getStartDate().toLocalDate())
                    .discountAmount(BigDecimal.ZERO)
                    .newTotal(subtotal)
                    .build();
        }

        if (coupon.getEndDate() != null && now.isAfter(coupon.getEndDate())) {
            return CouponValidationResponse.builder()
                    .valid(false)
                    .message("Coupon '" + cleanCode + "' has expired on " + coupon.getEndDate().toLocalDate())
                    .discountAmount(BigDecimal.ZERO)
                    .newTotal(subtotal)
                    .build();
        }

        if (coupon.getUsageLimit() != null && coupon.getUsedCount() >= coupon.getUsageLimit()) {
            return CouponValidationResponse.builder()
                    .valid(false)
                    .message("Coupon '" + cleanCode + "' total usage limit has been reached.")
                    .discountAmount(BigDecimal.ZERO)
                    .newTotal(subtotal)
                    .build();
        }

        if (customerId != null && coupon.getPerCustomerLimit() != null) {
            long usedByCustomer = couponUsageRepository.countByCouponIdAndCustomerId(coupon.getCouponId(), customerId);
            if (usedByCustomer >= coupon.getPerCustomerLimit()) {
                return CouponValidationResponse.builder()
                        .valid(false)
                        .message("You have reached the maximum usage limit (" + coupon.getPerCustomerLimit() + " time/s) for coupon '" + cleanCode + "'.")
                        .discountAmount(BigDecimal.ZERO)
                        .newTotal(subtotal)
                        .build();
            }
        }

        if (coupon.getMinOrderAmount() != null && subtotal.compareTo(coupon.getMinOrderAmount()) < 0) {
            return CouponValidationResponse.builder()
                    .valid(false)
                    .message("Coupon '" + cleanCode + "' requires a minimum order amount of ₹" + coupon.getMinOrderAmount() + ". Add ₹" + coupon.getMinOrderAmount().subtract(subtotal) + " more to qualify.")
                    .discountAmount(BigDecimal.ZERO)
                    .newTotal(subtotal)
                    .build();
        }

        // Calculate discount: min(subtotal * (discountPct / 100), maxDiscountAmount)
        BigDecimal pctFactor = coupon.getDiscountPercentage().divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP);
        BigDecimal calculatedDiscount = subtotal.multiply(pctFactor).setScale(2, RoundingMode.HALF_UP);

        if (coupon.getMaxDiscountAmount() != null && calculatedDiscount.compareTo(coupon.getMaxDiscountAmount()) > 0) {
            calculatedDiscount = coupon.getMaxDiscountAmount();
        }

        BigDecimal newTotal = subtotal.subtract(calculatedDiscount).max(BigDecimal.ZERO);

        return CouponValidationResponse.builder()
                .valid(true)
                .couponId(coupon.getCouponId())
                .code(coupon.getCode())
                .name(coupon.getName())
                .discountPercentage(coupon.getDiscountPercentage())
                .discountAmount(calculatedDiscount)
                .newTotal(newTotal)
                .message("Coupon '" + coupon.getCode() + "' applied! You saved ₹" + calculatedDiscount + " (" + coupon.getDiscountPercentage() + "% OFF).")
                .build();
    }

    @Override
    @Transactional
    public CouponUsage recordCouponUsage(Long couponId, Long customerId, Long orderId, BigDecimal discountApplied) {
        Coupon coupon = couponRepository.findById(couponId)
                .orElseThrow(() -> new ResourceNotFoundException("Coupon not found with ID: " + couponId));

        coupon.setUsedCount(coupon.getUsedCount() + 1);
        couponRepository.save(coupon);

        CouponUsage usage = CouponUsage.builder()
                .couponId(couponId)
                .customerId(customerId)
                .orderId(orderId)
                .discountApplied(discountApplied)
                .build();

        return couponUsageRepository.save(usage);
    }
}
