package com.diplomacy_for_dukes.enteties.game;

import com.diplomacy_for_dukes.enteties.game.enums.OrderStatus;
import com.diplomacy_for_dukes.enteties.game.enums.TypeMove;
import com.diplomacy_for_dukes.enteties.game.troops.Troop;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private TypeMove typeMove;

    @Enumerated(EnumType.STRING)
    private OrderStatus orderStatus =  OrderStatus.PENDING;

    private Integer buildTroopType;

    @ManyToOne
    @JoinColumn(name = "turn_id")
    private Turn turn;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "player_id", nullable = false)
    private Player player;

    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "troop_id")
    private Troop troop;

    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "target_zone_id")
    private Zone targetZone;

    @ManyToOne
    @JoinColumn(name = "target_troop_id")
    private Troop targetTroop;
}