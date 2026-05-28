package com.diplomacy_for_dukes.repository;

import com.diplomacy_for_dukes.enteties.game.Game;
import com.diplomacy_for_dukes.enteties.game.Turn;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TurnRepository extends JpaRepository<Turn, Long> {

    // Busca el último turno generado para un juego específico
    Optional<Turn> findTopByRound_Game_IdOrderByIdDesc(Long gameId);

    @Query("SELECT t from Turn t \n" +
            "JOIN Round r on t.round.id = r.id\n" +
            "where r.id = :roundId\n" +
            "order by t.id DESC LIMIT 1")
    Optional<Turn> getTheLastTurn(@Param("roundId") Long roundId);

    List<Turn> findByRound_Game_Id(Long gameId);

   @Query("SELECT g FROM Turn t\n" +
           "join Round r on r.id = t.round.id\n" +
           "join Game g on g.id = r.game.id\n" +
           "where t.id = :turnId")
   Optional<Game> getGameByTurnId(Long turnId);

}