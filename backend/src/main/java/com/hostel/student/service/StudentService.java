package com.hostel.student.service;

import com.hostel.common.audit.AuditLogService;
import com.hostel.common.exception.BusinessRuleException;
import com.hostel.common.exception.ConflictException;
import com.hostel.common.exception.ResourceNotFoundException;
import com.hostel.common.response.PageResponse;
import com.hostel.hostel.entity.Hostel;
import com.hostel.hostel.enums.HostelType;
import com.hostel.hostel.repository.HostelRepository;
import com.hostel.security.HostelAccessGuard;
import com.hostel.student.dto.StudentDtos;
import com.hostel.student.entity.Guardian;
import com.hostel.student.entity.Student;
import com.hostel.student.enums.Gender;
import com.hostel.student.enums.StudentStatus;
import com.hostel.student.repository.GuardianRepository;
import com.hostel.student.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StudentService {

    private final StudentRepository studentRepository;
    private final GuardianRepository guardianRepository;
    private final HostelRepository hostelRepository;
    private final HostelAccessGuard hostelGuard;
    private final AuditLogService auditLogService;

    @Transactional
    public StudentDtos.StudentResponse createStudent(StudentDtos.CreateStudentRequest req) {
        hostelGuard.requirePermission(req.getHostelId(), "STUDENT:CREATE");
        Hostel hostel = hostelRepository.findById(req.getHostelId())
                .orElseThrow(() -> new ResourceNotFoundException("Hostel", req.getHostelId()));

        validateGenderForHostel(hostel.getHostelType(), req.getGender());

        String code = req.getStudentCode().trim().toUpperCase();
        if (studentRepository.existsByHostelIdAndStudentCodeIgnoreCase(req.getHostelId(), code)) {
            throw new ConflictException("Student code already exists in hostel: " + code);
        }

        Student student = Student.builder()
                .hostelId(req.getHostelId())
                .userId(req.getUserId())
                .studentCode(code)
                .firstName(req.getFirstName().trim())
                .lastName(req.getLastName().trim())
                .gender(req.getGender())
                .dateOfBirth(req.getDateOfBirth())
                .email(req.getEmail())
                .phone(req.getPhone().trim())
                .nationalIdNumber(req.getNationalIdNumber())
                .institutionName(req.getInstitutionName())
                .courseName(req.getCourseName())
                .academicYear(req.getAcademicYear())
                .permanentAddress(req.getPermanentAddress())
                .photoUrl(req.getPhotoUrl())
                .status(StudentStatus.ACTIVE)
                .build();
        student = studentRepository.save(student);

        List<Guardian> guardians = new ArrayList<>();
        if (req.getGuardians() != null) {
            for (StudentDtos.GuardianRequest g : req.getGuardians()) {
                Guardian guardian = Guardian.builder()
                        .hostelId(student.getHostelId())
                        .studentId(student.getId())
                        .fullName(g.getFullName().trim())
                        .relationship(g.getRelationship().trim())
                        .phone(g.getPhone().trim())
                        .alternatePhone(g.getAlternatePhone())
                        .email(g.getEmail())
                        .occupation(g.getOccupation())
                        .address(g.getAddress())
                        .emergencyContact(g.isEmergencyContact())
                        .build();
                guardians.add(guardianRepository.save(guardian));
            }
        }

        auditLogService.log(student.getHostelId(), "STUDENT", "CREATE", "Student", student.getId(),
                "Registered student " + student.getStudentCode());
        return toResponse(student, guardians);
    }

    @Transactional(readOnly = true)
    public PageResponse<StudentDtos.StudentResponse> listStudents(Long hostelId, StudentStatus status, String q, Pageable pageable) {
        hostelGuard.requirePermission(hostelId, "STUDENT:VIEW");
        String query = (q == null || q.isBlank()) ? null : q.trim();
        Page<Student> page = studentRepository.searchStudents(hostelId, status, query, pageable);
        return PageResponse.from(page.map(s -> toResponse(s, guardianRepository.findByStudentId(s.getId()))));
    }

    @Transactional(readOnly = true)
    public StudentDtos.StudentResponse getStudent(Long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student", id));
        hostelGuard.requirePermission(student.getHostelId(), "STUDENT:VIEW");
        return toResponse(student, guardianRepository.findByStudentId(student.getId()));
    }

    @Transactional
    public StudentDtos.StudentResponse updateStudent(Long id, StudentDtos.UpdateStudentRequest req) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student", id));
        hostelGuard.requirePermission(student.getHostelId(), "STUDENT:EDIT");

        if (req.getFirstName() != null) student.setFirstName(req.getFirstName().trim());
        if (req.getLastName() != null) student.setLastName(req.getLastName().trim());
        if (req.getDateOfBirth() != null) student.setDateOfBirth(req.getDateOfBirth());
        if (req.getEmail() != null) student.setEmail(req.getEmail());
        if (req.getPhone() != null) student.setPhone(req.getPhone().trim());
        if (req.getNationalIdNumber() != null) student.setNationalIdNumber(req.getNationalIdNumber());
        if (req.getInstitutionName() != null) student.setInstitutionName(req.getInstitutionName());
        if (req.getCourseName() != null) student.setCourseName(req.getCourseName());
        if (req.getAcademicYear() != null) student.setAcademicYear(req.getAcademicYear());
        if (req.getPermanentAddress() != null) student.setPermanentAddress(req.getPermanentAddress());
        if (req.getPhotoUrl() != null) student.setPhotoUrl(req.getPhotoUrl());
        if (req.getStatus() != null) student.setStatus(req.getStatus());

        student = studentRepository.save(student);
        return toResponse(student, guardianRepository.findByStudentId(student.getId()));
    }

    private void validateGenderForHostel(HostelType hostelType, Gender gender) {
        if (hostelType == HostelType.BOYS && gender != Gender.MALE) {
            throw new BusinessRuleException("Only MALE students can be registered in a BOYS hostel");
        }
        if (hostelType == HostelType.GIRLS && gender != Gender.FEMALE) {
            throw new BusinessRuleException("Only FEMALE students can be registered in a GIRLS hostel");
        }
    }

    private StudentDtos.StudentResponse toResponse(Student s, List<Guardian> guardians) {
        StudentDtos.StudentResponse dto = new StudentDtos.StudentResponse();
        dto.setId(s.getId());
        dto.setHostelId(s.getHostelId());
        dto.setUserId(s.getUserId());
        dto.setStudentCode(s.getStudentCode());
        dto.setFirstName(s.getFirstName());
        dto.setLastName(s.getLastName());
        dto.setGender(s.getGender());
        dto.setDateOfBirth(s.getDateOfBirth());
        dto.setEmail(s.getEmail());
        dto.setPhone(s.getPhone());
        dto.setNationalIdNumber(s.getNationalIdNumber());
        dto.setInstitutionName(s.getInstitutionName());
        dto.setCourseName(s.getCourseName());
        dto.setAcademicYear(s.getAcademicYear());
        dto.setPermanentAddress(s.getPermanentAddress());
        dto.setPhotoUrl(s.getPhotoUrl());
        dto.setStatus(s.getStatus());
        dto.setGuardians(guardians.stream().map(g -> {
            StudentDtos.GuardianResponse gr = new StudentDtos.GuardianResponse();
            gr.setId(g.getId());
            gr.setFullName(g.getFullName());
            gr.setRelationship(g.getRelationship());
            gr.setPhone(g.getPhone());
            gr.setAlternatePhone(g.getAlternatePhone());
            gr.setEmail(g.getEmail());
            gr.setOccupation(g.getOccupation());
            gr.setAddress(g.getAddress());
            gr.setEmergencyContact(g.isEmergencyContact());
            return gr;
        }).toList());
        return dto;
    }
}
