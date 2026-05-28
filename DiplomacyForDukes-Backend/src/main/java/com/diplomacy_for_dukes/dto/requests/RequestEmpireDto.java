package com.diplomacy_for_dukes.dto.requests;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RequestEmpireDto {

    @Schema(description = "ID of the empire the player wants to select", example = "3")
    private Long empireId;

    @Schema(description = "Election of the player russian.", example = "NC or null if not russian.")
    private String election;

}