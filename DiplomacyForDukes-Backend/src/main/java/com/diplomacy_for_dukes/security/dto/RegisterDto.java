package com.diplomacy_for_dukes.security.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Register model", name = "RegisterDto")
public class RegisterDto {

    @NotBlank(message = "The username can't be empty.")
    @Size(min = 4, max = 20, message = "The username must have 4 - 20 characters.")
    @Schema(description = "Username of the new user", example = "duke_of_york", required = true)
    private String username;

    @NotBlank(message = "The password can't be empty.")
    @Size(min = 6, message = "The password must be minimum 6 characters long.")
    @Schema(description = "Password of the new user", example = "passwordVerySecure1234", required = true)
    private String password;

    @NotBlank(message = "The email can't be empty.")
    @Email(message = "The email is invalid.")
    @Schema(description = "Email of the new user", example = "duke@hello.com", required = true)
    private String email;

}