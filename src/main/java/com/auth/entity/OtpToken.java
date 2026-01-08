package com.auth.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "otp_tokens")
public class OtpToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 6)
    private String otp;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private LocalDateTime expiryTime;

    @Column(nullable = false)
    private boolean used = false;

    public OtpToken() {
    }

    public OtpToken(Long id, String otp, User user, LocalDateTime expiryTime, boolean used) {
        this.id = id;
        this.otp = otp;
        this.user = user;
        this.expiryTime = expiryTime;
        this.used = used;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getOtp() {
        return otp;
    }

    public void setOtp(String otp) {
        this.otp = otp;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public LocalDateTime getExpiryTime() {
        return expiryTime;
    }

    public void setExpiryTime(LocalDateTime expiryTime) {
        this.expiryTime = expiryTime;
    }

    public boolean isUsed() {
        return used;
    }

    public void setUsed(boolean used) {
        this.used = used;
    }

    public boolean isExpired() {
        return LocalDateTime.now().isAfter(this.expiryTime);
    }

    public static OtpTokenBuilder builder() {
        return new OtpTokenBuilder();
    }

    public static class OtpTokenBuilder {
        private Long id;
        private String otp;
        private User user;
        private LocalDateTime expiryTime;
        private boolean used = false;

        public OtpTokenBuilder id(Long id) {
            this.id = id;
            return this;
        }

        public OtpTokenBuilder otp(String otp) {
            this.otp = otp;
            return this;
        }

        public OtpTokenBuilder user(User user) {
            this.user = user;
            return this;
        }

        public OtpTokenBuilder expiryTime(LocalDateTime expiryTime) {
            this.expiryTime = expiryTime;
            return this;
        }

        public OtpTokenBuilder used(boolean used) {
            this.used = used;
            return this;
        }

        public OtpToken build() {
            return new OtpToken(id, otp, user, expiryTime, used);
        }
    }
}
