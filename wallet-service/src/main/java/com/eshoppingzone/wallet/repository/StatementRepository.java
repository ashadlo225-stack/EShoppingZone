package com.eshoppingzone.wallet.repository;

import com.eshoppingzone.wallet.entity.Statement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StatementRepository extends JpaRepository<Statement, Long> {
    List<Statement> findByWalletWalletIdOrderByDateTimeDesc(Long walletId);
    List<Statement> findByOrderId(Long orderId);
}
