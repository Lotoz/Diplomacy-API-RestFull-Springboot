package com.diplomacy_for_dukes.repository;

import com.diplomacy_for_dukes.enteties.game.Player;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PlayerRepository extends JpaRepository<Player, Long> {

    // Trae todos los jugadores de una partida
    List<Player> findAllByGameId(Long gameId);

    // Encuentra la instancia de juego de un usuario específico
    Optional<Player> findByUserIdAndGameId(Long userId, Long gameId);

    boolean existsByNameAndGameId(String username, Long gameId);

    Optional<Player> findByName(String name);

    // Obtiene la lista de jugadores de una partida para verificar ganadores
    List<Player> findByGameId(Long gameId);

    @Query("SELECT p from Player p where p.game.id = :gameId and p.empire.id = :empireId")
    Optional<Player> existsEmpireIdInThisGame(@Param("gameId")Long gameId,@Param("empireId") Long empireId);
}