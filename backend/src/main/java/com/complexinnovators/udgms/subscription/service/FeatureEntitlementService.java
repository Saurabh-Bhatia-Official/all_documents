package com.complexinnovators.udgms.subscription.service;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.dao.EmptyResultDataAccessException;

@Service
public class FeatureEntitlementService {
    private final JdbcTemplate jdbc;

    public FeatureEntitlementService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public void require(UUID workspaceId, String featureCode) {
        if (!has(workspaceId, featureCode)) {
            throw new ResponseStatusException(HttpStatus.PAYMENT_REQUIRED,
                    "This feature is not included in the organization's current plan: " + featureCode);
        }
    }

    public boolean has(UUID workspaceId, String featureCode) {
        Boolean allowed = jdbc.queryForObject("""
                SELECT EXISTS (
                    SELECT 1
                    FROM workspaces w
                    JOIN organization_subscriptions s ON s.organization_id = w.organization_id
                    JOIN plan_features f ON f.plan_code =
                        CASE WHEN s.status = 'ACTIVE' THEN s.plan_code ELSE 'FREE' END
                    WHERE w.id = ? AND f.feature_code = ?
                )
                """, Boolean.class, workspaceId, featureCode);
        return Boolean.TRUE.equals(allowed);
    }

    public Map<String, Object> subscription(UUID workspaceId) {
        Map<String, Object> result;
        try {
            result = jdbc.queryForMap("""
                SELECT p.code, p.display_name, p.tier, s.status,
                       CASE WHEN s.status = 'ACTIVE' THEN s.plan_code ELSE 'FREE' END AS effective_plan
                FROM workspaces w
                JOIN organization_subscriptions s ON s.organization_id = w.organization_id
                JOIN subscription_plans p ON p.code =
                    CASE WHEN s.status = 'ACTIVE' THEN s.plan_code ELSE 'FREE' END
                WHERE w.id = ?
                """, workspaceId);
        } catch (EmptyResultDataAccessException ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Workspace subscription was not found");
        }
        String planCode = String.valueOf(result.get("effective_plan"));
        List<String> features = jdbc.queryForList(
                "SELECT feature_code FROM plan_features WHERE plan_code = ? ORDER BY feature_code",
                String.class, planCode);
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("plan", planCode);
        response.put("displayName", result.get("display_name"));
        response.put("tier", result.get("tier"));
        response.put("status", result.get("status"));
        response.put("features", features);
        return response;
    }
}
