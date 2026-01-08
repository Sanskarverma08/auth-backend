package com.auth.dto;

public class UpdateProfileRequest {

    private String firstName;
    private String lastName;
    private Boolean enableTwoFactor;

    public UpdateProfileRequest() {
    }

    public UpdateProfileRequest(String firstName, String lastName, Boolean enableTwoFactor) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.enableTwoFactor = enableTwoFactor;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public Boolean getEnableTwoFactor() {
        return enableTwoFactor;
    }

    public void setEnableTwoFactor(Boolean enableTwoFactor) {
        this.enableTwoFactor = enableTwoFactor;
    }

    public static UpdateProfileRequestBuilder builder() {
        return new UpdateProfileRequestBuilder();
    }

    public static class UpdateProfileRequestBuilder {
        private String firstName;
        private String lastName;
        private Boolean enableTwoFactor;

        public UpdateProfileRequestBuilder firstName(String firstName) {
            this.firstName = firstName;
            return this;
        }

        public UpdateProfileRequestBuilder lastName(String lastName) {
            this.lastName = lastName;
            return this;
        }

        public UpdateProfileRequestBuilder enableTwoFactor(Boolean enableTwoFactor) {
            this.enableTwoFactor = enableTwoFactor;
            return this;
        }

        public UpdateProfileRequest build() {
            return new UpdateProfileRequest(firstName, lastName, enableTwoFactor);
        }
    }
}
