package com.taskflow.mapper;

import com.taskflow.domain.entity.User;
import com.taskflow.dto.response.UserResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

// MapStruct: gera código de mapeamento em tempo de compilação (zero reflection)
// @Mapper(componentModel = "spring"): torna o mapper um bean Spring
@Mapper(componentModel = "spring")
public interface UserMapper {

    // @Mapping: quando nome do campo difere entre entidade e DTO
    @Mapping(source = "role", target = "role", qualifiedByName = "roleToString")
    UserResponse toResponse(User user);

    List<UserResponse> toResponseList(List<User> users);

    @org.mapstruct.Named("roleToString")
    default String roleToString(com.taskflow.domain.enums.Role role) {
        return role != null ? role.name() : null;
    }
}
