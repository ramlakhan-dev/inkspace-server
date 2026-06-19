package com.rl.inkspace.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserResponse {

    private String id;
    private String name;
    private String email;
    private boolean verified;
    private String avatar;
    private String bio;
}
