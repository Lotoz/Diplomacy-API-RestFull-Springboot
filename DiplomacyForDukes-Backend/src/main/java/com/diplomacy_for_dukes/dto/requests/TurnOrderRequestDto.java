package com.diplomacy_for_dukes.dto.requests;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TurnOrderRequestDto {

    @Schema(description = "ID of the troop executing the order", example = "1")
    private Long troopId;

    @Schema(description = "Name of the target zone", example = "London")
    private String zoneName;

    @Schema(description = "ID of the target troop (used for Support or Convoy orders)", example = "2", nullable = true)
    private Long targetTroopId;

    @Schema(description = "Type of troop to build (1 = Ship, 2 = Soldier)", example = "2", nullable = true)
    private Integer troopType;
}