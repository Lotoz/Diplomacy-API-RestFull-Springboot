package com.diplomacy_for_dukes.security.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class JwtAuthResponseDto {

    @Schema(description = "JWT Access Token for authenticating subsequent requests", example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
    private String accessToken;

    @Schema(description = "Type of token provided", example = "Bearer ")
    private String tokenType = "Bearer ";

    public JwtAuthResponseDto(String accessToken) {
        this.accessToken = accessToken;
    }
}