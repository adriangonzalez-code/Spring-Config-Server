package com.driagon.services.configserver.services;

import com.driagon.services.configserver.dto.requests.CreateRoleRequest;
import com.driagon.services.configserver.dto.responses.RoleResponse;

public interface IRoleService {

    RoleResponse createRole(CreateRoleRequest request);
}