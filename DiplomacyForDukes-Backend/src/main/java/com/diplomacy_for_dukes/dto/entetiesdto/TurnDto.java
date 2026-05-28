package com.diplomacy_for_dukes.dto.entetiesdto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TurnDto {

    @Schema(description = "Unique identifier of the turn", example = "1")
    private Long id;

}