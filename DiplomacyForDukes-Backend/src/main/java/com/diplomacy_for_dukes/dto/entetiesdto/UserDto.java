package com.diplomacy_for_dukes.dto.entetiesdto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserDto {

    @Schema(description = "Unique username of the user", example = "duke_of_york")
    private String username;

    @Schema(description = "Email address of the user", example = "duke@example.com")
    private String email;
}