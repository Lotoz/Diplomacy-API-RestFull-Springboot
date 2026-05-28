package com.diplomacy_for_dukes.mapper;

import com.diplomacy_for_dukes.dto.entetiesdto.EmpireDto;
import com.diplomacy_for_dukes.enteties.game.Empire;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface EmpireMapper {

    EmpireDto toDto (Empire empire);
    Empire toEntity (EmpireDto empireDto);

    List<EmpireDto> toDtoList (List<Empire> empires);
}
