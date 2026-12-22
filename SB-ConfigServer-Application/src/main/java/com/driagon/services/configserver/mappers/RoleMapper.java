package com.driagon.services.configserver.mappers;

import com.driagon.services.configserver.dto.requests.CreateRoleRequest;
import com.driagon.services.configserver.dto.responses.RoleResponse;
import com.driagon.services.configserver.entities.Role;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;

@Mapper(componentModel = "spring")
public interface RoleMapper {

    @Mappings({
            @Mapping(target = "name", source = "roleName"),
            @Mapping(target = "description", source = "description"),
            @Mapping(target = "createdAt", ignore = true),
            @Mapping(target = "updatedAt", ignore = true),
            @Mapping(target = "active", ignore = true)
    })
    Role mapToEntity(CreateRoleRequest request);

    @Mappings({
            @Mapping(target = "roleName", source = "name"),
            @Mapping(target = "description", source = "description"),
            @Mapping(target = "createdAt", source = "createdAt"),
            @Mapping(target = "updatedAt", source = "updatedAt"),
            @Mapping(target = "status", expression = "java(com.driagon.services.configserver.constants.RoleStatus.fromValue(saved.isActive() ? 1 : 0).name())")
    })
    RoleResponse mapToResponse(Role saved);
}
