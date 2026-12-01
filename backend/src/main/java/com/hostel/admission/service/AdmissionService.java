package com.hostel.admission.service;

import com.hostel.admission.dto.AdmissionDtos;
import com.hostel.admission.entity.Admission;
import com.hostel.admission.enums.AdmissionStatus;
import com.hostel.admission.repository.AdmissionRepository;
import com.hostel.common.audit.AuditLogService;
import com.hostel.common.exception.BusinessRuleException;
import com.hostel.common.exception.ConflictException;
import com.hostel.common.exception.ResourceNotFoundException;
import com.hostel.common.response.PageResponse;
import com.hostel.security.HostelAccessGuard;
import com.hostel.security.SecurityContextUtils;
import com.hostel.student.entity.Student;
import com.hostel.student.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class AdmissionService {

    private final AdmissionRepository admissionRepository;
    private final StudentRepository studentRepository;
    private final HostelAccessGuard hostelGuard;
    private final AuditLogService auditLogService;

    @Transactional
    public AdmissionDtos.AdmissionResponse createAdmission(AdmissionDtos.CreateAdmissionRequest req) {
        hostelGuard.requirePermission(req.getHostelId(), "ADMISSION:CREATE");
        Student student = studentRepository.findById(req.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("Student", req.getStudentId()));
        if (!student.getHostelId().equals(req.getHostelId())) {
            throw new BusinessRuleException("Student does not belong to hostel id: " + req.getHostelId());
        }

        String admNum = req.getAdmissionNumber().trim().toUpperCase();
        if (admissionRepository.existsByHostelIdAndAdmissionNumberIgnoreCase(req.getHostelId(), admNum)) {
            throw new ConflictException("Admission number already exists in hostel: " + admNum);
        }

        Admission admission = Admission.builder()
                .hostelId(req.getHostelId())
                .studentId(req.getStudentId())
                .admissionNumber(admNum)
                .applicationDate(req.getApplicationDate() != null ? req.getApplicationDate() : LocalDate.now())
                .expectedCheckInDate(req.getExpectedCheckInDate())
                .expectedCheckOutDate(req.getExpectedCheckOutDate())
                .securityDeposit(req.getSecurityDeposit() != null ? req.getSecurityDeposit() : BigDecimal.ZERO)
                .monthlyFee(req.getMonthlyFee() != null ? req.getMonthlyFee() : BigDecimal.ZERO)
                .agreementSigned(req.isAgreementSigned())
                .status(AdmissionStatus.PENDING)
                .remarks(req.getRemarks())
                .build();
        admission = admissionRepository.save(admission);
        auditLogService.log(admission.getHostelId(), "ADMISSION", "CREATE", "Admission", admission.getId(),
                "Created admission " + admission.getAdmissionNumber());
        return toResponse(admission);
    }

    @Transactional
    public AdmissionDtos.AdmissionResponse decide(Long id, AdmissionDtos.DecisionRequest req) {
        Admission admission = admissionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Admission", id));
        hostelGuard.requirePermission(admission.getHostelId(), "ADMISSION:APPROVE");

        if (admission.getStatus() != AdmissionStatus.PENDING && admission.getStatus() != AdmissionStatus.RETURNED) {
            throw new BusinessRuleException("Only PENDING or RETURNED admissions can be reviewed; current status: " + admission.getStatus());
        }
        if (req.getDecision() != AdmissionStatus.APPROVED
                && req.getDecision() != AdmissionStatus.REJECTED
                && req.getDecision() != AdmissionStatus.RETURNED) {
            throw new BusinessRuleException("Decision must be APPROVED, REJECTED, or RETURNED");
        }

        admission.setStatus(req.getDecision());
        if (req.getRemarks() != null) {
            admission.setRemarks(req.getRemarks());
        }
        if (req.getAgreementSigned() != null) {
            admission.setAgreementSigned(req.getAgreementSigned());
        }
        if (req.getDecision() == AdmissionStatus.APPROVED) {
            admission.setApprovedBy(SecurityContextUtils.getCurrentUserIdOrNull());
            admission.setApprovedAt(Instant.now());
        }
        admission = admissionRepository.save(admission);
        auditLogService.log(admission.getHostelId(), "ADMISSION", req.getDecision().name(), "Admission", admission.getId(),
                "Admission " + admission.getAdmissionNumber() + " marked " + req.getDecision());
        return toResponse(admission);
    }

    @Transactional(readOnly = true)
    public PageResponse<AdmissionDtos.AdmissionResponse> listAdmissions(Long hostelId, AdmissionStatus status, Pageable pageable) {
        hostelGuard.requirePermission(hostelId, "ADMISSION:VIEW");
        Page<Admission> page = status != null
                ? admissionRepository.findByHostelIdAndStatus(hostelId, status, pageable)
                : admissionRepository.findByHostelId(hostelId, pageable);
        return PageResponse.from(page.map(this::toResponse));
    }

    @Transactional(readOnly = true)
    public AdmissionDtos.AdmissionResponse getAdmission(Long id) {
        Admission admission = admissionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Admission", id));
        hostelGuard.requirePermission(admission.getHostelId(), "ADMISSION:VIEW");
        return toResponse(admission);
    }

    private AdmissionDtos.AdmissionResponse toResponse(Admission a) {
        AdmissionDtos.AdmissionResponse dto = new AdmissionDtos.AdmissionResponse();
        dto.setId(a.getId());
        dto.setHostelId(a.getHostelId());
        dto.setStudentId(a.getStudentId());
        dto.setAdmissionNumber(a.getAdmissionNumber());
        dto.setApplicationDate(a.getApplicationDate());
        dto.setExpectedCheckInDate(a.getExpectedCheckInDate());
        dto.setExpectedCheckOutDate(a.getExpectedCheckOutDate());
        dto.setActualCheckInDate(a.getActualCheckInDate());
        dto.setActualCheckOutDate(a.getActualCheckOutDate());
        dto.setSecurityDeposit(a.getSecurityDeposit());
        dto.setMonthlyFee(a.getMonthlyFee());
        dto.setAgreementSigned(a.isAgreementSigned());
        dto.setStatus(a.getStatus());
        dto.setRemarks(a.getRemarks());
        dto.setApprovedBy(a.getApprovedBy());
        dto.setApprovedAt(a.getApprovedAt());
        return dto;
    }
}
