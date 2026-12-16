package com.complexinnovators.udgms.organization.service;

import com.complexinnovators.udgms.organization.dto.CreateOrganizationRequest;
import com.complexinnovators.udgms.organization.dto.OrganizationOnboardingResponse;
import com.complexinnovators.udgms.organization.entity.Organization;
import com.complexinnovators.udgms.organization.repository.OrganizationRepository;
import com.complexinnovators.udgms.category.service.CategorySeedService;
import com.complexinnovators.udgms.permission.entity.Permission;
import com.complexinnovators.udgms.permission.repository.PermissionRepository;
import com.complexinnovators.udgms.role.entity.WorkspaceRole;
import com.complexinnovators.udgms.role.repository.WorkspaceRoleRepository;
import com.complexinnovators.udgms.user.entity.User;
import com.complexinnovators.udgms.user.repository.UserRepository;
import com.complexinnovators.udgms.workspace.entity.Workspace;
import com.complexinnovators.udgms.workspace.entity.WorkspaceMembership;
import com.complexinnovators.udgms.workspace.repository.WorkspaceMembershipRepository;
import com.complexinnovators.udgms.workspace.repository.WorkspaceRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Locale;
import java.util.UUID;

@Service
public class OrganizationOnboardingService {
    private final OrganizationRepository organizationRepository;
    private final WorkspaceRepository workspaceRepository;
    private final WorkspaceMembershipRepository membershipRepository;
    private final UserRepository userRepository;
    private final WorkspaceRoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final CategorySeedService categorySeedService;

    public OrganizationOnboardingService(OrganizationRepository organizationRepository,
                                         WorkspaceRepository workspaceRepository,
                                         WorkspaceMembershipRepository membershipRepository,
                                         UserRepository userRepository,
                                         WorkspaceRoleRepository roleRepository,
                                         PermissionRepository permissionRepository,
                                         CategorySeedService categorySeedService) {
        this.organizationRepository = organizationRepository;
        this.workspaceRepository = workspaceRepository;
        this.membershipRepository = membershipRepository;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.permissionRepository = permissionRepository;
        this.categorySeedService = categorySeedService;
    }

    @Transactional
    public OrganizationOnboardingResponse create(CreateOrganizationRequest request, UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User account was not found"));
        String name = request.name().trim();
        String baseSlug = name.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-|-$", "");
        if (baseSlug.isBlank()) {
            baseSlug = "organization";
        }
        if (baseSlug.length() > 70) {
            baseSlug = baseSlug.substring(0, 70).replaceAll("-$", "");
        }
        String slug = organizationRepository.existsBySlug(baseSlug)
                ? baseSlug + "-" + UUID.randomUUID().toString().substring(0, 8)
                : baseSlug;

        Organization organization = organizationRepository.saveAndFlush(new Organization(name, slug));
        categorySeedService.seed(organization);
        Workspace workspace = workspaceRepository.saveAndFlush(new Workspace(organization, "General", "general"));
        var catalog = permissionRepository.findAll();
        WorkspaceRole adminRole = roleRepository.save(new WorkspaceRole(workspace.getId(), "ADMIN", "Workspace administrator", true));
        adminRole.setPermissions(new java.util.LinkedHashSet<>(catalog));
        roleRepository.save(adminRole);
        WorkspaceRole memberRole = roleRepository.save(new WorkspaceRole(workspace.getId(), "MEMBER", "Standard workspace member", true));
        memberRole.setPermissions(catalog.stream().filter(p -> java.util.Set.of("workspace:read", "user:read", "category:read", "doctype:read", "document:read", "document:create", "document:update", "template:read", "generate:run").contains(p.getCode()))
                .collect(java.util.stream.Collectors.toCollection(java.util.LinkedHashSet::new)));
        roleRepository.save(memberRole);
        membershipRepository.save(new WorkspaceMembership(workspace, user, "ADMIN"));
        return OrganizationOnboardingResponse.created(organization, workspace);
    }
}
