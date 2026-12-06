package com.eshoppingzone.profile.repository;

import com.eshoppingzone.profile.entity.PasswordResetToken;
import com.eshoppingzone.profile.entity.UserProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {
    Optional<PasswordResetToken> findByToken(String token);
    
    @Modifying
    void deleteByUserProfile(UserProfile userProfile);
}
