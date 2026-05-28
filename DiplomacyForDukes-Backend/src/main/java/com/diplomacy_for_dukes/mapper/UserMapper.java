package com.diplomacy_for_dukes.mapper;

import com.diplomacy_for_dukes.dto.entetiesdto.UserDto;
import com.diplomacy_for_dukes.enteties.auth.User;
import com.diplomacy_for_dukes.security.dto.RegisterDto;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {

    UserDto toDto(User user);

    User toEntity(UserDto dto);

    User registerDtoToUser(RegisterDto dto);
}