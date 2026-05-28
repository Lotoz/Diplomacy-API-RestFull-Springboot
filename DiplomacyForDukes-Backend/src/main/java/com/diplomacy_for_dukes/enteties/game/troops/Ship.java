package com.diplomacy_for_dukes.enteties.game.troops;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@DiscriminatorValue("SHIP")
public class Ship extends Troop {

   @OneToOne(fetch = FetchType.LAZY)
   @JoinColumn(name="transported_soldier_id")
   private Soldier transportedSoldier;


   public boolean isFull(){
       return transportedSoldier != null;
   }
}
