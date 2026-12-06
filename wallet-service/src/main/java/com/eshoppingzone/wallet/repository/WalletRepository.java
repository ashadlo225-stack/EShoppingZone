package com.eshoppingzone.wallet.repository;

import com.eshoppingzone.wallet.entity.EWallet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface WalletRepository extends JpaRepository<EWallet, Long> {
    Optional<EWallet> findByCustomerId(Long customerId);
    boolean existsByCustomerId(Long customerId);
}
