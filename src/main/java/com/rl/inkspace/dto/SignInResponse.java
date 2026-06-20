package com.rl.inkspace.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SignInResponse {

    private String accessToken;
    private String refreshToken;
    private UserResponse userResponse;
}
