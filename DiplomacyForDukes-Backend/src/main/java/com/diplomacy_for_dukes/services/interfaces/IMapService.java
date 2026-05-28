package com.diplomacy_for_dukes.services.interfaces;


import com.diplomacy_for_dukes.enteties.game.troops.Troop;
import com.diplomacy_for_dukes.enteties.game.Zone;

import java.util.List;


public interface IMapService {

    //Obtener zonas adyacentes con del array
    List<Zone> getAdjacentZones(String zoneName);

    // Valida si una tropa puede moverse a esa zona
    boolean isLimitZone(Troop troop, String targetZoneName);

    //Dice las zonas disponibles alrededor de la tropa
    List<Zone> availableZones(Long troopId);

}