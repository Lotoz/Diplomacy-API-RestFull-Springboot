package com.diplomacy_for_dukes.repository;


import com.diplomacy_for_dukes.enteties.game.Round;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RoundRepository extends JpaRepository<Round, Long> {

    Optional<Round> findById(Long id);

    Optional<Round> findByGameId(Long gameId);

    @Query("SELECT r from Round r\n" +
            "where r.game.id = :gameId\n" +
            "order by r.id DESC LIMIT 1")
    Optional<Round> getLastRoundFindByGameId(@Param("gameId")Long gameId);
}
