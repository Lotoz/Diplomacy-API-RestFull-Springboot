package com.diplomacy_for_dukes.mapper;

import com.diplomacy_for_dukes.dto.entetiesdto.GameDto;
import com.diplomacy_for_dukes.enteties.game.Game;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface GameMapper {

    GameDto toDto(Game game);

    Game toEntity(GameDto gameDto);
}
