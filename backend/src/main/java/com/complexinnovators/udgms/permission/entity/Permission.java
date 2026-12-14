package com.complexinnovators.udgms.permission.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "permissions")
public class Permission {
    @Id
    private String code;
    @Column(nullable = false, length = 300)
    private String description;
    protected Permission() {}
    public String getCode() { return code; }
    public String getDescription() { return description; }
}
