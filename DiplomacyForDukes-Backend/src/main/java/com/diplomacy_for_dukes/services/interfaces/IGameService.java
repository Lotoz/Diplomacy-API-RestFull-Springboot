package com.diplomacy_for_dukes.services.interfaces;

import com.diplomacy_for_dukes.enteties.game.Game;
import com.diplomacy_for_dukes.enteties.game.Player;
import com.diplomacy_for_dukes.enteties.game.Turn;

import java.util.List;

public interface IGameService {

    Game getGame(Long gameId);

    List<Game> getAllGames();

    //Resetear las orderes de todo los jugadores de esa partida
    public void resetOrders(Long gameId);
    //Ver si se desea deshacer una ronda de elecciones entera


    public Player resolveTurn(Long turnId);

    Turn getTurn(Long roundId);

    //Devuelve al jugador ganador
    //Revisar si asi o privado
    public Player winner(Long gameId );

    //Da las opciones de empate
    public void tie(Long gameId);

    String tieBreakerOrTie(Long gameId, boolean tieBreaker);

}
