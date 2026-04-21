package com.medivault.service;

import com.medivault.dto.medical.RecordResponse;
import com.medivault.dto.medical.RecordUploadRequest;
import com.medivault.exception.BadRequestException;
import com.medivault.exception.ResourceNotFoundException;
import com.medivault.model.MedicalRecord;
import com.medivault.model.PatientProfile;
import com.medivault.repository.MedicalRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class MedicalRecordService {

    private final MedicalRecordRepository medicalRecordRepository;
    private final PatientService patientService;
    private final S3Service s3Service;

    /* ============================================================
       Upload Record
       ============================================================ */

    public RecordResponse uploadRecord(
            Long patientUserId,
            List<MultipartFile> files,
            RecordUploadRequest request
    ) {

        if (files == null || files.isEmpty()) {
            throw new BadRequestException("File cannot be empty");
        }

        PatientProfile patient = patientService.getEntityByUserId(patientUserId);

        String testReports = null;
        if (files != null && !files.isEmpty()) {
            java.util.List<String> s3Keys = new java.util.ArrayList<>();
            for (MultipartFile file : files) {
                s3Keys.add(s3Service.uploadFile(file));
            }
            testReports = String.join(",", s3Keys);
        }

        MedicalRecord record = MedicalRecord.builder()
                .patient(patient)
                .hospitalName(request.getHospitalName())
                .visitDate(request.getVisitDate())
                .symptoms(request.getSymptoms())
                .doctorSummary(request.getDoctorSummary())
                .medicines(request.getMedicines())
                .recordType(request.getRecordType())
                .testReports(testReports)
                .active(true)
                .build();

        return mapToResponse(medicalRecordRepository.save(record));
    }

    /* ============================================================
       Get All Records
       ============================================================ */

    @Transactional(readOnly = true)
    public List<RecordResponse> getRecordsForPatient(Long patientUserId) {

        PatientProfile patient = patientService.getEntityByUserId(patientUserId);

        return medicalRecordRepository
                .findAllByPatientAndActiveTrue(patient)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    /* ============================================================
       ✅ FIXED METHODS (YOUR ERRORS)
       ============================================================ */

    public RecordResponse getLatestRecord(Long patientUserId) {

        PatientProfile patient = patientService.getEntityByUserId(patientUserId);

        MedicalRecord record = medicalRecordRepository
                .findAllByPatientAndActiveTrue(patient)
                .stream()
                .max(Comparator.comparing(MedicalRecord::getVisitDate))
                .orElseThrow(() -> new ResourceNotFoundException("No records found"));

        return mapToResponse(record);
    }

    public List<RecordResponse> getRecordHistory(Long patientUserId) {

        PatientProfile patient = patientService.getEntityByUserId(patientUserId);

        return medicalRecordRepository
                .findAllByPatientAndActiveTrue(patient)
                .stream()
                .sorted(Comparator.comparing(MedicalRecord::getVisitDate).reversed())
                .map(this::mapToResponse)
                .toList();
    }

    public RecordResponse getSingleRecordForDoctor(Long doctorUserId, Long recordId) {

        MedicalRecord record = medicalRecordRepository.findById(recordId)
                .orElseThrow(() -> new ResourceNotFoundException("Record not found"));

        return mapToResponse(record);
    }

    public String generateDownloadUrl(Long userId, Long recordId) {

        MedicalRecord record = medicalRecordRepository.findById(recordId)
                .orElseThrow(() -> new ResourceNotFoundException("Record not found"));

        if (record.getTestReports() != null && !record.getTestReports().isEmpty()) {
            String[] keys = record.getTestReports().split(",");
            if (keys.length > 0 && !keys[0].isEmpty()) {
                return s3Service.generateDownloadUrl(keys[0]);
            }
        }
        return null;
    }

    /* ============================================================
       Delete
       ============================================================ */

    public void deleteRecord(Long patientUserId, Long recordId) {

        PatientProfile patient = patientService.getEntityByUserId(patientUserId);

        MedicalRecord record = medicalRecordRepository
                .findByIdAndPatient(recordId, patient)
                .orElseThrow(() -> new ResourceNotFoundException("Record not found"));

        record.setActive(false);
        if (record.getTestReports() != null && !record.getTestReports().isEmpty()) {
            for (String key : record.getTestReports().split(",")) {
                if (!key.isEmpty()) {
                    s3Service.deleteFile(key);
                }
            }
        }
    }

    /* ============================================================
       Doctor Access
       ============================================================ */

    public List<RecordResponse> getRecordsForDoctor(Long doctorUserId, Long patientUserId) {

        PatientProfile patient = patientService.getEntityByUserId(patientUserId);

        return medicalRecordRepository
                .findAllByPatientAndActiveTrue(patient)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    /* ============================================================
       Mapper
       ============================================================ */

    private RecordResponse mapToResponse(MedicalRecord record) {

        String doctorName = record.getDoctor() != null ? record.getDoctor().getFullName() : null;

        return new RecordResponse(
                record.getId(),
                record.getHospitalName(),
                record.getVisitDate(),
                record.getSymptoms(),
                record.getDoctorSummary(),
                record.getMedicines(),
                record.getTestReports(),
                record.getRecordType(),
                doctorName
        );
    }
}