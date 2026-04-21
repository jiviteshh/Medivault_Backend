package com.medivault.dto.admin;

import com.medivault.model.User;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class PendingDoctorResponse {

    private final Long userId;
    private final String email;
    private final String icmrId;
    private final String status;
    private final LocalDateTime createdAt;

    public PendingDoctorResponse(User user) {
        this.userId    = user.getId();
        this.email     = user.getEmail();
        this.icmrId    = user.getIcmrId();
        this.status    = user.getStatus().name();
        this.createdAt = user.getCreatedAt();
    }
}
