package com.diplomacy_for_dukes.repository;

import com.diplomacy_for_dukes.enteties.game.Empire;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@EnableJpaRepositories
public interface EmpireRepository extends JpaRepository<Empire, Long> {

    Optional<Empire> findById(Long id);

    Optional<Empire> findByName(String name);

    @Query("SELECT e FROM Empire e WHERE e.id NOT IN " +
            "(SELECT p.empire.id FROM Player p WHERE p.game.id = :gameId)")
    List<Empire> findAvailableEmpires(@Param("gameId") Long gameId);

    Optional<Empire> findByPlayerId(Long playerId);

}
