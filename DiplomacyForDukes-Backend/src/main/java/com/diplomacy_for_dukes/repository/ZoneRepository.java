package com.diplomacy_for_dukes.repository;

import com.diplomacy_for_dukes.enteties.game.Zone;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ZoneRepository extends JpaRepository<Zone, Long> {

    @Query("SELECT z FROM Zone z WHERE z.name = :zoneName")
    Optional<Zone> findByName(@Param("zoneName") String name);

    Optional<Zone> findByTroopId(@Param("troopId") Long troopId);

    List<Zone> findAllByEmpireId(Long empireId);

}