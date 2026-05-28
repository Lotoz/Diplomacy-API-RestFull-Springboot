package com.diplomacy_for_dukes.dto.entetiesdto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PlayerDto {

    @Schema(description = "Unique identifier of the player in the game", example = "5")
    private Long id;

    @Schema(description = "Username of the player", example = "duke_of_york")
    private String name;

    @Schema(description = "Quantity of orders submitted by the player in the current turn", example = "3")
    private int quantityOrders;

    @Schema(description = "The empire controlled by this player")
    private EmpireDto empire;

}