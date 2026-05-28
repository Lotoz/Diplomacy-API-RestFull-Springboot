package com.diplomacy_for_dukes.dto.entetiesdto;

import com.diplomacy_for_dukes.enteties.game.enums.TypeMove;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderDto {

    @Schema(description = "Unique identifier of the order", example = "10")
    private Long id;

    @Schema(description = "Type of move ordered (e.g., MOVE, SUPPORT, CONVOY, STAY, CREATE, DELETE)", example = "MOVE")
    private TypeMove typeMove;

}