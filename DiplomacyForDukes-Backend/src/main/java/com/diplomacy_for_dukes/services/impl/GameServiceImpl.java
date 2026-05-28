package com.diplomacy_for_dukes.services.impl;

import com.diplomacy_for_dukes.enteties.game.*;
import com.diplomacy_for_dukes.enteties.game.enums.OrderStatus;
import com.diplomacy_for_dukes.enteties.game.enums.TypeMove;
import com.diplomacy_for_dukes.enteties.game.enums.TypeTurn;
import com.diplomacy_for_dukes.enteties.game.troops.Ship;
import com.diplomacy_for_dukes.enteties.game.troops.Soldier;
import com.diplomacy_for_dukes.enteties.game.troops.Troop;
import com.diplomacy_for_dukes.exception.NotValidMovementException;
import com.diplomacy_for_dukes.exception.ResourceNotFoundException;
import com.diplomacy_for_dukes.exception.TieException;
import com.diplomacy_for_dukes.exception.TurnNotActive;
import com.diplomacy_for_dukes.repository.*;
import com.diplomacy_for_dukes.services.interfaces.IGameService;
import com.diplomacy_for_dukes.services.interfaces.IMapService;
import com.diplomacy_for_dukes.services.interfaces.IPlayerService;
import com.diplomacy_for_dukes.services.interfaces.IRoundService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static com.diplomacy_for_dukes.services.impl.checker.Checker.isPortZone;
import static com.diplomacy_for_dukes.services.impl.checker.Checker.isZoneFromNc;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Servicio principal encargado de la lógica de negocio y motor de reglas del juego de Diplomacy.
 * Maneja la resolución de turnos, evaluación de órdenes, algoritmos de resolución de conflictos
 * y la progresión de las fases (Primavera, Otoño, Ajuste de Invierno).
 */
@Service
@RequiredArgsConstructor
public class GameServiceImpl implements IGameService {

    private final IRoundService roundService;
    private final TurnRepository turnRepository;
    private final TroopRepository troopRepository;
    private final PlayerRepository playerRepository;
    private final SupplyRepository supplyRepository;
    private final GameRepository gameRepository;
    private final IMapService mapService;
    private final OrderRepository orderRepository;
    private final ZoneRepository zoneRepository;
    private final IPlayerService playerService;

    // -----------------------------
    //  METODOS PUBLICOS
    // -----------------------------


