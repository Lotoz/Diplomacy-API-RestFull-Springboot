package com.diplomacy_for_dukes.services.impl;

import com.diplomacy_for_dukes.enteties.game.Zone;
import com.diplomacy_for_dukes.enteties.game.troops.Ship;
import com.diplomacy_for_dukes.enteties.game.troops.Troop;
import com.diplomacy_for_dukes.exception.ResourceNotFoundException;
import com.diplomacy_for_dukes.repository.TroopRepository;
import com.diplomacy_for_dukes.repository.ZoneRepository;
import com.diplomacy_for_dukes.services.interfaces.IMapService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

import static com.diplomacy_for_dukes.services.impl.checker.Checker.*;

@Service
@RequiredArgsConstructor
public class MapServiceImpl implements IMapService {

    private final ZoneRepository zoneRepository;
    private final TroopRepository troopRepository;

    @Override
    @Transactional(readOnly = true)
    public List<Zone> getAdjacentZones(String zoneName) {
        Zone zone = zoneRepository.findByName(zoneName).orElseThrow(() -> new ResourceNotFoundException("Zone does not exist"));
        String[] zonesArr = zone.getZonesAdjacent().split(",");

        List<Zone> adjacentZones = new ArrayList<>();
        for (String adjacentName : zonesArr) {
            zoneRepository.findByName(adjacentName.trim()).ifPresent(adjacentZones::add);
        }
        return adjacentZones;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isLimitZone(Troop troop, String targetZoneName) {
        Zone sourceZone = troop.getZone();
        Zone targetZone = zoneRepository.findByName(targetZoneName).orElseThrow(() -> new ResourceNotFoundException("Zone does not exist"));

        String allAdjacent = getAllAdjacentZones(sourceZone, troop);

        if (allAdjacent == null || allAdjacent.isEmpty()) return false;

        String[] adjacent = allAdjacent.split(",");
        for (String adjacentName : adjacent) {
            if (adjacentName.trim().equalsIgnoreCase(targetZone.getName())) {
                return true;
            }
        }
        return false;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Zone> availableZones(Long troopId) {
        Troop troop = troopRepository.findById(troopId).orElseThrow(() -> new ResourceNotFoundException("Error finding troop"));
        Zone zone = troop.getZone();

        String[] zonesArr = getAllAdjacentZones(zone, troop).split(",");
        List<Zone> availableZones = new ArrayList<>();

        for (String zoneName : zonesArr) {
            if (zoneName.trim().isEmpty()) continue;
            Zone zoneAvailable = zoneRepository.findByName(zoneName.trim()).orElseThrow(() -> new ResourceNotFoundException("Zone does not exist"));

            if (isValidZoneForTroop(zoneAvailable, troop) && isFreeZone(zoneAvailable)) {
                availableZones.add(zoneAvailable);
            }
        }
        return availableZones;
    }

    private String getAllAdjacentZones(Zone zone, Troop troop) {
        String allAdjacents = ""; // Inicia vacio, porque si es una zona de puerto, sus unicas entradas son las de puerto
        if (troop instanceof Ship) { // Si es flota evaluamos
            if (isPortZone(zone)) {  // Es un puerto
                if (zone.getPortNC()) { // Esta en el norte
                    allAdjacents += "," + zone.getAdjacentNC();
                }
                if (zone.getPortSC()) { // Esta en el sur
                    allAdjacents += "," + zone.getAdjacentSC();
                }
            } else { // No es un puerto, entonces muestra todas
                allAdjacents = zone.getZonesAdjacent();
            }
        } else { // No es una flota, es un soldado
            allAdjacents = zone.getZonesAdjacent();
        }
        return allAdjacents;
    }
}