package com.diplomacy_for_dukes.dto.entetiesdto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SupplyDto {

    @Schema(description = "Unique identifier of the supply center", example = "1")
    private Long id;

    @Schema(description = "The zone where this supply center is located")
    private ZoneDto zone;
}