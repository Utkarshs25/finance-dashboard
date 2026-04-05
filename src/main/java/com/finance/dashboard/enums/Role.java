package com.finance.dashboard.enums;

/**
 * Roles in the system.
 * - VIEWER  : read-only access to dashboard data
 * - ANALYST : read + summary/insights access
 * - ADMIN   : full access including user management
 */
public enum Role {
    VIEWER,
    ANALYST,
    ADMIN
}
