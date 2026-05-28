package com.diplomacy_for_dukes.services.interfaces;

import com.diplomacy_for_dukes.dto.requests.WaitingGameResponseDto;
import com.diplomacy_for_dukes.enteties.game.Empire;
import com.diplomacy_for_dukes.enteties.game.Game;
import com.diplomacy_for_dukes.enteties.game.Player;

import java.util.List;

public interface IHomeService {

    // Crea una nueva instancia de juego
    Game createNewGame();

    // Un usuario se une a la partida y se crea su entidad "Player"
    Player joinGame(Long gameId, String username);

    List<Empire> getAvailableEmpires(Long gameId);

    // El jugador elige su imperio. Si juegan en equipo, varios pueden elegir el mismo
    Player assignEmpire(String username, Long empireId, String election);

    // Inicia formalmente el juego en la "Primavera del Año 1"
    void startMatch(Long gameId);

    //Muestra el estado actual para iniciar la ronda
    WaitingGameResponseDto watingForNextMatch(Long gameId);

    // Obtiene todos los jugadores activos en una partida
    List<Player> getPlayersInGame(Long gameId);
}
