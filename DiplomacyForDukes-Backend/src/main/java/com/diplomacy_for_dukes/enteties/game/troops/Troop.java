package com.diplomacy_for_dukes.enteties.game.troops;

import com.diplomacy_for_dukes.enteties.game.Player; // Importamos Player
import com.diplomacy_for_dukes.enteties.game.Zone;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name="troop_type")
public abstract class Troop {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    protected String name;

    protected boolean supported;

    protected int protect;

    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "player_id")
    private Player player;

    @JsonIgnore
    @OneToOne(mappedBy = "troop")
    private Zone zone;

    private boolean needsRetreat;
}