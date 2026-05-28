package com.diplomacy_for_dukes.controllers;

import com.diplomacy_for_dukes.dto.entetiesdto.*;
import com.diplomacy_for_dukes.dto.requests.ErrorDto;
import com.diplomacy_for_dukes.dto.requests.RequestEmpireDto;
import com.diplomacy_for_dukes.dto.requests.WaitingGameResponseDto;
import com.diplomacy_for_dukes.enteties.game.Empire;
import com.diplomacy_for_dukes.enteties.game.Player;
import com.diplomacy_for_dukes.mapper.*;
import com.diplomacy_for_dukes.services.interfaces.IHomeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/diplomacy/home")
@Tag(
        name = "Home Controller",
        description = "APIs for managing lobby and game setup operations."
)
public class HomeController {

    private final IHomeService iHomeService;
    private final GameMapper gameMapper;
    private final PlayerMapper playerMapper;
    private final EmpireMapper empireMapper;

    // ---------------------------------------------------------
    // CREATE GAME
    // ---------------------------------------------------------
    @Operation(
            summary = "Create a new game",
            description = "Creates a new game instance and returns its information."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Game created successfully",
                    content = @Content(schema = @Schema(implementation = GameDto.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(schema = @Schema(implementation = ErrorDto.class)))
    })
    @PostMapping("/create-game")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<GameDto> createGame() {
        return ResponseEntity.ok(gameMapper.toDto(iHomeService.createNewGame()));
    }

    // ---------------------------------------------------------
    // JOIN GAME
    // ---------------------------------------------------------
    @Operation(
            summary = "Join a game",
            description = "Allows a user to join a game if it has not started and has available slots."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Player joined successfully",
                    content = @Content(schema = @Schema(implementation = PlayerDto.class))),
            @ApiResponse(responseCode = "404", description = "Game not found",
                    content = @Content(schema = @Schema(implementation = ErrorDto.class))),
            @ApiResponse(responseCode = "409", description = "Game already started, player already exists, or game is full",
                    content = @Content(schema = @Schema(implementation = ErrorDto.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(schema = @Schema(implementation = ErrorDto.class)))
    })
    @PostMapping("/join-game/{gameId}")
    public ResponseEntity<PlayerDto> joinGame(
            @Parameter(description = "ID of the game to join")
            @PathVariable Long gameId,
            @AuthenticationPrincipal UserDetails user
    ) {
        Player player = iHomeService.joinGame(gameId, user.getUsername());
        return ResponseEntity.ok(playerMapper.toDto(player));
    }

    // ---------------------------------------------------------
    // AVAILABLE EMPIRES
    // ---------------------------------------------------------
    @Operation(
            summary = "Get available empires",
            description = "Returns a list of empires that have not yet been selected in the game."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Empires retrieved successfully",
                    content = @Content(schema = @Schema(implementation = EmpireDto.class))),
            @ApiResponse(responseCode = "404", description = "Game not found",
                    content = @Content(schema = @Schema(implementation = ErrorDto.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(schema = @Schema(implementation = ErrorDto.class)))
    })
    @GetMapping("/empires-available/{gameId}")
    public ResponseEntity<List<EmpireDto>> empiresAvailable(@PathVariable Long gameId) {
        List<Empire> empires = iHomeService.getAvailableEmpires(gameId);
        return ResponseEntity.ok(empireMapper.toDtoList(empires));
    }

    // ---------------------------------------------------------
    // SELECT EMPIRE
    // ---------------------------------------------------------
    @Operation(
            summary = "Select an empire",
            description = "Assigns an empire to the authenticated player. If the choice is Russia, the player must choose a port."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Empire selected successfully",
                    content = @Content(schema = @Schema(implementation = PlayerDto.class))),
            @ApiResponse(responseCode = "404", description = "Game, player, or empire not found",
                    content = @Content(schema = @Schema(implementation = ErrorDto.class))),
            @ApiResponse(responseCode = "409", description = "Game already started",
                    content = @Content(schema = @Schema(implementation = ErrorDto.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(schema = @Schema(implementation = ErrorDto.class)))
    })
    @PostMapping("/select-empire")
    public ResponseEntity<PlayerDto> selectEmpire(
            @Valid @RequestBody RequestEmpireDto requestEmpireDto,
            @AuthenticationPrincipal UserDetails user
    ) {
        Player player = iHomeService.assignEmpire(user.getUsername(), requestEmpireDto.getEmpireId(), requestEmpireDto.getElection());
        return ResponseEntity.ok(playerMapper.toDto(player));
    }

    // ---------------------------------------------------------
    // START GAME
    // ---------------------------------------------------------
    @Operation(
            summary = "Start the game",
            description = "Starts the game if all conditions are met."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Game started successfully"),
            @ApiResponse(responseCode = "404", description = "Game not found",
                    content = @Content(schema = @Schema(implementation = ErrorDto.class))),
            @ApiResponse(responseCode = "409", description = "Game already started",
                    content = @Content(schema = @Schema(implementation = ErrorDto.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(schema = @Schema(implementation = ErrorDto.class)))
    })
    @PostMapping("/start-game/{gameId}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<String> startGame(@PathVariable Long gameId) {
        iHomeService.startMatch(gameId);
        return ResponseEntity.ok("The game has started.");
    }

    // ---------------------------------------------------------
    // GET PLAYERS IN GAME
    // ---------------------------------------------------------
    @Operation(
            summary = "Get players in a game",
            description = "Returns a list of all players currently in the specified game."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Players retrieved successfully",
                    content = @Content(schema = @Schema(implementation = PlayerDto.class))),
            @ApiResponse(responseCode = "404", description = "Game not found",
                    content = @Content(schema = @Schema(implementation = ErrorDto.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(schema = @Schema(implementation = ErrorDto.class)))
    })
    @GetMapping("/players/{gameId}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<List<PlayerDto>> getPlayers(@PathVariable Long gameId) {
        List<Player> players = iHomeService.getPlayersInGame(gameId);
        return ResponseEntity.ok(players.stream().map(playerMapper::toDto).toList());
    }

    // ---------------------------------------------------------
    // WAITING GAME STATUS
    // ---------------------------------------------------------
    @Operation(
            summary = "Waiting room status",
            description = "Returns the current waiting status of the game before it starts."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Waiting status retrieved successfully",
                    content = @Content(schema = @Schema(implementation = WaitingGameResponseDto.class))),
            @ApiResponse(responseCode = "404", description = "Game not found",
                    content = @Content(schema = @Schema(implementation = ErrorDto.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(schema = @Schema(implementation = ErrorDto.class)))
    })
    @GetMapping("/waiting-game/{gameId}")
    public ResponseEntity<WaitingGameResponseDto> waitingGame(@PathVariable Long gameId) {
        return ResponseEntity.ok(iHomeService.watingForNextMatch(gameId));
    }
}
