package com.medivault.dto.medical;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class RecordResponse {

    /* ---------- Identity ---------- */
    private final Long id;

    /* ---------- Hospital Context ---------- */
    private final String hospitalName;
    private final LocalDateTime visitDate;

    /* ---------- Medical Data ---------- */
    private final String symptoms;
    private final String doctorSummary;
    private final String medicines;

    /* ---------- Files ---------- */
    private final String testReports;

    /* ---------- Classification ---------- */
    private final String recordType;

    /* ---------- Doctor Info (Optional Enhancement) ---------- */
    private final String doctorName;
}