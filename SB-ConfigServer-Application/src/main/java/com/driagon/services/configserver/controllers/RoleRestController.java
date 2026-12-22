package com.driagon.services.configserver.controllers;

import com.driagon.services.configserver.dto.requests.CreateRoleRequest;
import com.driagon.services.configserver.dto.responses.RoleResponse;
import com.driagon.services.configserver.services.IRoleService;
import com.driagon.services.logging.annotations.Loggable;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/roles")
@RequiredArgsConstructor
@Validated
public class RoleRestController {

    private final IRoleService roleService;

    @PostMapping
    @Loggable
    public ResponseEntity<RoleResponse> createRole(@Valid @RequestBody CreateRoleRequest roleRequest) {
        RoleResponse roleResponse = this.roleService.createRole(roleRequest);
        return ResponseEntity.status(HttpStatus.CREATED.value()).body(roleResponse);
    }
}