package com.complexinnovators.udgms.user.dto;
import java.util.Set;
import java.util.UUID;
public record WorkspaceEffectivePermissionsResponse(UUID workspaceId, String workspaceName, String role,
                                                    Set<String> permissions) {}
