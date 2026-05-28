package com.diplomacy_for_dukes.services.interfaces;

import com.diplomacy_for_dukes.dto.results.PlayerDashboardDto;
import com.diplomacy_for_dukes.enteties.game.Order;
import com.diplomacy_for_dukes.enteties.game.Supply;
import com.diplomacy_for_dukes.enteties.game.troops.Troop;

import java.util.List;
import java.util.Map;

public interface IPlayerService {

    void deletePlayer(String username);

    List<Order> allOrders(String username);

    List<Troop> allTroops(String username);

    List<Supply> allSupplies(String username);

    Map<Long, Boolean> troopWithOrder(String username);

    PlayerDashboardDto getPlayerDashboard(String username);
    Troop updateTroopName(String username, Long troopId, String newName);
}
