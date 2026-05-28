package com.diplomacy_for_dukes.security.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class LoginDto {

    @Schema(description = "The registered username", example = "duke_of_york")
    private String username;

    @Schema(description = "The user's password", example = "passwordVerySecure1234")
    private String password;
}