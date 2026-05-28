package com.diplomacy_for_dukes.dto.entetiesdto;

import com.diplomacy_for_dukes.enteties.game.enums.TypeTurn;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RoundDto {

    @Schema(description = "Unique identifier of the round", example = "2")
    private Long id;

    @Schema(description = "Current phase of the turn (e.g., SPRING_MOVEMENT, AUTUMN_RETREAT)", example = "SPRING_MOVEMENT")
    private TypeTurn typeTurn;

    @Schema(description = "Date when the round started", example = "2026-05-18")
    private LocalDate dateStart;

    @Schema(description = "Date when the round ended", example = "null", nullable = true)
    private LocalDate dateEnd;

    @Schema(description = "Indicates if the round is currently active", example = "true")
    private boolean active;
}