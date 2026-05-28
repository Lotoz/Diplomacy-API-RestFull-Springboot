package com.diplomacy_for_dukes.dto.requests;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class WaitingGameResponseDto {

    @Schema(description = "Current status of the game lobby (e.g., WAITING, READY)", example = "WAITING")
    private String status;

    @Schema(description = "Number of players currently joined in the game", example = "4")
    private int currentPlayers;

    @Schema(description = "Indicates whether the game has reached the required number of players to start", example = "false")
    private boolean canStart;
}