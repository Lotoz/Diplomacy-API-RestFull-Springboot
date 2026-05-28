package com.diplomacy_for_dukes.services.impl;

import com.diplomacy_for_dukes.enteties.game.Order;
import com.diplomacy_for_dukes.enteties.game.Round;
import com.diplomacy_for_dukes.enteties.game.Turn;
import com.diplomacy_for_dukes.exception.ResourceNotFoundException;
import com.diplomacy_for_dukes.repository.OrderRepository;
import com.diplomacy_for_dukes.repository.RoundRepository;
import com.diplomacy_for_dukes.repository.TurnRepository;
import com.diplomacy_for_dukes.services.interfaces.IRoundService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RoundService implements IRoundService {

    private final RoundRepository roundRepository;
    private final OrderRepository orderRepository;
    private final TurnRepository turnRepository;

    // -----------------------------
    //  METODOS PUBLICOS
    // -----------------------------

    @Override
    @Transactional(readOnly = true)
    public Round getRound(Long gameId) {
        return roundRepository.getLastRoundFindByGameId(gameId).orElseThrow(()-> new ResourceNotFoundException("Round with id " + gameId + " not found"));
    }

    @Override
    @Transactional
    public Round saveRound(Round round) {
        return roundRepository.save(round);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Order> allOrders(Long roundId) {

        List<Turn> turns = turnRepository.findByRound_Game_Id(roundId);
        if(turns.isEmpty()){
            throw new ResourceNotFoundException("Turns with round id:  " + roundId + " not found");
        }
        List<Order> orders = new ArrayList<>();
        for(Turn turn : turns){
            List<Order> ordersTurn = orderRepository.findByTurnId(turn.getId());
            if(ordersTurn.isEmpty()){
                throw new ResourceNotFoundException("Order with id " + turn.getId() + " not found");
            }
            orders.addAll(ordersTurn);
        }

        return orders;
    }


}
