package com.diplomacy_for_dukes.mapper;

import com.diplomacy_for_dukes.dto.entetiesdto.TurnDto;
import com.diplomacy_for_dukes.enteties.game.Turn;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface TurnMapper {

    TurnDto toDto(Turn turn);

    Turn toEntity(TurnDto turnDto);
}
