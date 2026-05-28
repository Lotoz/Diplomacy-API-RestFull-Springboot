package com.diplomacy_for_dukes.services.impl.checker;

import com.diplomacy_for_dukes.enteties.game.Player;
import com.diplomacy_for_dukes.enteties.game.Turn;
import com.diplomacy_for_dukes.enteties.game.Zone;
import com.diplomacy_for_dukes.enteties.game.enums.TypeTurn;
import com.diplomacy_for_dukes.enteties.game.troops.Ship;
import com.diplomacy_for_dukes.enteties.game.troops.Soldier;
import com.diplomacy_for_dukes.enteties.game.troops.Troop;
import lombok.RequiredArgsConstructor;

import static com.diplomacy_for_dukes.enteties.game.enums.TypeZone.LAND;
import static com.diplomacy_for_dukes.enteties.game.enums.TypeZone.SEA;


@RequiredArgsConstructor
public class  Checker {

    public static boolean isNotTheOwner(Player player, Troop troop) {
        return player.getTroops().stream().noneMatch(t -> t.getId().equals(troop.getId()));
    }


    public static boolean isZoneFromNc(Zone zone, Zone targetZone) {
        String adjecentNC = targetZone.getAdjacentNC();
        for (String adjecent : adjecentNC.split(",")) {
            adjecent = adjecent.trim();
            if (adjecent.equalsIgnoreCase(zone.getName())) {
                // Si coincide, viene del norte
                return true;
            }
        }
        //Si no, del sur
        return false;
    }

    public  static boolean isValidZoneForTroop(Zone targetZone, Troop troop) {
        if (targetZone.getType().equals(SEA)){
            return (troop instanceof Ship);
        } else if (targetZone.getType().equals(LAND)) {
            return troop instanceof Soldier;
        }
        return true; //Siempre sera costa y costa es valido para ambos
    }

    public static boolean isFreeZone(Zone zone){
        return zone.getTroop() == null;
    }

    public static boolean isPortZone(Zone zone) {
        return zone.getPortNC() != null && zone.getPortSC() != null;
    }

    public static boolean isWinter(Turn turn) {
        return turn.getTypeTurn() == TypeTurn.WINTER_ADJUSTMENT;
    }
}
