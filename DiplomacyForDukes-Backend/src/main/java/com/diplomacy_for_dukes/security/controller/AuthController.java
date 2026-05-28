package com.diplomacy_for_dukes.security.controller;

import com.diplomacy_for_dukes.dto.entetiesdto.GameDto;
import com.diplomacy_for_dukes.dto.entetiesdto.UserDto;
import com.diplomacy_for_dukes.security.dto.JwtAuthResponseDto;
import com.diplomacy_for_dukes.security.dto.LoginDto;
import com.diplomacy_for_dukes.security.dto.RegisterDto;
import com.diplomacy_for_dukes.security.services.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/diplomacy/auth")
@Tag(
        name = "Auth Controller",
        description = "Controller for the authentication methods."
)
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @Operation(
            summary = "Login user",
            description = "Authenticates a user and returns a JWT token."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successful login - Returns JWT Token Bearer",
                    content = @Content(schema = @Schema(implementation = JwtAuthResponseDto.class))),
            @ApiResponse(responseCode = "401", description = "Unauthorized - Invalid credentials",
                    content = @Content(schema = @Schema()))
    })
    @SecurityRequirements() //Saca el candado de swagger, para que se vea que este endpoint no necesita verificacion
    @PostMapping("/login")
    public ResponseEntity<JwtAuthResponseDto> authenticateUser(@Valid @RequestBody LoginDto loginDto){
        String token = authService.generateToken(loginDto);
        return new ResponseEntity<>(new JwtAuthResponseDto(token), HttpStatus.OK);
    }

    @Operation(
            summary = "Register a new user",
            description = "Registers a new user in the system."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successful registration",
                    content = @Content(schema = @Schema(implementation = UserDto.class))),
            @ApiResponse(responseCode = "404", description = "Failed to register the user",
                    content = @Content(schema = @Schema()))
    })
    @SecurityRequirements()
    @PostMapping("/register")
    public ResponseEntity<UserDto> registerUser(@Valid @RequestBody RegisterDto registerDto){
        UserDto userDto = authService.registerUser(registerDto);
        return new ResponseEntity<>(userDto, HttpStatus.OK);
    }

}