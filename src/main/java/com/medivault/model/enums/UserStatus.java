package com.medivault.model.enums;

public enum UserStatus {

    PENDING,    // Doctor registered but not yet approved by admin
    APPROVED,   // Account is active and fully accessible
    REJECTED    // Admin rejected the doctor registration
}
