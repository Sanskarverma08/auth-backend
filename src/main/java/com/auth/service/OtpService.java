package com.auth.service;

import com.auth.entity.OtpToken;
import com.auth.entity.User;
import com.auth.repository.OtpTokenRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class OtpService {

    private final OtpTokenRepository otpTokenRepository;
    private final EmailService emailService;
    private final SecureRandom secureRandom = new SecureRandom();

    @Value("${security.otp-expiration-minutes:10}")
    private int otpExpirationMinutes;

    public OtpService(OtpTokenRepository otpTokenRepository, EmailService emailService) {
        this.otpTokenRepository = otpTokenRepository;
        this.emailService = emailService;
    }

    @Transactional
    public void generateAndSendOtp(User user) {
        // Invalidate any existing OTPs for this user
        otpTokenRepository.deleteByUser(user);

        // Generate a 6-digit OTP
        String otp = String.format("%06d", secureRandom.nextInt(1000000));

        OtpToken otpToken = OtpToken.builder()
                .otp(otp)
                .user(user)
                .expiryTime(LocalDateTime.now().plusMinutes(otpExpirationMinutes))
                .used(false)
                .build();

        otpTokenRepository.save(otpToken);

        // Send OTP via email
        emailService.sendOtpEmail(user.getEmail(), otp);
    }

    @Transactional
    public boolean verifyOtp(User user, String otp) {
        Optional<OtpToken> otpTokenOpt = otpTokenRepository
                .findByUserAndUsedFalseAndExpiryTimeAfter(user, LocalDateTime.now());

        if (otpTokenOpt.isEmpty()) {
            return false;
        }

        OtpToken otpToken = otpTokenOpt.get();

        if (!otpToken.getOtp().equals(otp)) {
            return false;
        }

        // Mark OTP as used
        otpToken.setUsed(true);
        otpTokenRepository.save(otpToken);

        return true;
    }

    @Transactional
    public void cleanupExpiredTokens() {
        otpTokenRepository.deleteExpiredTokens(LocalDateTime.now());
    }
}
