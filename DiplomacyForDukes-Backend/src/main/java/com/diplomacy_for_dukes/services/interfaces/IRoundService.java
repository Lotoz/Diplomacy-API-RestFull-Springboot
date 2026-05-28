package com.diplomacy_for_dukes.services.interfaces;

import com.diplomacy_for_dukes.enteties.game.Order;
import com.diplomacy_for_dukes.enteties.game.Round;

import java.util.List;

public interface IRoundService {

    //Devuelve la ronda actual, diciendo su tipo y todo
    Round getRound(Long gameId);

    Round saveRound(Round round);

    //Devuelve las orders a realizar en esta ronda de todos los jugadores
    List<Order> allOrders(Long roundId);


}
