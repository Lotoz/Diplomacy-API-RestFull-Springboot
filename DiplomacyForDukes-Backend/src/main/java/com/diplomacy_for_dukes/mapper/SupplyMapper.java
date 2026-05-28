package com.diplomacy_for_dukes.mapper;

import com.diplomacy_for_dukes.dto.entetiesdto.SupplyDto;
import com.diplomacy_for_dukes.enteties.game.Supply;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface SupplyMapper {

    SupplyDto toDto (Supply supply);
    Supply toEntity (SupplyDto supplyDto);
}
