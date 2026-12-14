package com.complexinnovators.udgms.permission.repository;

import com.complexinnovators.udgms.permission.entity.Permission;
import org.springframework.data.jpa.repository.JpaRepository;
public interface PermissionRepository extends JpaRepository<Permission, String> {}
