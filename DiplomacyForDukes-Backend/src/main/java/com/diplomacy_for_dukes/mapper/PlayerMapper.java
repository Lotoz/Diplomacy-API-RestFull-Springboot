package com.diplomacy_for_dukes.mapper;

import com.diplomacy_for_dukes.dto.entetiesdto.PlayerDto;
import com.diplomacy_for_dukes.enteties.game.Player;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface PlayerMapper {

    PlayerDto toDto(Player player);
    Player toEntity(PlayerDto playerDto);
}
