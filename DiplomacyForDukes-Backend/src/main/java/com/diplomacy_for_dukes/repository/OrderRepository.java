package com.diplomacy_for_dukes.repository;

import com.diplomacy_for_dukes.enteties.game.Order;
import com.diplomacy_for_dukes.enteties.game.enums.TypeMove;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {
    // Obtiene todas las órdenes de un turno para el cálculo simultáneo
    List<Order> findByTurnId(Long turnId);

    // Verifica si una tropa ya tiene una orden en un turno específico
    Optional<Order> findByTurnIdAndTroopId(Long turnId, Long troopId);

    // Cuenta cuántas órdenes de un tipo específico ha hecho un jugador en un turno
    long countByTurnIdAndPlayerIdAndTypeMove(Long turnId, Long playerId, TypeMove typeMove);

    boolean existsByTurnIdAndTroopId(Long turnId, Long troopId);
}
