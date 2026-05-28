package com.diplomacy_for_dukes.dto.requests;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TieRequest {

    @Schema(description = "Indicates whether the game should continue (true) or end with multiple winners (false)", example = "true")
    private boolean tieBreaker;

}