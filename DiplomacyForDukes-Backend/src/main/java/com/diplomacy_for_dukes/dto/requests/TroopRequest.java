package com.diplomacy_for_dukes.dto.requests;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TroopRequest {

    @Schema(description = "The unique ID of the troop", example = "14")
    @NotBlank(message = "Troop ID cannot be empty.")
    private String troopId;

    @Schema(description = "The new aesthetic name for the troop", example = "The Iron Fleet")
    @NotBlank(message = "Troop name cannot be empty.")
    private String troopName;
}