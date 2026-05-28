package com.diplomacy_for_dukes.services.interfaces;

public interface ITurnService {

    //Order de moverse
    void submitOrderMove(String username, Long troopId, String targetZoneName);

    //Order de supporrt
    void submitOrderSupport(String username, Long troopToSupportId, Long supportingTroopId);

    //Order de convoy
    void submitOrderConvoy(String username, Long shipTroopId, Long soldierTroopId, String targetZoneName);

    //Order de estar ahi
    void submitStayOrder(String username, Long troopId, String targetZoneName);

    //Order de crear
    void submitCreateOrder(String username, String zoneName, Integer troopType);

    //Order de destruir
    void submitDeleteOrder(String username, Long troopId);

    void clearPreviousOrderIfExists(String username, Long troopId);
}