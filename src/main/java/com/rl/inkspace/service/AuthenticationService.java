package com.rl.inkspace.service;

import com.rl.inkspace.dto.*;
import com.rl.inkspace.entity.RefreshToken;
import com.rl.inkspace.entity.User;
import com.rl.inkspace.entity.VerificationToken;
import com.rl.inkspace.exception.*;
import com.rl.inkspace.repository.RefreshTokenRepository;
import com.rl.inkspace.repository.UserRepository;
import com.rl.inkspace.repository.VerificationTokenRepository;
import com.rl.inkspace.util.TokenUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthenticationService {

    private final UserRepository userRepository;
    private final VerificationTokenRepository verificationTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final AuthenticationManager authenticationManager;
    private final TokenService tokenService;
    private final RefreshTokenRepository refreshTokenRepository;

    @Transactional
    public UserResponse signUp(SignUpRequest signUpRequest) {

        if (userRepository.findByEmail(signUpRequest.getEmail()).isPresent()) {
            throw new UserAlreadyExistsException("User already exists");
        }

        User user = User.builder()
                .name(signUpRequest.getName())
                .email(signUpRequest.getEmail())
                .password(passwordEncoder.encode(signUpRequest.getPassword()))
                .build();

        User savedUser = userRepository.save(user);

        String token = UUID.randomUUID().toString();
        String hashedToken = TokenUtil.hashToken(token);
        VerificationToken verificationToken = VerificationToken.builder()
                .token(hashedToken)
                .expiresAt(LocalDateTime.now().plusHours(24))
                .user(savedUser)
                .build();

        verificationTokenRepository.save(verificationToken);

        String verificationLink = "http://localhost:4200/verify-email?token=" + token;

        emailService.sendVerificationEmail(savedUser.getEmail(), verificationLink);

        return UserResponse.builder()
                .id(savedUser.getId())
                .name(savedUser.getName())
                .email(savedUser.getEmail())
                .verified(savedUser.isVerified())
                .avatar(savedUser.getAvatar())
                .bio(savedUser.getBio())
                .build();
    }

    @Transactional
    public void verifyEmail(String token) {

        String hashedToken = TokenUtil.hashToken(token);
        System.out.println(token);
        System.out.println(hashedToken);

        VerificationToken verificationToken = verificationTokenRepository.findByToken(hashedToken)
                .orElseThrow(() ->
                        new InvalidTokenException("Invalid verification token"));

        if (verificationToken.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new TokenExpiredException("Verification token has expired");
        }

        User user = verificationToken.getUser();

        if (user.isVerified()) {
            throw new UserAlreadyVerifiedException("Email already verified");
        }
        user.setVerified(true);
        userRepository.save(user);
        verificationTokenRepository.delete(verificationToken);

    }

    public SignInResponse signIn(SignInRequest signInRequest) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(signInRequest.getEmail(), signInRequest.getPassword())
            );
        } catch (BadCredentialsException exception) {
            throw new InvalidCredentialsException("Invalid credentials");
        }

        User user = userRepository.findByEmail(signInRequest.getEmail())
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        if (!user.isVerified()) {
            throw new EmailNotVerifiedException("Verify your email first");
        }

        String accessToken = tokenService.generateAccessToken(user);
        String refreshToken = tokenService.generateRefreshToken(user);

        RefreshToken refreshTokenEntity = RefreshToken.builder()
                .token(TokenUtil.hashToken(refreshToken))
                .expiresAt(LocalDateTime.now().plusDays(7))
                .user(user)
                .build();

        refreshTokenRepository.save(refreshTokenEntity);

        UserResponse userResponse = UserResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .verified(user.isVerified())
                .avatar(user.getAvatar())
                .bio(user.getBio())
                .build();

        return SignInResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .userResponse(userResponse)
                .build();
    }

    public UserResponse me(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        return UserResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .verified(user.isVerified())
                .avatar(user.getAvatar())
                .bio(user.getBio())
                .build();
    }

    @Transactional
    public String refreshAccessToken(String refreshToken) {

        String hashedRefreshToken = TokenUtil.hashToken(refreshToken);

        RefreshToken refreshTokenRes = refreshTokenRepository.findByToken(hashedRefreshToken)
                .orElseThrow(() -> new InvalidTokenException("Invalid refresh token"));

        if (refreshTokenRes.getExpiresAt().isBefore(LocalDateTime.now())) {
            refreshTokenRepository.delete(refreshTokenRes);
            throw new TokenExpiredException("Refresh token expired");
        }

        User user = refreshTokenRes.getUser();

        String newAccessToken = tokenService.generateAccessToken(user);

        return newAccessToken;
    }
}
