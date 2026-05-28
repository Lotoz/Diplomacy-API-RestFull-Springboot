package com.diplomacy_for_dukes.services.impl;

import com.diplomacy_for_dukes.dto.requests.WaitingGameResponseDto;
import com.diplomacy_for_dukes.enteties.game.*;
import com.diplomacy_for_dukes.enteties.game.enums.TypeTurn;
import com.diplomacy_for_dukes.enteties.game.troops.Ship;
import com.diplomacy_for_dukes.enteties.game.troops.Soldier;
import com.diplomacy_for_dukes.exception.*;
import com.diplomacy_for_dukes.repository.*;
import com.diplomacy_for_dukes.services.interfaces.IHomeService;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class HomeServiceImpl implements IHomeService {

    private final GameRepository gameRepository;
    private final PlayerRepository playerRepository;
    private final UserRepository userRepository;
    private final EmpireRepository empireRepository;
    private final RoundRepository roundRepository;
    private final ZoneRepository zoneRepository;
    private final SupplyRepository supplyRepository;
    private final TurnRepository turnRepository;
    private final TroopRepository troopRepository;
    //Para los puertos en rusia
    private boolean portNC;

    // -----------------------------
    //  METODOS PUBLICOS
    // -----------------------------

    @Override
    @Transactional
    public Game createNewGame() {
        Game game = new Game();
        game.setDateInitial(LocalDate.now());
        gameRepository.save(game);
        return game;
    }

    @Override
    @Transactional
    public Player joinGame(Long gameId, String username) {
        Game game = gameRepository.findById(gameId)
                .orElseThrow(() -> new ResourceNotFoundException("The game with the id " + gameId + " does not exist"));

        if (!game.getRounds().isEmpty()) {
            throw new GameAlreadyStartedException("La partida ya ha comenzado. No puedes unirte.");
        }

        if (playerRepository.existsByNameAndGameId(username,gameId)) {
            throw new ExistsTheElementException("Player with username: " + username + " already exists in this game");
        }
        if (game.getPlayers().size() >= 7) {
            throw new GameFullException("La partida ya tiene el máximo de 7 jugadores.");
        }

        Player player = new Player();
        player.setUser(userRepository.findByUsername(username).orElseThrow(() -> new ResourceNotFoundException("The user not found with username " + username)));
        player.setGame(game);
        player.setName(username);
        playerRepository.save(player);
        return player;
    }

    @Override
    @Transactional
    public List<Empire> getAvailableEmpires(Long gameId) {
        if(gameRepository.existsById(gameId)) {
            List<Empire> allEmpires = empireRepository.findAll();
            List<Player> allPlayersInTheGame = playerRepository.findAllByGameId(gameId);

            Set<Long> selectedEmpires = allPlayersInTheGame.stream()
                    .filter(player -> player.getEmpire() != null)
                    .map(player -> player.getEmpire().getId())
                    .collect(Collectors.toSet());

            return allEmpires.stream()
                    .filter(empire -> !selectedEmpires.contains(empire.getId()))
                    .collect(Collectors.toList());
        }
        return Collections.emptyList();
    }

    @Override
    @Transactional
    public Player assignEmpire(String username, Long empireId, String election) {
        Player player = playerRepository.findByName(username).orElseThrow(() -> new ResourceNotFoundException("The player:  " + username + " does not exist"));
        if (playerRepository.existsEmpireIdInThisGame(player.getGame().getId(), empireId).isPresent()) {
            throw new DBFailedMethodException("Este imperio ya es de un jugador");
        }
        Empire empire = empireRepository.findById(empireId).orElseThrow(() -> new ResourceNotFoundException("The empire with the id " + empireId + " does not exist"));

        if (empire.getName().equals("Russian Empire")){
            if (election == null || election.isBlank()) {
                throw new ResourceNotFoundException("The election is required.");
            }
            if (election.equals("NC")){
                portNC = true;
            }else if (election.equals("SC")){
                portNC = false;
            } else {
                throw new ResourceNotFoundException("The election is not valid.");
            }
        }
        player.setEmpire(empire);
        empire.setPlayer(player);

        empireRepository.save(empire);
        playerRepository.save(player);
        return player;
    }


    @Override
    @Transactional
    public void startMatch(Long gameId) {
        Game game = gameRepository.findById(gameId)
                .orElseThrow(() -> new ResourceNotFoundException("The game with the id " + gameId + " does not exist"));
        if (roundRepository.findAll().isEmpty() && getPlayersInGame(gameId).size() >= 2){
            Round round = new Round();
            round.setGame(game);
            round.setDateStart(LocalDate.now());
            round.setActive(true);
            round.setYear(1901);
            roundRepository.save(round);

            Turn firstTurn = new Turn();
            firstTurn.setRound(round);
            firstTurn.setTypeTurn(TypeTurn.SPRING_MOVEMENT);
            turnRepository.save(firstTurn);

            createSupplies(gameId); //Creamos los suministros automaticos
            createTroopsInSupplys(gameId);


        } else{
            throw new GameAlreadyStartedException("The game with the id " + gameId + " is already started or dont have 2 players minimun for start.");
        }

    }


    @Override
    @Transactional(readOnly = true)
    public WaitingGameResponseDto watingForNextMatch(Long gameId) {
        Game game = gameRepository.findById(gameId)
                .orElseThrow(() -> new ResourceNotFoundException("El juego no existe"));
        List<Player> currentPlayers = playerRepository.findAllByGameId(gameId);
        int playerCount = currentPlayers.size();

        boolean canStart = playerCount >= 2 && playerCount <= 7;
        String status = game.getRounds().isEmpty() ?  "Waiting game." : "The game started.";
        return new WaitingGameResponseDto(status, playerCount, canStart);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Player> getPlayersInGame(Long gameId) {
        List<Player> players = playerRepository.findAllByGameId(gameId);
        if (players.isEmpty()) {
            throw new DBFailedMethodException("The game with the id " + gameId + " not have any players");
        }
        return players;
    }

    // -----------------------------
    //      METODOS PRIVADOS
    // -----------------------------


    private void createSupplies(Long gameId) {
        List<Player> players = playerRepository.findAllByGameId(gameId);
        //Primero ponemos los suministros por imperio de jugador
        players.forEach(player -> {
            Empire empire = player.getEmpire(); //Imperio del jugador
            List<Zone> zones = empire.getZones(); //Zonas del imperio
            List<Supply> supplies = new ArrayList<>();
            for (Zone zone : zones) {
                Supply supply = supplyRepository.findByZoneId(zone.getId()).orElse(null); //En caso de no encontrar un suministro en esa zona es nulo
                if (supply != null) {
                    supply.setPlayer(player); //El suministro ahora es del player
                    supplies.add(supply); //Para luego, agregarlo al jugador
                    supplyRepository.save(supply);
                }
            }
            player.setSupplies(supplies); //Le agregamos los suministros y se guarda
            playerRepository.save(player);
        });
    }


    @Transactional
    private void createTroopsInSupplys(Long gameId) {
        //Todos los jugadores de la partida
        List<Player> players = playerRepository.findAllByGameId(gameId);
        for (Player player : players) {
            List<Supply> supplies = player.getSupplies();
            for (Supply supply : supplies) {
                Zone zone = supply.getZone();
                if (existsIn(zone.getName())) {
                    Ship newShip = new Ship();
                    newShip.setPlayer(player);
                    newShip.setZone(zone);
                    newShip.setName("Fleet of " + zone.getName());
                    troopRepository.save(newShip);
                    if (zone.getName().equals("StP")){
                        if (portNC){
                            zone.setPortNC(true);
                        } else{
                            zone.setPortSC(true);
                        }
                    }
                    zone.setTroop(newShip);
                    zoneRepository.save(zone);
                } else {
                    Soldier newSoldier = new Soldier();
                    newSoldier.setPlayer(player);
                    newSoldier.setZone(zone);
                    newSoldier.setName("Army of " + zone.getName());
                    troopRepository.save(newSoldier);
                    zone.setTroop(newSoldier);
                    zoneRepository.save(zone);
                }
            }
        }
    }

    private boolean existsIn(String name){
        // Solo se van a crear ships en los siguientes suministros de capital
        String[] coasts = {"Bre", "Nap", "Tri","Lon", "Kie", "StP", "Sev", "Ank"};
        for (String coast : coasts) {
            if (name.equalsIgnoreCase(coast)) {
                return true;
            }
        }
        return false;
    }

}