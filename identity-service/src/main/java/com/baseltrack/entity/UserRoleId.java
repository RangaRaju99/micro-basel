package com.baseltrack.entity;

import java.io.Serializable;
import java.util.Objects;

/**
 * Maps user role id persistence data to the identity_schema schema. Database keys and indexes are managed by the service migrations.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Defines the persistent state and mapping owned by the service.
 */
public class UserRoleId implements Serializable {
    private Long userId;
    private Long roleId;

    public UserRoleId() {
    }

    public UserRoleId(Long userId, Long roleId) {
        this.userId = userId;
        this.roleId = roleId;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof UserRoleId id
                && Objects.equals(userId, id.userId)
                && Objects.equals(roleId, id.roleId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(userId, roleId);
    }
}
