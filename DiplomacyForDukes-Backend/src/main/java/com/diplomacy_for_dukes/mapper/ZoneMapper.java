package com.diplomacy_for_dukes.mapper;

import com.diplomacy_for_dukes.dto.entetiesdto.ZoneDto;
import com.diplomacy_for_dukes.enteties.game.Zone;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ZoneMapper {

    ZoneDto toDto (Zone zone);

    Zone toEntity (ZoneDto zoneDto);
}
