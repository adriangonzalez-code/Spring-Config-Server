package com.driagon.services.configserver.dto.requests;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.io.Serial;
import java.io.Serializable;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
public class CreateRoleRequest implements Serializable {

    @Serial
    private static final long serialVersionUID = 7604768692560920944L;

    @NotBlank(message = "Role name must not be blank")
    private String roleName;

    private String description;
}