package com.complexinnovators.udgms.role.dto;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.Set;
public record SetRolePermissionsRequest(@NotNull @Size(max=100) Set<String> permissionCodes) {}
