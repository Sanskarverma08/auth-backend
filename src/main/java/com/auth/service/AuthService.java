package com.auth.service;

import com.auth.dto.*;
import com.auth.entity.RefreshToken;
import com.auth.entity.Role;
import com.auth.entity.User;
import com.auth.exception.AccountLockedException;
import com.auth.exception.AuthException;
import com.auth.repository.RoleRepository;
import com.auth.repository.UserRepository;
import com.auth.security.JwtTokenProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final RefreshTokenService refreshTokenService;
    private final OtpService otpService;
    private final PasswordValidatorService passwordValidatorService;

    @Value("${security.max-failed-attempts:5}")
    private int maxFailedAttempts;

    @Value("${security.lock-duration-minutes:30}")
    private int lockDurationMinutes;

    public AuthService(UserRepository userRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtTokenProvider jwtTokenProvider,
            RefreshTokenService refreshTokenService,
            OtpService otpService,
            PasswordValidatorService passwordValidatorService) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtTokenProvider = jwtTokenProvider;
        this.refreshTokenService = refreshTokenService;
        this.otpService = otpService;
        this.passwordValidatorService = passwordValidatorService;
    }

    @Transactional
    public MessageResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new AuthException("Email is already registered");
        }

        List<String> passwordErrors = passwordValidatorService.validate(request.getPassword());
        if (!passwordErrors.isEmpty()) {
            throw new AuthException("Password does not meet requirements: " + String.join(", ", passwordErrors));
        }

        Role userRole = roleRepository.findByName(Role.RoleName.ROLE_USER)
                .orElseThrow(() -> new AuthException("Default role not found"));

        User user = User.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .twoFactorEnabled(request.isEnableTwoFactor())
                .enabled(true)
                .accountNonLocked(true)
                .build();

        user.addRole(userRole);
        userRepository.save(user);

        return MessageResponse.of("User registered successfully");
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));

        // Check if account is locked
        if (!user.isAccountNonLocked()) {
            if (isLockTimeExpired(user)) {
                unlockAccount(user);
            } else {
                throw new AccountLockedException("Account is locked due to too many failed attempts. Try again later.");
            }
        }

        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));

            // Reset failed attempts on successful login
            if (user.getFailedAttempt() > 0) {
                resetFailedAttempts(user.getEmail());
            }

            // Check if 2FA is enabled
            if (user.isTwoFactorEnabled()) {
                otpService.generateAndSendOtp(user);
                return AuthResponse.requiresOtp();
            }

            return generateAuthResponse(user, authentication);

        } catch (BadCredentialsException e) {
            handleFailedLogin(user);
            throw e;
        }
    }

    @Transactional
    public AuthResponse verifyOtp(OtpVerifyRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new AuthException("User not found"));

        if (!otpService.verifyOtp(user, request.getOtp())) {
            throw new AuthException("Invalid or expired OTP");
        }

        // Create authentication manually since password was already verified
        Authentication authentication = new UsernamePasswordAuthenticationToken(
                user.getEmail(), null, List.of());

        return generateAuthResponse(user, authentication);
    }

    @Transactional
    public AuthResponse refreshToken(TokenRefreshRequest request) {
        RefreshToken refreshToken = refreshTokenService.verifyRefreshToken(request.getRefreshToken());
        User user = refreshToken.getUser();

        String accessToken = jwtTokenProvider.generateAccessToken(user.getEmail());

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken.getToken())
                .tokenType("Bearer")
                .expiresIn(jwtTokenProvider.getAccessTokenExpirationMs() / 1000)
                .user(UserResponse.fromUser(user))
                .build();
    }

    @Transactional
    public void logout(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new AuthException("User not found"));
        refreshTokenService.deleteByUser(user);
    }

    private AuthResponse generateAuthResponse(User user, Authentication authentication) {
        String accessToken = jwtTokenProvider.generateAccessToken(authentication);
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(user);

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken.getToken())
                .tokenType("Bearer")
                .expiresIn(jwtTokenProvider.getAccessTokenExpirationMs() / 1000)
                .user(UserResponse.fromUser(user))
                .build();
    }

    @Transactional
    private void handleFailedLogin(User user) {
        int newFailedAttempts = user.getFailedAttempt() + 1;
        userRepository.updateFailedAttempts(newFailedAttempts, user.getEmail());

        if (newFailedAttempts >= maxFailedAttempts) {
            lockAccount(user);
        }
    }

    @Transactional
    private void lockAccount(User user) {
        user.setAccountNonLocked(false);
        user.setLockTime(LocalDateTime.now());
        userRepository.save(user);
    }

    @Transactional
    public void unlockAccount(User user) {
        user.setAccountNonLocked(true);
        user.setLockTime(null);
        user.setFailedAttempt(0);
        userRepository.save(user);
    }

    private boolean isLockTimeExpired(User user) {
        if (user.getLockTime() == null) {
            return true;
        }
        return user.getLockTime().plusMinutes(lockDurationMinutes).isBefore(LocalDateTime.now());
    }

    @Transactional
    private void resetFailedAttempts(String email) {
        userRepository.updateFailedAttempts(0, email);
    }
}
