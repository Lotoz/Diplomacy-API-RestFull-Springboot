package com.diplomacy_for_dukes.dto.results;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class PlayerDashboardDto {

    @Schema(description = "Name of the current phase and year", example = "SPRING_MOVEMENT of 1901")
    private String currentPhaseName;

    @Schema(description = "Message indicating what actions the player must take this turn", example = "Movement Phase: You can issue Move, Stay, Support, or Convoy orders to your troops.")
    private String actionRequiredMessage;

    @Schema(description = "Total amount of supply centers the player currently controls", example = "3")
    private int supplies;

    @Schema(description = "List of results from the player's orders in the previous turn")
    List<OrderResultDto> lastTurnResults;
}