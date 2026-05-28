package com.diplomacy_for_dukes.enteties.game;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "rounds")
public class Round {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDate dateStart;

    private LocalDate dateEnd;

    private boolean active;

    private int year;

    @JsonIgnore
    @OneToMany(mappedBy = "round", cascade = CascadeType.ALL)
    private List<Turn> turns = new ArrayList<>();

    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "game_id")
    private Game game;

}