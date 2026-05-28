package com.diplomacy_for_dukes.dto.results;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class OrderResultDto {

    @Schema(description = "Name of the troop that executed the order", example = "Army of Paris")
    private String troopName;

    @Schema(description = "Type of order executed", example = "MOVE")
    private String orderType;

    @Schema(description = "Target zone of the order", example = "Burgundy")
    private String targetZoneName;

    @Schema(description = "Final result of the order after conflict resolution", example = "SUCCESS")
    private String resultStatus;
}