package com.auth.repository;

import com.auth.entity.OtpToken;
import com.auth.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface OtpTokenRepository extends JpaRepository<OtpToken, Long> {

    Optional<OtpToken> findByUserAndUsedFalseAndExpiryTimeAfter(User user, LocalDateTime now);

    @Modifying
    @Query("DELETE FROM OtpToken o WHERE o.expiryTime < :now")
    void deleteExpiredTokens(LocalDateTime now);

    @Modifying
    void deleteByUser(User user);
}
