package com.complexinnovators.udgms.role.dto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
public record CreateRoleRequest(@NotBlank @Size(max=80) @Pattern(regexp="[A-Za-z][A-Za-z0-9 _-]*") String name,
                                @Size(max=300) String description) {}
