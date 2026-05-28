package com.diplomacy_for_dukes.mapper;

import com.diplomacy_for_dukes.dto.entetiesdto.TroopDto;
import com.diplomacy_for_dukes.enteties.game.troops.Troop;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface TroopMapper {

    TroopDto toDto(Troop troop);

}
