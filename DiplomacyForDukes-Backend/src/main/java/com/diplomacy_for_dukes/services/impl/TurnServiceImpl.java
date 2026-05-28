package com.diplomacy_for_dukes.services.impl;

import com.diplomacy_for_dukes.enteties.game.Order;
import com.diplomacy_for_dukes.enteties.game.Player;
import com.diplomacy_for_dukes.enteties.game.Turn;
import com.diplomacy_for_dukes.enteties.game.Zone;
import com.diplomacy_for_dukes.enteties.game.enums.TypeMove;
import com.diplomacy_for_dukes.enteties.game.enums.TypeZone;
import com.diplomacy_for_dukes.enteties.game.troops.Ship;
import com.diplomacy_for_dukes.enteties.game.troops.Soldier;
import com.diplomacy_for_dukes.enteties.game.troops.Troop;
import com.diplomacy_for_dukes.exception.DBFailedMethodException;
import com.diplomacy_for_dukes.exception.NotValidMovementException;
import com.diplomacy_for_dukes.exception.ResourceNotFoundException;
import com.diplomacy_for_dukes.repository.*;
import com.diplomacy_for_dukes.services.interfaces.ITurnService;
import com.diplomacy_for_dukes.services.interfaces.IMapService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static com.diplomacy_for_dukes.services.impl.checker.Checker.*;

@Service
@RequiredArgsConstructor
public class TurnServiceImpl implements ITurnService {

    private final TroopRepository troopRepository;
    private final ZoneRepository zoneRepository;
    private final IMapService mapService;
    private final OrderRepository orderRepository;
    private final PlayerRepository playerRepository;
    private final TurnRepository turnRepository;

    // -----------------------------
    //      Métodos públicos
    // -----------------------------

    @Override
    @Transactional
    public void submitOrderMove(String username, Long troopId, String targetZoneName) {

        Player player = getPlayer(username);
        Turn turn = getCurrentTurn(player);
        if (isWinter(turn)){
            throw new NotValidMovementException("You cannot assign this type of order in winter.");
        }
        Troop troop = troopRepository.findById(troopId).orElseThrow(() -> new ResourceNotFoundException("Troop does not exist."));
        Zone targetZone = zoneRepository.findByName(targetZoneName).orElseThrow(() -> new ResourceNotFoundException("Target zone does not exist."));

        if (isNotTheOwner(player, troop)) {
            throw new DBFailedMethodException("This troop is not yours.");
        }
        if (validateOrder(turn.getId(), troop.getId())) {
            throw new NotValidMovementException("Order already exists.");
        }

        boolean isAdjacent = mapService.isLimitZone(troop, targetZone.getName());
        boolean isPotentialConvoy = troop instanceof Soldier &&
                troop.getZone().getType() == TypeZone.COAST &&
                targetZone.getType() == TypeZone.COAST;

        if ((isAdjacent || isPotentialConvoy) && isValidZoneForTroop(targetZone, troop)) {
            Order order = new Order();
            order.setTroop(troop);
            order.setTypeMove(TypeMove.MOVE);
            order.setTargetZone(targetZone);
            order.setPlayer(player);
            order.setTurn(turn);
            orderRepository.save(order);
        } else {
            throw new NotValidMovementException("Move is not valid. There is no adjacency or possibility of a convoy.");
        }
    }

    @Override
    @Transactional
    public void submitOrderSupport(String username, Long troopToSupportId, Long supportingTroopId) {
        Player player = getPlayer(username);
        Turn turn = getCurrentTurn(player);

        if (isWinter(turn)){
            throw new NotValidMovementException("You cannot assign this type of order in winter.");
        }
        if (validateOrder(turn.getId(), supportingTroopId)) {
            throw new NotValidMovementException("Order already exists for the supporting troop.");
        }

        if (troopToSupportId.equals(supportingTroopId)) {
            throw new ResourceNotFoundException("The selection is invalid.");
        }

        Troop troopToSupport = troopRepository.findById(troopToSupportId).orElseThrow(() -> new ResourceNotFoundException("The troop to support does not exist."));
        Troop supportingTroop = troopRepository.findById(supportingTroopId).orElseThrow(() -> new ResourceNotFoundException("The supporting troop does not exist."));

        if (isNotTheOwner(player, supportingTroop)) {
            throw new DBFailedMethodException("This troop is not yours.");
        }

        if (mapService.isLimitZone(supportingTroop, troopToSupport.getZone().getName())) {
            Order order = new Order();
            order.setTroop(supportingTroop);
            order.setTypeMove(TypeMove.SUPPORT);
            order.setTargetTroop(troopToSupport);
            order.setTargetZone(troopToSupport.getZone());
            order.setPlayer(player);
            order.setTurn(turn);
            orderRepository.save(order);
        } else {
            throw new NotValidMovementException("The support move is not valid.");
        }
    }

