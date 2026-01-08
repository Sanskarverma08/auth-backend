package com.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class OtpVerifyRequest {

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    @NotBlank(message = "OTP is required")
    @Size(min = 6, max = 6, message = "OTP must be 6 digits")
    private String otp;

    public OtpVerifyRequest() {
    }

    public OtpVerifyRequest(String email, String otp) {
        this.email = email;
        this.otp = otp;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getOtp() {
        return otp;
    }

    public void setOtp(String otp) {
        this.otp = otp;
    }

    public static OtpVerifyRequestBuilder builder() {
        return new OtpVerifyRequestBuilder();
    }

    public static class OtpVerifyRequestBuilder {
        private String email;
        private String otp;

        public OtpVerifyRequestBuilder email(String email) {
            this.email = email;
            return this;
        }

        public OtpVerifyRequestBuilder otp(String otp) {
            this.otp = otp;
            return this;
        }

        public OtpVerifyRequest build() {
            return new OtpVerifyRequest(email, otp);
        }
    }
}
