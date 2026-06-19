package com.rl.inkspace.service;

import com.rl.inkspace.dto.SignUpRequest;
import com.rl.inkspace.dto.UserResponse;
import com.rl.inkspace.entity.User;
import com.rl.inkspace.entity.VerificationToken;
import com.rl.inkspace.exception.InvalidTokenException;
import com.rl.inkspace.exception.TokenExpiredException;
import com.rl.inkspace.exception.UserAlreadyExistsException;
import com.rl.inkspace.exception.UserAlreadyVerifiedException;
import com.rl.inkspace.repository.UserRepository;
import com.rl.inkspace.repository.VerificationTokenRepository;
import com.rl.inkspace.util.TokenUtil;
import lombok.RequiredArgsConstructor;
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
        System.out.println("token " + token);
        System.out.println("hashedtoken " + hashedToken);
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
}