    @Override
    @Transactional
    public void submitOrderConvoy(String username, Long shipTroopId, Long soldierTroopId, String targetZoneName) {
        Player player = getPlayer(username);
        Turn turn = getCurrentTurn(player);

        if (isWinter(turn)){
            throw new NotValidMovementException("You cannot assign this type of order in winter.");
        }
        Troop ship = troopRepository.findById(shipTroopId).orElseThrow(() -> new ResourceNotFoundException("The ship does not exist."));
        Troop soldierToConvoy = troopRepository.findById(soldierTroopId).orElseThrow(() -> new ResourceNotFoundException("The soldier does not exist."));
        Zone targetZone = zoneRepository.findByName(targetZoneName).orElseThrow(() -> new ResourceNotFoundException("Target zone does not exist."));

        if (isNotTheOwner(player, ship)) {
            throw new DBFailedMethodException("This ship is not yours.");
        }

        if (validateOrder(turn.getId(), ship.getId())) {
            throw new NotValidMovementException("Order already exists for this ship.");
        }

        if (!(ship instanceof Ship) || !(soldierToConvoy instanceof Soldier)) {
            throw new NotValidMovementException("Only ships can convoy soldiers.");
        }
        if (ship.getZone().getType() != TypeZone.SEA) {
            throw new NotValidMovementException("Ships must be at sea to perform a convoy.");
        }

        Order order = new Order();
        order.setTroop(ship);
        order.setTypeMove(TypeMove.CONVOY);
        order.setTargetTroop(soldierToConvoy);
        order.setTargetZone(targetZone);
        order.setPlayer(player);
        order.setTurn(turn);
        orderRepository.save(order);
    }

    @Override
    @Transactional
    public void submitStayOrder(String username, Long troopId, String targetZoneName) {
        Player player = getPlayer(username);
        Turn turn = getCurrentTurn(player);

        if (isWinter(turn)){
            throw new NotValidMovementException("You cannot assign this type of order in winter.");
        }
        Troop troop = troopRepository.findById(troopId).orElseThrow(() -> new ResourceNotFoundException("The troop does not exist."));

        if (validateOrder(turn.getId(), troop.getId())) {
            throw new NotValidMovementException("Order already exists.");
        }

        if (isNotTheOwner(player, troop)) {
            throw new DBFailedMethodException("This troop is not yours.");
        }

        Order order = new Order();
        order.setTroop(troop);
        order.setTypeMove(TypeMove.STAY);
        order.setTargetZone(troop.getZone());
        order.setPlayer(player);
        order.setTurn(turn);
        orderRepository.save(order);
    }

    @Override
    @Transactional
    public void submitCreateOrder(String username, String zoneName, Integer troopType) {
        Player player = getPlayer(username);
        Turn turn = getCurrentTurn(player);
        Zone targetZone = zoneRepository.findByName(zoneName)
                .orElseThrow(() -> new ResourceNotFoundException("The zone does not exist."));

        validateCreateLimit(turn, player);

        if (troopType == null || (troopType != 1 && troopType != 2)) {
            throw new NotValidMovementException("Invalid troop type. Use 1 for Ship or 2 for Soldier.");
        }

        if (troopType == 1 && targetZone.getType() != TypeZone.COAST) {
            throw new NotValidMovementException("You cannot build a ship in an inland zone.");
        }

        Order order = new Order();
        order.setTypeMove(TypeMove.CREATE);
        order.setTargetZone(targetZone);
        order.setPlayer(player);
        order.setTurn(turn);
        order.setBuildTroopType(troopType);

        orderRepository.save(order);
    }

    @Override
    @Transactional
    public void submitDeleteOrder(String username, Long troopId) {
        Player player = getPlayer(username);
        Turn turn = getCurrentTurn(player);
        Troop troop = troopRepository.findById(troopId).orElseThrow(() -> new ResourceNotFoundException("Troop does not exist."));

        if (isNotTheOwner(player, troop)) {
            throw new DBFailedMethodException("This troop is not yours.");
        }

        validateDeleteLimit(turn, player);

        if (player.getTroops().contains(troop)) {
            Order order = new Order();
            order.setTypeMove(TypeMove.DELETE);
            order.setTroop(troop);
            order.setPlayer(player);
            order.setTurn(turn);
            orderRepository.save(order);
        }
    }

    @Override
    @Transactional
    public void clearPreviousOrderIfExists(String username, Long troopId) {
        Player player = getPlayer(username);
        Turn turn = getCurrentTurn(player);
        orderRepository.findByTurnIdAndTroopId(turn.getId(), troopId)
                .ifPresent(existingOrder -> {
                    orderRepository.delete(existingOrder);
                    orderRepository.flush();
                });
    }

    // -----------------------------
    //      Métodos Privados
    // -----------------------------

    private Player getPlayer(String username) {
        return playerRepository.findByName(username)
                .orElseThrow(() -> new ResourceNotFoundException("Player not found."));
    }

    private Turn getCurrentTurn(Player player) {
        return turnRepository.findTopByRound_Game_IdOrderByIdDesc(player.getGame().getId())
                .orElseThrow(() -> new ResourceNotFoundException("No active turn for this game."));
    }

    private void validateCreateLimit(Turn turn, Player player) {
        if (player.getBalance() <= 0) {
            throw new NotValidMovementException("You do not have enough supplies to create troops.");
        }
        long currentCreates = orderRepository.countByTurnIdAndPlayerIdAndTypeMove(turn.getId(), player.getId(), TypeMove.CREATE);
        if (currentCreates >= player.getBalance()) {
            throw new NotValidMovementException("You have already reached your troop creation limit for this turn.");
        }
    }

    private void validateDeleteLimit(Turn turn, Player player) {
        if (player.getBalance() >= 0) {
            throw new NotValidMovementException("You do not need to delete troops this turn.");
        }
        long currentDeletes = orderRepository.countByTurnIdAndPlayerIdAndTypeMove(turn.getId(), player.getId(), TypeMove.DELETE);
        if (currentDeletes == player.getBalance()) {
            throw new NotValidMovementException("You have already reached your troop deletion limit for this turn.");
        }
    }

    private boolean validateOrder(Long turnId, Long troopId) {
        return orderRepository.existsByTurnIdAndTroopId(turnId, troopId);
    }
}