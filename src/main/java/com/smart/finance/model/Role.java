package com.smart.finance.model;

/**
 * Defines the access levels in the system.
 *
 * Interview tip: We use an enum (not a separate table) because roles are fixed
 * and known at compile time. If roles needed to be dynamically created by admins
 * at runtime, we'd use a separate Role entity with a many-to-many relationship.
 */
public enum Role {
    VIEWER,   // Can only view dashboard summaries
    ANALYST,  // Can view records and access insights
    ADMIN     // Full access: CRUD records + manage users
}
