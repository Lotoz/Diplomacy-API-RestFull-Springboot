package com.diplomacy_for_dukes.enteties.game;

import com.diplomacy_for_dukes.enteties.game.enums.TypeZone;
import com.diplomacy_for_dukes.enteties.game.troops.Troop;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "zones")
public class Zone {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private TypeZone type;

    private String zonesAdjacent;

    private String adjacentNC; // North Coast
    private String adjacentSC; // South Coast

    private String availablePorts;

    private Boolean portNC; //Los que no tengan estos puertos, deben tenerlo nulo

    private Boolean portSC; //Los que no tengan estos puertos, deben tenerlo nulo


    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "empire_id")
    private Empire empire;

    @JsonIgnore
    @OneToOne
    @JoinColumn(name = "supply_id")
    private Supply supply;

    @JsonIgnore
    @OneToOne
    @JoinColumn(name = "troop_id")
    private Troop troop;



//    @Override
//    public boolean isZoneFromSC(Zone zone) {
//        return false;
//    }

}