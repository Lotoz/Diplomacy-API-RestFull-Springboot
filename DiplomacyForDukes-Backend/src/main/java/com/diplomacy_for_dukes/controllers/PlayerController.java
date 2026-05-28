package com.diplomacy_for_dukes.controllers;

import com.diplomacy_for_dukes.dto.entetiesdto.OrderDto;
import com.diplomacy_for_dukes.dto.entetiesdto.TroopDto;
import com.diplomacy_for_dukes.dto.requests.ErrorDto;
import com.diplomacy_for_dukes.dto.requests.TroopRequest;
import com.diplomacy_for_dukes.dto.results.PlayerDashboardDto;
import com.diplomacy_for_dukes.enteties.game.Order;
import com.diplomacy_for_dukes.enteties.game.troops.Troop;
import com.diplomacy_for_dukes.mapper.OrderMapper;
import com.diplomacy_for_dukes.mapper.TroopMapper;
import com.diplomacy_for_dukes.services.interfaces.IPlayerService;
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

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/diplomacy/players")
@Tag(
        name = "Player Controller",
        description = "APIs for managing player-related operations."
)
public class PlayerController {

    private final IPlayerService playerService;
    private final OrderMapper orderMapper;
    private final TroopMapper troopMapper;

    // ---------------------------------------------------------
    // RENAME TROOP
    // ---------------------------------------------------------
    @Operation(
            summary = "Rename a troop",
            description = "Allows the authenticated player to change the aesthetic name of their troop."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Troop renamed successfully",
                    content = @Content(schema = @Schema(implementation = TroopDto.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request format",
                    content = @Content(schema = @Schema(implementation = ErrorDto.class))),
            @ApiResponse(responseCode = "403", description = "Player does not own this troop",
                    content = @Content(schema = @Schema(implementation = ErrorDto.class))),
            @ApiResponse(responseCode = "404", description = "Troop or player not found",
                    content = @Content(schema = @Schema(implementation = ErrorDto.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(schema = @Schema(implementation = ErrorDto.class)))
    })
    @PutMapping("/troops/rename")
    public ResponseEntity<TroopDto> renameTroop(
            @Valid @RequestBody TroopRequest request,
            @AuthenticationPrincipal UserDetails user
    ) {
        Troop updatedTroop = playerService.updateTroopName(
                user.getUsername(),
                Long.parseLong(request.getTroopId()),
                request.getTroopName()
        );
        return ResponseEntity.ok(troopMapper.toDto(updatedTroop));
    }

    // ---------------------------------------------------------
    // LEAVE GAME
    // ---------------------------------------------------------
    @Operation(
            summary = "Leave the game",
            description = "Removes the authenticated player from the current game."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Player left the game successfully"),
            @ApiResponse(responseCode = "404", description = "Player not found",
                    content = @Content(schema = @Schema(implementation = ErrorDto.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(schema = @Schema(implementation = ErrorDto.class)))
    })
    @DeleteMapping("/leave")
    public ResponseEntity<String> leaveGame(@AuthenticationPrincipal UserDetails user) {
        playerService.deletePlayer(user.getUsername());
        return ResponseEntity.ok("You left the game.");
    }

    // ---------------------------------------------------------
    // GET ALL ORDERS
    // ---------------------------------------------------------
    @Operation(
            summary = "Get all orders",
            description = "Returns all orders associated with the authenticated player."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Orders retrieved successfully",
                    content = @Content(schema = @Schema(implementation = OrderDto.class))),
            @ApiResponse(responseCode = "404", description = "Player not found",
                    content = @Content(schema = @Schema(implementation = ErrorDto.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(schema = @Schema(implementation = ErrorDto.class)))
    })
    @GetMapping("/orders")
    public ResponseEntity<List<OrderDto>> getAllOrders(@AuthenticationPrincipal UserDetails user) {
        List<Order> orders = playerService.allOrders(user.getUsername());
        return ResponseEntity.ok(orders.stream().map(orderMapper::toDto).toList());
    }

    // ---------------------------------------------------------
    // GET ALL TROOPS
    // ---------------------------------------------------------
    @Operation(
            summary = "Get all troops",
            description = "Returns all troops belonging to the authenticated player."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Troops retrieved successfully",
                    content = @Content(schema = @Schema(implementation = TroopDto.class))),
            @ApiResponse(responseCode = "404", description = "Player not found",
                    content = @Content(schema = @Schema(implementation = ErrorDto.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(schema = @Schema(implementation = ErrorDto.class)))
    })
    @GetMapping("/troops")
    public ResponseEntity<List<TroopDto>> getAllTroops(@AuthenticationPrincipal UserDetails user) {
        List<Troop> troops = playerService.allTroops(user.getUsername());
        return ResponseEntity.ok(troops.stream().map(troopMapper::toDto).toList());
    }

    // ---------------------------------------------------------
    // TROOPS WITH ORDER
    // ---------------------------------------------------------
    @Operation(
            summary = "Check troops with assigned orders",
            description = "Returns a map indicating whether each troop has an assigned order."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Troop order status retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Player not found",
                    content = @Content(schema = @Schema(implementation = ErrorDto.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(schema = @Schema(implementation = ErrorDto.class)))
    })
    @GetMapping("/troops/order-status")
    public ResponseEntity<Map<Long, Boolean>> troopWithOrder(@AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(playerService.troopWithOrder(user.getUsername()));
    }

    // ---------------------------------------------------------
    // PLAYER DASHBOARD
    // ---------------------------------------------------------
    @Operation(
            summary = "Get player dashboard",
            description = "Returns a dashboard with the player's current game status, troops, orders, and empire information."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Dashboard retrieved successfully",
                    content = @Content(schema = @Schema(implementation = PlayerDashboardDto.class))),
            @ApiResponse(responseCode = "404", description = "Player not found",
                    content = @Content(schema = @Schema(implementation = ErrorDto.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(schema = @Schema(implementation = ErrorDto.class)))
    })
    @GetMapping("/dashboard")
    public ResponseEntity<PlayerDashboardDto> dashboard(@AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(playerService.getPlayerDashboard(user.getUsername()));
    }
}
