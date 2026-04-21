package com.medivault.dto.medical;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class RecordUploadRequest {

    /* ---------- Hospital Context ---------- */

    private String hospitalName;

    private LocalDateTime visitDate;

    /* ---------- Medical Data ---------- */

    private String symptoms;

    private String doctorSummary;

    private String medicines;

    /* ---------- Optional ---------- */

    private String recordType;
}