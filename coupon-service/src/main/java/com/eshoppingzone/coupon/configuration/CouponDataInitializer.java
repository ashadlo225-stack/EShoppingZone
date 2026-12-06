package com.eshoppingzone.coupon.configuration;

import com.eshoppingzone.coupon.entity.Coupon;
import com.eshoppingzone.coupon.repository.CouponRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Component
@org.springframework.boot.autoconfigure.condition.ConditionalOnProperty(name = "app.seed-demo-data", havingValue = "true", matchIfMissing = true)
@RequiredArgsConstructor
public class CouponDataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(CouponDataInitializer.class);

    private final CouponRepository couponRepository;

    @Override
    public void run(String... args) {
        if (couponRepository.count() == 0) {
            log.info("Seeding initial discount coupons into database...");

            LocalDateTime now = LocalDateTime.now();
            LocalDateTime oneYearLater = now.plusYears(1);

            List<Coupon> defaultCoupons = List.of(
                    Coupon.builder()
                            .code("WELCOME10")
                            .name("Welcome New Customer Discount")
                            .discountPercentage(new BigDecimal("10.00"))
                            .minOrderAmount(new BigDecimal("299.00"))
                            .maxDiscountAmount(new BigDecimal("150.00"))
                            .startDate(now.minusDays(1))
                            .endDate(oneYearLater)
                            .usageLimit(1000)
                            .usedCount(0)
                            .perCustomerLimit(1)
                            .active(true)
                            .build(),

                    Coupon.builder()
                            .code("MEGA20")
                            .name("Mega Savings Bonanza")
                            .discountPercentage(new BigDecimal("20.00"))
                            .minOrderAmount(new BigDecimal("999.00"))
                            .maxDiscountAmount(new BigDecimal("500.00"))
                            .startDate(now.minusDays(1))
                            .endDate(oneYearLater)
                            .usageLimit(500)
                            .usedCount(0)
                            .perCustomerLimit(2)
                            .active(true)
                            .build(),

                    Coupon.builder()
                            .code("FESTIVE25")
                            .name("Festive Celebration Offer")
                            .discountPercentage(new BigDecimal("25.00"))
                            .minOrderAmount(new BigDecimal("1499.00"))
                            .maxDiscountAmount(new BigDecimal("750.00"))
                            .startDate(now.minusDays(1))
                            .endDate(oneYearLater)
                            .usageLimit(300)
                            .usedCount(0)
                            .perCustomerLimit(1)
                            .active(true)
                            .build(),

                    Coupon.builder()
                            .code("SUPER50")
                            .name("Super Saver 50% Off")
                            .discountPercentage(new BigDecimal("50.00"))
                            .minOrderAmount(new BigDecimal("2999.00"))
                            .maxDiscountAmount(new BigDecimal("1500.00"))
                            .startDate(now.minusDays(1))
                            .endDate(oneYearLater)
                            .usageLimit(100)
                            .usedCount(0)
                            .perCustomerLimit(1)
                            .active(true)
                            .build()
            );

            couponRepository.saveAll(defaultCoupons);
            log.info("Initialized {} default coupons successfully.", defaultCoupons.size());
        }
    }
}
