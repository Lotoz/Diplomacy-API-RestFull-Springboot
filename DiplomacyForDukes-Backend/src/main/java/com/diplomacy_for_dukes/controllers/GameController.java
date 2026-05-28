package com.diplomacy_for_dukes.controllers;

import com.diplomacy_for_dukes.dto.entetiesdto.GameDto;
import com.diplomacy_for_dukes.dto.entetiesdto.TurnDto;
import com.diplomacy_for_dukes.dto.requests.ErrorDto;
import com.diplomacy_for_dukes.dto.requests.TieRequest;
import com.diplomacy_for_dukes.enteties.game.Game;
import com.diplomacy_for_dukes.enteties.game.Player;
import com.diplomacy_for_dukes.enteties.game.Turn;
import com.diplomacy_for_dukes.mapper.GameMapper;
import com.diplomacy_for_dukes.mapper.TurnMapper;
import com.diplomacy_for_dukes.services.interfaces.IGameService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/diplomacy/game")
@Tag(
        name = "Game Controller",
        description = "APIs for managing game operations."
)
public class GameController {

    private final IGameService gameService;
    private final TurnMapper turnMapper;
    private final GameMapper gameMapper;

    // ---------------------------------------------------------
    // GET GAME BY ID
    // ---------------------------------------------------------
    @Operation(
            summary = "Get a game by ID",
            description = "Returns the game associated with the provided ID."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Game retrieved successfully",
                    content = @Content(schema = @Schema(implementation = GameDto.class))),
            @ApiResponse(responseCode = "404", description = "Game not found",
                    content = @Content(schema = @Schema(implementation = ErrorDto.class)))
    })
    @GetMapping("/{gameId}")
    public ResponseEntity<GameDto> getGame(@PathVariable Long gameId) {
        Game game = gameService.getGame(gameId);
        return ResponseEntity.ok(gameMapper.toDto(game));
    }

    // ---------------------------------------------------------
    // GET ALL GAMES
    // ---------------------------------------------------------
    @Operation(
            summary = "Get all games",
            description = "Returns a list of all existing games."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Games retrieved successfully",
                    content = @Content(schema = @Schema(implementation = GameDto.class))),
            @ApiResponse(responseCode = "404", description = "No games found",
                    content = @Content(schema = @Schema(implementation = ErrorDto.class)))
    })
    @GetMapping("/all")
    public ResponseEntity<List<GameDto>> getAllGames() {
        return ResponseEntity.ok(
                gameService.getAllGames().stream().map(gameMapper::toDto).toList()
        );
    }

    // ---------------------------------------------------------
    // RESOLVE TURN
    // ---------------------------------------------------------
    @Operation(
            summary = "Resolve a turn",
            description = "Resolves the specified turn and returns the result."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Turn resolved successfully"),
            @ApiResponse(responseCode = "404", description = "Game or turn not found",
                    content = @Content(schema = @Schema(implementation = ErrorDto.class))),
            @ApiResponse(responseCode = "409", description = "Turn already resolved or tie detected",
                    content = @Content(schema = @Schema(implementation = ErrorDto.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(schema = @Schema(implementation = ErrorDto.class)))
    })
    @PostMapping("/turn/{turnId}/resolve")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<String> resolveTurn(@PathVariable Long turnId) {
        Player winner = gameService.resolveTurn(turnId);

        if (winner == null) {
            return ResponseEntity.ok("Turn resolved successfully.");
        }
        return ResponseEntity.ok("The winner is: " + winner.getName());
    }

    // ---------------------------------------------------------
    // GET CURRENT TURN
    // ---------------------------------------------------------
    @Operation(
            summary = "Get current turn of a round",
            description = "Returns the turn currently being played in the specified round."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Turn retrieved successfully",
                    content = @Content(schema = @Schema(implementation = TurnDto.class))),
            @ApiResponse(responseCode = "404", description = "Turn not found",
                    content = @Content(schema = @Schema(implementation = ErrorDto.class)))
    })
    @GetMapping("/turn/current/{roundId}")
    public ResponseEntity<TurnDto> getTurnStatus(@PathVariable Long roundId) {
        Turn turn = gameService.getTurn(roundId);
        return ResponseEntity.ok(turnMapper.toDto(turn));
    }

    // ---------------------------------------------------------
    // TIEBREAKER
    // ---------------------------------------------------------
    @Operation(
            summary = "Resolve a tie",
            description = "Resolves a tie or applies a tiebreaker depending on the request."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Tie resolved successfully"),
            @ApiResponse(responseCode = "404", description = "Game not found",
                    content = @Content(schema = @Schema(implementation = ErrorDto.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(schema = @Schema(implementation = ErrorDto.class)))
    })
    @PostMapping("/tie/{gameId}")
    public ResponseEntity<String> tieBreakerOrTie(
            @PathVariable Long gameId,
            @Valid @RequestBody TieRequest tieRequest
    ) {
        return ResponseEntity.ok(
                gameService.tieBreakerOrTie(gameId, tieRequest.isTieBreaker())
        );
    }

    // ---------------------------------------------------------
    // RESET ORDERS
    // ---------------------------------------------------------
    @Operation(
            summary = "Reset round orders",
            description = "Clears all orders for the current round of the specified game."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Orders reset successfully"),
            @ApiResponse(responseCode = "404", description = "Game not found",
                    content = @Content(schema = @Schema(implementation = ErrorDto.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(schema = @Schema(implementation = ErrorDto.class)))
    })
    @DeleteMapping("/{gameId}/reset-orders")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<String> resetTurnOrders(@PathVariable Long gameId) {
        gameService.resetOrders(gameId);
        return ResponseEntity.ok("Game orders have been cleared.");
    }
}
