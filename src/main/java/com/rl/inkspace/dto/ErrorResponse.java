package com.rl.inkspace.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@Builder
public class ErrorResponse {

    private LocalDateTime timestamp;
    private int status;
    private String error;
    private boolean success;
    private String message;
    private Map<String, String> errors;
    private String path;
}
