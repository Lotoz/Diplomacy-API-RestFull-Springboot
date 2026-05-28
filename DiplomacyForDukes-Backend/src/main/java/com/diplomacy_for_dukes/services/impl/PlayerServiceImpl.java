package com.diplomacy_for_dukes.services.impl;

import com.diplomacy_for_dukes.dto.results.OrderResultDto;
import com.diplomacy_for_dukes.dto.results.PlayerDashboardDto;
import com.diplomacy_for_dukes.enteties.game.*;
import com.diplomacy_for_dukes.enteties.game.enums.TypeTurn;
import com.diplomacy_for_dukes.enteties.game.troops.Troop;
import com.diplomacy_for_dukes.exception.DBFailedMethodException;
import com.diplomacy_for_dukes.exception.ResourceNotFoundException;
import com.diplomacy_for_dukes.repository.*;
import com.diplomacy_for_dukes.services.interfaces.IPlayerService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class PlayerServiceImpl implements IPlayerService {

    private final PlayerRepository playerRepository;
    private final EmpireRepository empireRepository;
    private final ZoneRepository zoneRepository;
    private final TurnRepository turnRepository;
    private final OrderRepository orderRepository;
    private final TroopRepository troopRepository;
    private final SupplyRepository supplyRepository;

    // -----------------------------
    //  METODOS PUBLICOS
    // -----------------------------

    @Transactional
    @Override
    public void deletePlayer(String username) {
        Player player = getPlayer(username);
        Empire empire = player.getEmpire();
        empire.setPlayer(null);
        List<Supply> supplies = player.getSupplies();
        supplies.forEach(
                supply -> {
                    Zone zone = supply.getZone();
                    zone.setSupply(null);
                    supply.setPlayer(null);
                    zoneRepository.save(zone);
                }
        );
        supplyRepository.saveAll(supplies);
        List<Troop> troops = player.getTroops();
        troops.forEach(troop -> {
            Zone zone = troop.getZone();
            zone.setTroop(null);
            zoneRepository.save(zone);

        });
        troopRepository.deleteAll();
        empireRepository.save(empire);
        playerRepository.delete(player);
    }

    @Transactional
    @Override
    public Troop updateTroopName(String username, Long troopId, String newName) {
        Player player = getPlayer(username);
        Troop troop = troopRepository.findById(troopId)
                .orElseThrow(() -> new ResourceNotFoundException("Troop not found"));

        if (troop.getPlayer().getId() != player.getId()) {
            throw new DBFailedMethodException("This troop does not belong to you.");
        }

        troop.setName(newName);
        return troopRepository.save(troop);
    }

    @Transactional(readOnly = true)
    @Override
    public List<Order> allOrders(String username) {
        Player player = getPlayer(username);
        Turn turn = turnRepository.findTopByRound_Game_IdOrderByIdDesc(player.getGame().getId()).orElseThrow(() -> new ResourceNotFoundException("Turn not found"));
        return player.getOrders().stream()
                .filter(order -> order.getTurn().getId() == turn.getId())
                .toList();
    }

    @Override
    public List<Troop> allTroops(String username) {
        return getPlayer(username).getTroops();
    }

    @Override
    public List<Supply> allSupplies(String username) {
        return getPlayer(username).getSupplies();
    }

    @Override
    public Map<Long, Boolean> troopWithOrder(String username) {
        List<Order> orders = allOrders(username);
        Map<Long, Boolean> map = new HashMap<>();
        for (Order order : orders) {
            if (order.getTroop() != null) {
                map.put(order.getTroop().getId(), true);
            }
        }
        return map;
    }

    @Transactional(readOnly = true)
    @Override
    public PlayerDashboardDto getPlayerDashboard(String username) {
        Player player = getPlayer(username);
        Game game = player.getGame();
        //Obtenemos el turno actual
        Turn currentTurn = turnRepository.findTopByRound_Game_IdOrderByIdDesc(game.getId()).orElseThrow(() -> new ResourceNotFoundException("Turn not found"));

        //Listar ordenes del turno anterior
        List<OrderResultDto> orderResultDtos = new ArrayList<>();
        if (currentTurn.getId() > 1) { //Revisamos que no sea este el primer turno
            Long lastTurn = currentTurn.getId() - 1;
            List<Order> oldOrders = orderRepository.findByTurnId(lastTurn);
            orderResultDtos = oldOrders.stream()
                    .filter( order -> order.getPlayer().getId() == player.getId()) //Solo las ordenes del propio jugador
                    .map( order -> new OrderResultDto(
                                    order.getTroop() != null ? order.getTroop().getName() : "New Troop",
                                    order.getTypeMove().name(),
                                    order.getTargetZone() != null ? order.getTargetZone().getName() : "Zone N/A",
                                    order.getOrderStatus().name()
                            )
                    ).toList();
        }
        String actionMessage = calculateActionRequired(currentTurn,player);

        return new PlayerDashboardDto(
                currentTurn.getTypeTurn().name() + " of " + currentTurn.getRound().getYear(),
                actionMessage,
                player.getSupplies().size(),
                orderResultDtos
        );
    }

    @Transactional(readOnly = true)
    private Player getPlayer(String username) {
        return playerRepository.findByName(username).orElseThrow(() -> new ResourceNotFoundException("Player not found"));
    }


    // -----------------------------
    //  METODOS PRIVADOS
    // -----------------------------

    private String calculateActionRequired(Turn currentTurn, Player player) {
        if(currentTurn.getTypeTurn().equals(TypeTurn.SPRING_MOVEMENT) || currentTurn.getTypeTurn().equals(TypeTurn.AUTUMN_MOVEMENT)) {
            return "Movement Phase: You can issue Move, Stay, Support, or Convoy orders to your troops.";
        } else if(currentTurn.getTypeTurn().equals(TypeTurn.SPRING_RETREAT) || currentTurn.getTypeTurn().equals(TypeTurn.AUTUMN_RETREAT)) {
            boolean needsToRetreat = player.getTroops().stream().anyMatch(Troop::isNeedsRetreat);
            return needsToRetreat ? "You have troops that were dislodged, you must select a valid zone for them to retreat to."
                    : "You do not have troops in danger. Wait for the other players to resolve the next turn.";
        } else if (currentTurn.getTypeTurn().equals(TypeTurn.WINTER_ADJUSTMENT)) {
            int balance = player.getBalance();
            if (balance > 0){
                return "Your empire has conquered new supplies, you can build new troops to expand!";
            } else if (balance < 0 ) {
                return "Your empire has lost supplies, you must disband troops.";
            } else {
                return "Your empire neither gained nor lost supplies, you remain the same.";
            }
        }
        return "Action FAILED"; //SI algo fallara
    }
}