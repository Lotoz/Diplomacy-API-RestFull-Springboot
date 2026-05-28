package com.diplomacy_for_dukes.mapper;

import com.diplomacy_for_dukes.dto.entetiesdto.RoundDto;
import com.diplomacy_for_dukes.enteties.game.Round;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface RoundMapper {


    RoundDto toDto (Round round);

    Round toEntity(RoundDto roundDto);
}
