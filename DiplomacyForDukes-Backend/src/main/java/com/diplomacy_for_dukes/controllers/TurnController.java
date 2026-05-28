package com.diplomacy_for_dukes.controllers;

import com.diplomacy_for_dukes.dto.requests.ErrorDto;
import com.diplomacy_for_dukes.dto.requests.TurnOrderRequestDto;
import com.diplomacy_for_dukes.services.interfaces.ITurnService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/diplomacy/turns/order")
@Tag(
        name = "Turn Controller",
        description = "APIs for managing turn orders."
)
public class TurnController {

    private final ITurnService turnService;

    // ---------------------------------------------------------
    // MOVE ORDER
    // ---------------------------------------------------------
    @Operation(
            summary = "Submit a move order",
            description = "Registers a move order for the authenticated player's troop."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Move order registered successfully"),
            @ApiResponse(responseCode = "404", description = "Troop or zone not found",
                    content = @Content(schema = @Schema(implementation = ErrorDto.class))),
            @ApiResponse(responseCode = "409", description = "Order already exists or invalid action",
                    content = @Content(schema = @Schema(implementation = ErrorDto.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(schema = @Schema(implementation = ErrorDto.class)))
    })
    @PostMapping("/move")
    public ResponseEntity<String> submitMove(
            @Valid @RequestBody TurnOrderRequestDto dto,
            @AuthenticationPrincipal UserDetails user
    ) {
        turnService.submitOrderMove(user.getUsername(), dto.getTroopId(), dto.getZoneName());
        return ResponseEntity.ok("Move order registered successfully.");
    }

    // ---------------------------------------------------------
    // SUPPORT ORDER
    // ---------------------------------------------------------
    @Operation(
            summary = "Submit a support order",
            description = "Registers a support order for the authenticated player's troop."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Support order registered successfully"),
            @ApiResponse(responseCode = "404", description = "Troop or target troop not found",
                    content = @Content(schema = @Schema(implementation = ErrorDto.class))),
            @ApiResponse(responseCode = "409", description = "Order already exists or invalid action",
                    content = @Content(schema = @Schema(implementation = ErrorDto.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(schema = @Schema(implementation = ErrorDto.class)))
    })
    @PostMapping("/support")
    public ResponseEntity<String> submitSupport(
            @Valid @RequestBody TurnOrderRequestDto dto,
            @AuthenticationPrincipal UserDetails user
    ) {
        turnService.submitOrderSupport(user.getUsername(), dto.getTargetTroopId(), dto.getTroopId());
        return ResponseEntity.ok("Support order registered successfully.");
    }

    // ---------------------------------------------------------
    // CONVOY ORDER
    // ---------------------------------------------------------
    @Operation(
            summary = "Submit a convoy order",
            description = "Registers a convoy order for the authenticated player's troop."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Convoy order registered successfully"),
            @ApiResponse(responseCode = "404", description = "Troop, target troop, or zone not found",
                    content = @Content(schema = @Schema(implementation = ErrorDto.class))),
            @ApiResponse(responseCode = "409", description = "Order already exists or invalid action",
                    content = @Content(schema = @Schema(implementation = ErrorDto.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(schema = @Schema(implementation = ErrorDto.class)))
    })
    @PostMapping("/convoy")
    public ResponseEntity<String> submitConvoy(
            @Valid @RequestBody TurnOrderRequestDto dto,
            @AuthenticationPrincipal UserDetails user
    ) {
        turnService.submitOrderConvoy(
                user.getUsername(),
                dto.getTroopId(),
                dto.getTargetTroopId(),
                dto.getZoneName()
        );
        return ResponseEntity.ok("Convoy order registered successfully.");
    }

    // ---------------------------------------------------------
    // STAY ORDER
    // ---------------------------------------------------------
    @Operation(
            summary = "Submit a stay order",
            description = "Registers a stay/hold order for the authenticated player's troop."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Stay order registered successfully"),
            @ApiResponse(responseCode = "404", description = "Troop or zone not found",
                    content = @Content(schema = @Schema(implementation = ErrorDto.class))),
            @ApiResponse(responseCode = "409", description = "Order already exists or invalid action",
                    content = @Content(schema = @Schema(implementation = ErrorDto.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(schema = @Schema(implementation = ErrorDto.class)))
    })
    @PostMapping("/stay")
    public ResponseEntity<String> submitStay(
            @Valid @RequestBody TurnOrderRequestDto dto,
            @AuthenticationPrincipal UserDetails user
    ) {
        turnService.submitStayOrder(user.getUsername(), dto.getTroopId(), dto.getZoneName());
        return ResponseEntity.ok("Stay order registered successfully.");
    }

    // ---------------------------------------------------------
    // CREATE ORDER
    // ---------------------------------------------------------
    @Operation(
            summary = "Submit a create order",
            description = "Registers a create/build order for the authenticated player."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Create order registered successfully"),
            @ApiResponse(responseCode = "404", description = "Zone not found",
                    content = @Content(schema = @Schema(implementation = ErrorDto.class))),
            @ApiResponse(responseCode = "409", description = "Order already exists or invalid action",
                    content = @Content(schema = @Schema(implementation = ErrorDto.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(schema = @Schema(implementation = ErrorDto.class)))
    })
    @PostMapping("/create")
    public ResponseEntity<String> submitCreate(
            @Valid @RequestBody TurnOrderRequestDto dto,
            @AuthenticationPrincipal UserDetails user
    ) {
        turnService.submitCreateOrder(user.getUsername(), dto.getZoneName(), dto.getTroopType());
        return ResponseEntity.ok("Create order registered successfully.");
    }

    // ---------------------------------------------------------
    // DELETE ORDER
    // ---------------------------------------------------------
    @Operation(
            summary = "Submit a delete order",
            description = "Registers a delete/disband order for the authenticated player's troop."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Delete order registered successfully"),
            @ApiResponse(responseCode = "404", description = "Troop not found",
                    content = @Content(schema = @Schema(implementation = ErrorDto.class))),
            @ApiResponse(responseCode = "409", description = "Order already exists or invalid action",
                    content = @Content(schema = @Schema(implementation = ErrorDto.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(schema = @Schema(implementation = ErrorDto.class)))
    })
    @PostMapping("/delete")
    public ResponseEntity<String> submitDelete(
            @Valid @RequestBody TurnOrderRequestDto dto,
            @AuthenticationPrincipal UserDetails user
    ) {
        turnService.submitDeleteOrder(user.getUsername(), dto.getTroopId());
        return ResponseEntity.ok("Delete order registered successfully.");
    }

    // ---------------------------------------------------------
    // CLEAR ORDER
    // ---------------------------------------------------------
    @Operation(
            summary = "Clear a troop's previous order",
            description = "Deletes the previously submitted order for the specified troop."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Order cleared successfully"),
            @ApiResponse(responseCode = "404", description = "Troop not found",
                    content = @Content(schema = @Schema(implementation = ErrorDto.class))),
            @ApiResponse(responseCode = "409", description = "No order to clear",
                    content = @Content(schema = @Schema(implementation = ErrorDto.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(schema = @Schema(implementation = ErrorDto.class)))
    })
    @DeleteMapping("/clear")
    public ResponseEntity<String> submitClear(
            @Valid @RequestBody TurnOrderRequestDto dto,
            @AuthenticationPrincipal UserDetails user
    ) {
        turnService.clearPreviousOrderIfExists(user.getUsername(), dto.getTroopId());
        return ResponseEntity.ok("Order cleared successfully.");
    }
}
