package com.diplomacy_for_dukes.dto.entetiesdto;

import com.diplomacy_for_dukes.enteties.game.Supply;
import com.diplomacy_for_dukes.enteties.game.troops.Troop;
import com.diplomacy_for_dukes.enteties.game.enums.TypeZone;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ZoneDto {

    @Schema(description = "Unique identifier of the zone", example = "12")
    private Long id;

    @Schema(description = "Name of the zone/territory", example = "London")
    private String name;

    @Schema(description = "Geographical type of the zone (e.g., LAND, SEA, COAST)", example = "COAST")
    private TypeZone type;

    @Schema(description = "Comma-separated list of adjacent zone names", example = "Wales, Yorkshire, English Channel")
    private String zonesAdjacent;

    @Schema(description = "The home empire this zone originally belongs to (if any)")
    private EmpireDto empire;

}