package com.diplomacy_for_dukes.dto.requests;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MapRequestDto {

    @Schema(description = "ID of the troop to check availability for", example = "5")
    private Long troopId;
}