package com.diplomacy_for_dukes.dto.entetiesdto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EmpireDto {

    @Schema(description = "Unique identifier of the empire", example = "1")
    private Long id;

    @Schema(description = "Name of the empire (e.g., England, France, Russia)", example = "England")
    private String name;
}