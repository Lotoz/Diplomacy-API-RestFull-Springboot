package com.diplomacy_for_dukes.controllers;

import com.diplomacy_for_dukes.dto.entetiesdto.ZoneDto;
import com.diplomacy_for_dukes.dto.requests.ErrorDto;
import com.diplomacy_for_dukes.dto.requests.MapRequestDto;
import com.diplomacy_for_dukes.enteties.game.Zone;
import com.diplomacy_for_dukes.mapper.ZoneMapper;
import com.diplomacy_for_dukes.services.interfaces.IMapService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/diplomacy/map")
@Tag(
        name = "Map Controller",
        description = "APIs for managing map-related operations."
)
public class MapController {

    private final IMapService mapService;
    private final ZoneMapper zoneMapper;

    // ---------------------------------------------------------
    // AVAILABLE ZONES
    // ---------------------------------------------------------
    @Operation(
            summary = "Get available zones for a troop",
            description = "Returns a list of zones where the specified troop can move."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Zones retrieved successfully",
                    content = @Content(schema = @Schema(implementation = ZoneDto.class))),
            @ApiResponse(responseCode = "404", description = "Troop not found",
                    content = @Content(schema = @Schema(implementation = ErrorDto.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(schema = @Schema(implementation = ErrorDto.class)))
    })
    @PostMapping("/available-zones")
    public ResponseEntity<List<ZoneDto>> availableZones(
            @Valid @RequestBody MapRequestDto mapRequestDto
    ) {
        Long troopId = mapRequestDto.getTroopId();
        List<Zone> zones = mapService.availableZones(troopId);
        return ResponseEntity.ok(zones.stream().map(zoneMapper::toDto).toList());
    }
}
