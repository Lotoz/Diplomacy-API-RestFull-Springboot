package com.diplomacy_for_dukes.dto.entetiesdto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GameDto {

    @Schema(description = "Unique identifier of the game", example = "1")
    private Long id;

    @Schema(description = "Date and time when the game started", example = "2026-05-18T10:00:00.000Z")
    private Date dateInitial;

    @Schema(description = "Date and time when the game ended", example = "null", nullable = true)
    private Date dateEnd;

    @Schema(description = "Indicates if the game is currently resolving a tie", example = "false")
    private boolean tiePending;

    @Schema(description = "Number of supply centers required to win the game", example = "18")
    private int suppliesToWin = 18;
}