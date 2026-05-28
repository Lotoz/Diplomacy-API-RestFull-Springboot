package com.diplomacy_for_dukes.enteties.game.troops;


import jakarta.persistence.*;
import lombok.*;

@Entity
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@DiscriminatorValue("SOLDIER")
public class Soldier extends Troop {


    private boolean transported;

}
