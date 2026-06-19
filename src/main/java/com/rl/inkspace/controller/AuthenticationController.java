package com.rl.inkspace.controller;

import com.rl.inkspace.dto.ApiResponse;
import com.rl.inkspace.dto.SignUpRequest;
import com.rl.inkspace.dto.UserResponse;
import com.rl.inkspace.service.AuthenticationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthenticationController {

    private final AuthenticationService authenticationService;

    @PostMapping("/signup")
    public ResponseEntity<ApiResponse<UserResponse>> signUp(
            @Valid @RequestBody SignUpRequest signUpRequest
    ) {
        UserResponse userResponse = authenticationService.signUp(signUpRequest);

        return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.<UserResponse>builder()
                        .success(true)
                        .message("Registration successful. Please verify your email.")
                        .data(userResponse)
                        .build()
        );
    }

    @GetMapping("/verify-email")
    public ResponseEntity<ApiResponse<Void>> verifyEmail(
            @RequestParam String token
    ) {
        authenticationService.verifyEmail(token);

        return ResponseEntity.status(HttpStatus.OK).body(
                ApiResponse.<Void>builder()
                        .success(true)
                        .message("Email verified successfully")
                        .build()
        );
    }
}
