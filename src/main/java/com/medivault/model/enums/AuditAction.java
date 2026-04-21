package com.medivault.model.enums;

public enum AuditAction {

    // Authentication
    REGISTER,
    LOGIN,
    LOGOUT,

    // Medical Records
    UPLOAD_RECORD,
    VIEW_RECORD,
    DOWNLOAD_RECORD,
    DELETE_RECORD,

    // Access Control
    REQUEST_ACCESS,
    APPROVE_ACCESS,
    REJECT_ACCESS,
    REVOKE_ACCESS,

    // Access Key & Sessions
    GENERATE_ACCESS_KEY,
    START_SESSION,
    END_SESSION,

    // Profile
    UPDATE_PROFILE
}