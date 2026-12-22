package com.driagon.services.configserver.services.impl;

import com.driagon.services.configserver.dto.requests.CreateRoleRequest;
import com.driagon.services.configserver.dto.responses.RoleResponse;
import com.driagon.services.configserver.entities.Role;
import com.driagon.services.configserver.mappers.RoleMapper;
import com.driagon.services.configserver.repositories.IRoleRepository;
import com.driagon.services.configserver.services.IRoleService;
import com.driagon.services.logging.annotations.Loggable;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RoleServiceImpl implements IRoleService {

    private final RoleMapper roleMapper;

    private final IRoleRepository roleRepository;

    @Override
    @Loggable
    public RoleResponse createRole(CreateRoleRequest request) {
        Role role = roleMapper.mapToEntity(request);
        Role saved = this.roleRepository.save(role);
        return roleMapper.mapToResponse(saved);
    }
}