    @Override
    @Transactional(readOnly = true)
    public Game getGame(Long gameId) {
        return gameRepository.findById(gameId).orElseThrow(() -> new ResourceNotFoundException("Game not found."));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Game> getAllGames() {
        return gameRepository.findAll();
    }

    @Override
    @Transactional
    public void resetOrders(Long gameId) {
        Turn currentTurn = turnRepository.findTopByRound_Game_IdOrderByIdDesc(gameId).orElseThrow(() -> new ResourceNotFoundException("No active turn for this game."));
        List<Order> orders = orderRepository.findByTurnId(currentTurn.getId());
        orderRepository.deleteAll(orders);
    }

    /**
     * Motor principal de resolución del juego. Ejecuta todas las órdenes pendientes
     * evaluándolas según la fase actual del turno.
     * Gestiona la transición entre fases de Movimiento, Retirada y Ajuste de Invierno.
     *
     * @param turnId El ID del turno a resolver.
     * @return El jugador ganador si la resolución del turno resulta en una victoria, null en caso contrario.
     */
    @Override
    @Transactional
    public Player resolveTurn(Long turnId) {
        Turn currentTurn = turnRepository.findById(turnId).orElseThrow(() -> new ResourceNotFoundException("Turn not found."));
        if (currentTurn.getRound().getGame().isActive()) {
            if (!currentTurn.getRound().getGame().isTiePending()) {
                List<Order> allOrders = orderRepository.findByTurnId(turnId);
                if (currentTurn.getActive()) {
                    switch (currentTurn.getTypeTurn()) {
                        case SPRING_MOVEMENT, AUTUMN_MOVEMENT -> {
                            resolveMovementPhase(currentTurn, allOrders);
                            checkRetreatsAndAdvance(currentTurn);
                            if (currentTurn.getTypeTurn() == TypeTurn.AUTUMN_MOVEMENT) {
                                checkConquestSupply();
                                checkDeleteTroop();
                                Player winner = winner(turnId);
                                if (winner != null) {
                                    endTheGame(turnId, winner);
                                    return winner;
                                }
                            }
                        }
                        case SPRING_RETREAT, AUTUMN_RETREAT -> {
                            resolveMovementPhase(currentTurn, allOrders);
                            advanceAfterRetreat(currentTurn);
                        }
                        case WINTER_ADJUSTMENT -> {
                            resolveAdjustmentPhase(allOrders);
                            advanceToNextRound(currentTurn.getRound());
                        }
                    }
                } else {
                    throw new TieException("We had a tie in the game, resolved the tie.");
                }
            } else {
                throw new TurnNotActive("The turn was already resolved.");
            }
        } else {
            throw new NotValidMovementException("The game is no longer available.");
        }
        return null;
    }

    @Override
    @Transactional
    public Player winner(Long turnId) {
        Game game = turnRepository.getGameByTurnId(turnId).orElseThrow(() -> new ResourceNotFoundException("Game not found."));
        List<Player> activePlayers = playerRepository.findByGameId(game.getId());

        if (activePlayers.size() == 1) {
            return activePlayers.getFirst();
        }

        int winningSupplyTarget = game.getSuppliesToWin();

        List<Player> playersReachingTarget = new ArrayList<>();

        for (Player player : activePlayers) {
            int suppliesCount = supplyRepository.countByPlayerId(player.getId());
            if (suppliesCount >= winningSupplyTarget) {
                playersReachingTarget.add(player);
            }
        }
        if (playersReachingTarget.size() == 1) {
            return playersReachingTarget.getFirst();
        } else if (playersReachingTarget.size() > 1) {
            tie(game.getId());
        }
        return null;
    }

    @Override
    @Transactional
    public void tie(Long gameId) {
        Game game = gameRepository.findById(gameId).orElseThrow(() -> new ResourceNotFoundException("Game not found."));
        game.setTiePending(true);
    }

    public String tieBreakerOrTie(Long gameId, boolean tieBreaker) {
        Game game = gameRepository.findById(gameId).orElseThrow(() -> new ResourceNotFoundException("Game not found."));
        if (tieBreaker) {
            int currentTarget = game.getSuppliesToWin() != 0 ? game.getSuppliesToWin() : 18;
            game.setSuppliesToWin(currentTarget + 1);
            gameRepository.save(game);
            return "The game continues.";
        } else {
            List<Player> players = playerRepository.findByGameId(gameId);

            for (Player player : players) {
                if (player.getSupplies().size() != game.getSuppliesToWin()) {
                    game.setNameWinnerOrWinners(game.getNameWinnerOrWinners() + " - " + player.getName());
                }
            }
            game.setDateEnd(LocalDate.now());
            game.setActive(false);
            gameRepository.save(game);
            Round round = roundService.getRound(gameId);
            Turn turn = turnRepository.findById(round.getId()).orElseThrow(() -> new ResourceNotFoundException("Game not found."));
            turn.setActive(false);
            turnRepository.save(turn);
            round.setActive(false);
            round.setDateEnd(LocalDate.now());
            roundService.saveRound(round);
            playerRepository.deleteAll(players);
            return "The winners are " + game.getNameWinnerOrWinners();
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Turn getTurn(Long roundId) {
        return turnRepository.getTheLastTurn(roundId).orElseThrow(() -> new ResourceNotFoundException("Turn not found."));
    }


    // -----------------------------
    //  METODOS PRIVADOS
    // -----------------------------


    @Transactional
    private void endTheGame(Long turnId, Player winner) {
        Turn turn = turnRepository.findById(turnId).orElseThrow(() -> new ResourceNotFoundException("Turn not found."));
        turn.setActive(false);
        turnRepository.save(turn);
        Round round = turn.getRound();
        round.setActive(false);
        round.setDateEnd(LocalDate.now());
        roundService.saveRound(round);
        Game game = round.getGame();
        game.setDateEnd(LocalDate.now());
        game.setActive(false);
        game.setNameWinnerOrWinners(winner.getName());
        gameRepository.save(game);
        playerService.deletePlayer(winner.getName());
    }

    /**
     * Evalúa si una tropa ha permanecido en una zona con Centro de Suministros
     * durante la fase de Otoño para reclamarlo oficialmente para su Imperio.
     */
    @Transactional
    private void checkConquestSupply() {
        List<Zone> zones = zoneRepository.findAll();
        for (Zone zone : zones) {
            if (zone.getSupply() != null && zone.getTroop() != null) {
                Supply supply = zone.getSupply();
                Player conqueror = zone.getTroop().getPlayer();
                if (supply.getPlayer() == null || !supply.getPlayer().equals(conqueror)) {
                    supply.setPlayer(conqueror);
                    conqueror.setBalance(conqueror.getBalance() + 1);
                    supplyRepository.save(supply);
                }
            }
        }
    }

    @Transactional(readOnly = true)
    private void checkDeleteTroop() {
        List<Player> players = playerRepository.findAll();
        for (Player player : players) {
            if (player.getSupplies().size() < player.getTroops().size()) {
                player.setBalance(player.getSupplies().size() - player.getTroops().size());
            }
        }
    }


    /**
     * Coordina el flujo de resolución de las órdenes de movimiento.
     * El orden de resolución en Diplomacy es estricto: Support -> Convoy -> Movimientos.
     */
    private void resolveMovementPhase(Turn currentTurn, List<Order> allOrders) {
        List<Order> completeOrders = new ArrayList<>(allOrders);
        generateDefaultStayOrders(currentTurn, completeOrders);

        //El mapa de poder de cada tropa
        Map<Long, Integer> troopPower = new HashMap<>();
        for (Order order : completeOrders) {
            troopPower.put(order.getTroop().getId(), 1);
        }
        orderToSupport(completeOrders, troopPower);
        validateConvoys(completeOrders, troopPower);
        orderMove(completeOrders, troopPower);
    }


    @Transactional
    private void generateDefaultStayOrders(Turn currentTurn, List<Order> completeOrders) {
        List<Player> players = playerRepository.findByGameId(currentTurn.getRound().getGame().getId());

        Set<Long> troopsWithOrders = completeOrders.stream().filter(order -> order.getTroop() != null).map(order -> order.getTroop().getId()).collect(Collectors.toSet());

        for (Player player : players) {
            for (Troop troop : player.getTroops()) {
                if (!troopsWithOrders.contains(troop.getId())) {
                    Order defaultStay = new Order();
                    defaultStay.setTroop(troop);
                    defaultStay.setTypeMove(TypeMove.STAY);
                    defaultStay.setTargetZone(troop.getZone());
                    defaultStay.setPlayer(player);
                    defaultStay.setTurn(currentTurn);
                    orderRepository.save(defaultStay);
                    completeOrders.add(defaultStay);
                }
            }
        }
    }


    @Transactional
    private void resolveAdjustmentPhase(List<Order> allOrders) {
        if (allOrders.size() > 1) {
            List<Player> players = playerRepository.findByGameId(allOrders.get(0).getTurn().getRound().getGame().getId());
            boolean MustDestroy = players.stream().anyMatch(player -> player.getBalance() < 0);
            boolean errorNotDestroyOrder = allOrders.stream().anyMatch(order -> order.getTypeMove() == TypeMove.DELETE);
            if (MustDestroy) {
                if (!errorNotDestroyOrder) {
                    throw new NotValidMovementException("Someone did not destroy their extra troops; they should be destroyed.");
                }
            }
            for (Order order : allOrders) {
                if (order.getTypeMove() == TypeMove.CREATE) {
                    createTroopFromOrder(order);
                } else if (order.getTypeMove() == TypeMove.DELETE) {
                    Troop troop = troopRepository.findById(order.getTroop().getId()).orElseThrow(() -> new ResourceNotFoundException("Troop not found."));
                    troopRepository.delete(troop);
                }
            }
            for (Player player : players) {
                player.setBalance(0);
                playerRepository.save(player);
            }
        }
    }

    @Transactional
    private void checkRetreatsAndAdvance(Turn currentTurn) {
        boolean requiresRetreat = troopRepository.findAll().stream().anyMatch(Troop::isNeedsRetreat);
        currentTurn.setActive(false);
        turnRepository.save(currentTurn);
        Turn nextTurn = new Turn();
        nextTurn.setRound(currentTurn.getRound());

        if (requiresRetreat) {
            nextTurn.setTypeTurn(currentTurn.getTypeTurn() == TypeTurn.SPRING_MOVEMENT ? TypeTurn.SPRING_RETREAT : TypeTurn.AUTUMN_RETREAT);
        } else {
            if (currentTurn.getTypeTurn() == TypeTurn.SPRING_MOVEMENT) {
                nextTurn.setTypeTurn(TypeTurn.AUTUMN_MOVEMENT);
            } else {
                prepareAdjustmentTurn(nextTurn, currentTurn.getRound());
            }
        }
        turnRepository.save(nextTurn);
    }

    @Transactional
    private void advanceAfterRetreat(Turn currentTurn) {
        currentTurn.setActive(false);
        turnRepository.save(currentTurn);
        Turn nextTurn = new Turn();
        nextTurn.setRound(currentTurn.getRound());

        if (currentTurn.getTypeTurn() == TypeTurn.SPRING_RETREAT) {
            nextTurn.setTypeTurn(TypeTurn.AUTUMN_MOVEMENT);
            turnRepository.save(nextTurn);
        } else {
            prepareAdjustmentTurn(nextTurn, currentTurn.getRound());
            turnRepository.save(nextTurn);
        }
    }

    @Transactional
    private void prepareAdjustmentTurn(Turn adjustmentTurn, Round currentRound) {
        adjustmentTurn.setTypeTurn(TypeTurn.WINTER_ADJUSTMENT);
        List<Player> players = playerRepository.findByGameId(currentRound.getGame().getId());
        for (Player player : players) {
            int supplies = supplyRepository.countByPlayerId(player.getId());
            int troopsCount = player.getTroops().size();
            player.setBalance(supplies - troopsCount);
            playerRepository.save(player);
        }
    }

    @Transactional
    private void advanceToNextRound(Round currentRound) {
        currentRound.setActive(false);
        currentRound.setDateEnd(LocalDate.now());
        roundService.saveRound(currentRound);

        Round nextRound = new Round();
        nextRound.setGame(currentRound.getGame());
        nextRound.setDateStart(LocalDate.now());
        nextRound.setActive(true);
        nextRound.setYear(currentRound.getYear() + 1);
        roundService.saveRound(nextRound);

        Turn firstTurn = new Turn();
        firstTurn.setRound(nextRound);
        firstTurn.setTypeTurn(TypeTurn.SPRING_MOVEMENT);
        turnRepository.save(firstTurn);
    }

    /**
     * Resuelve las órdenes de apoyo (SUPPORT).
     * Según las reglas de Diplomacy, si una tropa que ofrece apoyo es atacada
     * desde cualquier zona (excepto por la tropa a la que intenta atacar), su apoyo se "corta".
     *
     * @param allOrders Lista completa de órdenes del turno actual.
     * @param troopPower Mapa que acumula la fuerza de ataque/defensa de cada tropa.
     */
    @Transactional
    private void orderToSupport(List<Order> allOrders, Map<Long, Integer> troopPower) {
        //obtenemos órdenes de apoyo
        List<Order> supportOrders = allOrders.stream().filter(o -> o.getTypeMove() == TypeMove.SUPPORT).toList();
        if (supportOrders.isEmpty()) {
            return;
        }
        for (Order supportOrder : supportOrders) {
            Troop supportingTroop = supportOrder.getTroop();
            Zone supportingZone = supportingTroop.getZone();
            //Si son atacadas
            boolean isAttacked = allOrders.stream().anyMatch(o -> o.getTypeMove() == TypeMove.MOVE && o.getTargetZone().getId().equals(supportingZone.getId()) && !o.getTroop().getId().equals(supportOrder.getTargetTroop().getId()));

            if (!isAttacked) {
                Long targetTroopId = supportOrder.getTargetTroop().getId();
                troopPower.put(targetTroopId, troopPower.getOrDefault(targetTroopId, 1) + 1);
                Troop targetTroop = supportOrder.getTargetTroop();
                targetTroop.setSupported(true);
                troopRepository.save(targetTroop);
                supportOrder.setOrderStatus(OrderStatus.SUCCESS);
                orderRepository.save(supportOrder);
            } else {
                //Si no se logro
                supportOrder.setOrderStatus(OrderStatus.FAILED);
            }
        }
    }

    private void orderMove(List<Order> allOrders, Map<Long, Integer> troopPower) {
        Map<Long, List<Order>> conflictsByZone = new HashMap<>();
        for (Order order : allOrders) {
            Long targetZoneId = (order.getTypeMove() == TypeMove.MOVE) ? order.getTargetZone().getId() : order.getTroop().getZone().getId();
            conflictsByZone.computeIfAbsent(targetZoneId, k -> new ArrayList<>()).add(order);
        }

        for (Map.Entry<Long, List<Order>> entry : conflictsByZone.entrySet()) {
            resolveConflictInZone(entry.getValue(), troopPower);
        }
    }

    /**
     * Valida si los movimientos que requieren Convoy (soldados cruzando zonas marítimas)
     * cuentan con un puente naval válido e ininterrumpido.
     *
     * @param completeOrders Lista completa de órdenes del turno actual.
     * @param troopPower Mapa de fuerza utilizado para verificar si las flotas de convoy serán expulsadas.
     */
    @Transactional
    private void validateConvoys(List<Order> completeOrders, Map<Long, Integer> troopPower) {
        List<Order> convoyOrders = completeOrders.stream()
                .filter(o -> o.getTypeMove() == TypeMove.CONVOY)
                .toList();

        List<Order> soldierMoves = completeOrders.stream()
                .filter(o -> o.getTypeMove() == TypeMove.MOVE && o.getTroop() instanceof Soldier)
                .toList();

        for (Order moveOrder : soldierMoves) {
            Troop soldier = moveOrder.getTroop();

            //Crear un metodo especial de
            boolean isAdjacentByLand = mapService.isLimitZone(soldier, moveOrder.getTargetZone().getName());

            if (!isAdjacentByLand) {
                boolean pathExists = findConvoyPath(soldier.getZone(), moveOrder.getTargetZone(), moveOrder, convoyOrders, completeOrders, troopPower);

                if (!pathExists) {
                    moveOrder.setOrderStatus(OrderStatus.FAILED);
                    moveOrder.setTypeMove(TypeMove.STAY);
                    moveOrder.setTargetZone(soldier.getZone());
                }
            }
        }
    }

    /**
     * Traza una ruta válida de convoy entre una zona de inicio y un destino utilizando
     * un algoritmo de Búsqueda en Anchura (BFS - Breadth-First Search).
     * <p>
     * Una ruta es válida si existe una cadena ininterrumpida de flotas (Ships) en el mar
     * que tengan órdenes de convoy coincidentes y que no vayan a ser expulsadas por ataques en este turno.
     *
     * @param startZone Zona costera de origen del soldado.
     * @param endZone Zona costera de destino final.
     * @param moveOrder La orden original de movimiento del soldado.
     * @param convoyOrders Lista de todas las órdenes de convoy activas en el turno.
     * @param completeOrders Lista de todas las órdenes para predecir dislodgements.
     * @param troopPower Mapa con la fuerza de ataque/defensa de cada tropa.
     * @return true si el puente marítimo es válido y seguro, false en caso contrario.
     */
    private boolean findConvoyPath(Zone startZone, Zone endZone, Order moveOrder, List<Order> convoyOrders, List<Order> completeOrders, Map<Long, Integer> troopPower) {

        // Filtramos las ordenes en busca de un convoy valido
        // es valido si:
        // Está ordenado para ayudar a este soldado especificamente
        // Su destino de convoy coincide con el destino final del soldado
        // No va a ser expulsado en este turno tras resolverse los combates
        List<Zone> validSeaZones = convoyOrders.stream()
                .filter(order -> order.getTargetTroop().getId().equals(moveOrder.getTroop().getId()) &&
                        order.getTargetZone().getId().equals(endZone.getId()))
                .filter(c -> !willBeDislodged(c.getTroop(), completeOrders, troopPower))
                .map(c -> c.getTroop().getZone())
                .toList();

        // Si no hay barcos en la zona, no vale la pena seguir
        if (validSeaZones.isEmpty()) return false;

        // Hacemos un FIFO, para trazar la ruta
        Queue<Zone> queue = new LinkedList<>();
        Set<Long> visited = new HashSet<>();

        // Iniciamos a ver en la zona donde esta el soldado inicialmente
        queue.add(startZone);
        visited.add(startZone.getId());

        // Ejecutamos la búsqueda de la ruta
        while (!queue.isEmpty()) {
            Zone current = queue.poll();

            // Si nuestra búsqueda ha logrado tocar la costa de destino, el puente es valido y se hace
            if (current.getId().equals(endZone.getId())) {
                return true;
            }

            // Miramos qué zonas están pegadas a la zona en la que estamos parados
            List<Zone> adjacents = mapService.getAdjacentZones(current.getName());

            for (Zone adj : adjacents) {
                // Intentamos evitar un ciclo infinito ya no volviendo pisar la zona que ya piso
                if (!visited.contains(adj.getId())) {

                    // Un soldado solo puede pisar mar donde haya una Flota
                    boolean isEndZone = adj.getId().equals(endZone.getId());
                    boolean isValidSeaBridge = validSeaZones.stream().anyMatch(z -> z.getId().equals(adj.getId()));

                    if (isEndZone || isValidSeaBridge) {
                        visited.add(adj.getId());
                        queue.add(adj);
                    }
                }
            }
        }

        // Si la cola se vacía y nunca tocamos el destino, significa que el puente estaba incompleto, por ende, no se hace
        return false;
    }

    /**
     * Determina de manera predictiva si una tropa defensora (ej. una Flota de convoy)
     * será expulsada de su zona actual debido a un ataque enemigo superior.
     *
     * @param defender La tropa a evaluar.
     * @param allOrders Lista de órdenes del turno.
     * @param troopPower Mapa de fuerzas de las tropas.
     * @return true si el ataque supera la defensa y no hay empates entre atacantes; false en caso contrario.
     */
    private boolean willBeDislodged(Troop defender, List<Order> allOrders, Map<Long, Integer> troopPower) {
        int defenderPower = troopPower.getOrDefault(defender.getId(), 1);
        int maxAttackPower = 0;
        boolean tie = false;

        for (Order order : allOrders) {
            if (order.getTypeMove() == TypeMove.MOVE && order.getTargetZone().getId().equals(defender.getZone().getId())) {
                int attackPower = troopPower.getOrDefault(order.getTroop().getId(), 1);
                if (attackPower > maxAttackPower) {
                    maxAttackPower = attackPower;
                    tie = false;
                } else if (attackPower == maxAttackPower) {
                    tie = true;
                }
            }
        }
        return !tie && maxAttackPower > defenderPower;
    }

    /**
     * Resuelve los enfrentamientos que ocurren en una zona específica.
     * Evalúa la fuerza del defensor frente a todos los atacantes.
     * Maneja casos de empates (Stand-offs) y desaplazamientos (Dislodgements) según las reglas oficiales.
     *
     * @param ordersForZone Lista de órdenes que convergen en la misma zona objetivo.
     * @param troopPower Mapa con las fuerzas combinadas (incluyendo apoyos) de cada unidad.
     */
    @Transactional
    private void resolveConflictInZone(List<Order> ordersForZone, Map<Long, Integer> troopPower) {
        Order defenderOrder = null;
        List<Order> attackers = new ArrayList<>();

        for (Order order : ordersForZone) {
            if (order.getTypeMove() != TypeMove.MOVE) {
                defenderOrder = order;
            } else {
                attackers.add(order);
            }
        }

        if (attackers.isEmpty()) {
            if (defenderOrder != null) {
                defenderOrder.setOrderStatus(OrderStatus.SUCCESS);
                orderRepository.save(defenderOrder);
            }
            return;
        }

        Order strongestAttacker = null;
        int maxAttackPower = 0;
        boolean tie = false;

        for (Order attacker : attackers) {
            int power = troopPower.getOrDefault(attacker.getTroop().getId(), 1);
            if (power > maxAttackPower) {
                maxAttackPower = power;
                strongestAttacker = attacker;
                tie = false;
            } else if (power == maxAttackPower) {
                tie = true;
            }
            attacker.setOrderStatus(OrderStatus.FAILED);
        }

        if (defenderOrder != null) {
            int defenderPower = troopPower.getOrDefault(defenderOrder.getTroop().getId(), 1);

            if (!tie && maxAttackPower > defenderPower) {
                strongestAttacker.setOrderStatus(OrderStatus.SUCCESS);
                defenderOrder.setOrderStatus(OrderStatus.DISLODGED);

                moveTroopToZone(strongestAttacker.getTroop(), strongestAttacker.getTargetZone());
                expelTroop(defenderOrder.getTroop());
            } else {
                defenderOrder.setOrderStatus(OrderStatus.SUCCESS);
            }
            orderRepository.save(defenderOrder);
        } else {
            if (!tie && strongestAttacker != null) {
                strongestAttacker.setOrderStatus(OrderStatus.SUCCESS);
                moveTroopToZone(strongestAttacker.getTroop(), strongestAttacker.getTargetZone());
            }
        }
        orderRepository.saveAll(attackers);
    }

    @Transactional
    private void moveTroopToZone(Troop troop, Zone targetZone) {
        Zone oldZone = troop.getZone();
        isPortNewZone(oldZone, targetZone);

        if (oldZone != null && oldZone.getTroop() != null && oldZone.getTroop().getId().equals(troop.getId())) {
            oldZone.setTroop(null);
            zoneRepository.saveAndFlush(oldZone);
        }

        troop.setZone(targetZone);
        targetZone.setTroop(troop);

        troopRepository.saveAndFlush(troop);
        zoneRepository.saveAndFlush(targetZone);
    }

    private void isPortNewZone(Zone oldZone, Zone targetZone) {
        //Si ninguno es puerto, esto pasa
        if (isPortZone(oldZone)) {
            oldZone.setPortNC(false);
            oldZone.setPortSC(false);
        }
        //Edicion de la nueva zona si es de puerto
        if (isPortZone(targetZone)) {
            if (isZoneFromNc(oldZone, targetZone)) {
                targetZone.setPortNC(true);
            } else {
                targetZone.setPortSC(true);
            }
        }
    }

    private void expelTroop(Troop troop) {
        Zone currentZone = troop.getZone();
        if (currentZone != null) {
            currentZone.setTroop(null);
            zoneRepository.save(currentZone);
        }

        List<Zone> availableRetreatZones = mapService.availableZones(troop.getId());
        if (availableRetreatZones.isEmpty()) {
            troopRepository.delete(troop);
        } else {
            troop.setNeedsRetreat(true);
            troop.setZone(null);
            troopRepository.save(troop);
        }
    }

    @Transactional
    private void createTroopFromOrder(Order order) {
        Player player = order.getPlayer();
        Zone zone = order.getTargetZone();
        Troop newTroop;
        Integer troopType = order.getBuildTroopType();

        if (troopType != null && troopType == 1) {
            newTroop = new Ship();
            newTroop.setName("Fleet of " + zone.getName());
        } else if (troopType != null && troopType == 2) {
            newTroop = new Soldier();
            newTroop.setName("Army of " + zone.getName());
        } else {
            throw new NotValidMovementException("The type of troop to build is not valid.");
        }

        newTroop.setPlayer(player);
        newTroop.setZone(zone);
        newTroop.setProtect(1);

        troopRepository.save(newTroop);

        zone.setTroop(newTroop);
        zoneRepository.save(zone);

        order.setOrderStatus(OrderStatus.SUCCESS);
        orderRepository.save(order);
    }
}