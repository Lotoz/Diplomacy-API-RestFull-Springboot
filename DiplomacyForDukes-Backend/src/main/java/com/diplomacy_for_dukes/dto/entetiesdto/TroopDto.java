package com.diplomacy_for_dukes.dto.entetiesdto;

import com.diplomacy_for_dukes.enteties.game.Zone;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TroopDto {

    @Schema(description = "Unique identifier of the troop", example = "15")
    private Long id;

    @Schema(description = "Custom or default name of the troop", example = "Army of London")
    private String name;

    @Schema(description = "Indicates if the troop is being supported by another troop this turn", example = "false")
    protected boolean supported;

    @Schema(description = "Base protection/defense level of the troop", example = "1")
    protected int protect;

    @Schema(description = "The zone where the troop is currently located")
    private Zone zone;
}