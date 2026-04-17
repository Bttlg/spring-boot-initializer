package com.hades.whitelabel.mapper.user;

import com.hades.whitelabel.dto.request.UserCreateRequest;
import com.hades.whitelabel.dto.user.UserDto;
import com.hades.whitelabel.model.user.User;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface UserMapper {
    User toUser(UserCreateRequest userCreateRequest);

    UserDto toUserDto(User user);

    List<UserDto> toUserDtoList(List<User> userList);
}
