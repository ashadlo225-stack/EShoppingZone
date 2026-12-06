package com.eshoppingzone.review.repository;

import com.eshoppingzone.review.entity.ProductReport;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductReportRepository extends JpaRepository<ProductReport, Long> {
    List<ProductReport> findAllByOrderByCreatedAtDesc();
    Page<ProductReport> findAllByOrderByCreatedAtDesc(Pageable pageable);
    List<ProductReport> findByStatusOrderByCreatedAtDesc(String status);
    List<ProductReport> findByTargetIdAndReportType(Long targetId, String reportType);
}
