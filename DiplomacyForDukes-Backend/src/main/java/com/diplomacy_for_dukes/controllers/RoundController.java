package com.diplomacy_for_dukes.controllers;

import com.diplomacy_for_dukes.dto.entetiesdto.OrderDto;
import com.diplomacy_for_dukes.dto.entetiesdto.RoundDto;
import com.diplomacy_for_dukes.dto.requests.ErrorDto;
import com.diplomacy_for_dukes.enteties.game.Order;
import com.diplomacy_for_dukes.mapper.OrderMapper;
import com.diplomacy_for_dukes.mapper.RoundMapper;
import com.diplomacy_for_dukes.services.interfaces.IRoundService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/diplomacy/round")
@Tag(
        name = "Round Controller",
        description = "APIs for managing round-related operations."
)
public class RoundController {

    private final IRoundService roundService;
    private final RoundMapper roundMapper;
    private final OrderMapper orderMapper;

    // ---------------------------------------------------------
    // GET ROUND BY GAME ID
    // ---------------------------------------------------------
    @Operation(
            summary = "Get current round of a game",
            description = "Returns the round associated with the specified game ID."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Round retrieved successfully",
                    content = @Content(schema = @Schema(implementation = RoundDto.class))),
            @ApiResponse(responseCode = "404", description = "Round or game not found",
                    content = @Content(schema = @Schema(implementation = ErrorDto.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(schema = @Schema(implementation = ErrorDto.class)))
    })
    @GetMapping("/{gameId}")
    public ResponseEntity<RoundDto> getRound(@PathVariable Long gameId) {
        return ResponseEntity.ok(
                roundMapper.toDto(roundService.getRound(gameId))
        );
    }

    // ---------------------------------------------------------
    // GET ALL ORDERS OF A ROUND
    // ---------------------------------------------------------
    @Operation(
            summary = "Get all orders of a round",
            description = "Returns all orders associated with the specified round."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Orders retrieved successfully",
                    content = @Content(schema = @Schema(implementation = OrderDto.class))),
            @ApiResponse(responseCode = "404", description = "Round not found",
                    content = @Content(schema = @Schema(implementation = ErrorDto.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(schema = @Schema(implementation = ErrorDto.class)))
    })
    @GetMapping("/{roundId}/orders")
    public ResponseEntity<List<OrderDto>> getAllOrders(@PathVariable Long roundId) {
        List<Order> orders = roundService.allOrders(roundId);
        return ResponseEntity.ok(
                orders.stream().map(orderMapper::toDto).toList()
        );
    }
}
