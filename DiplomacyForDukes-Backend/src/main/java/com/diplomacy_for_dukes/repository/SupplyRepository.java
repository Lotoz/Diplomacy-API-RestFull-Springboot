package com.diplomacy_for_dukes.repository;

import com.diplomacy_for_dukes.enteties.game.Supply;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SupplyRepository extends JpaRepository<Supply, Long> {

    List<Supply> findByPlayer_Game_Id(Long gameId);

    // Cuenta los centros de suministro de un jugador para evaluar la victoria (18 centros)
    int countByPlayerId(Long playerId);

    List<Supply> findByPlayer_Id(Long playerId);

    Optional<Supply> findByZoneId(Long zoneId);
}