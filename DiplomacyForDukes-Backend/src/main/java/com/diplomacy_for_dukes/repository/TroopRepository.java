package com.diplomacy_for_dukes.repository;

import com.diplomacy_for_dukes.enteties.game.troops.Troop;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


import java.util.List;

@Repository
public interface TroopRepository extends JpaRepository<Troop, Long> {

    List<Troop> findByPlayerId(Long playerId);

    int countByPlayerId(Long playerId);


    // Obtiene todas las tropas de todos los jugadores en una partida específica
    List<Troop> findByPlayer_Game_Id(Long gameId);



    List<Troop> findAllByPlayer_Id(Long playerId);
}