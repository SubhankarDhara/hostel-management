package com.hostel.admission.repository;

import com.hostel.admission.entity.Admission;
import com.hostel.admission.enums.AdmissionStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AdmissionRepository extends JpaRepository<Admission, Long> {
    boolean existsByHostelIdAndAdmissionNumberIgnoreCase(Long hostelId, String admissionNumber);
    Page<Admission> findByHostelId(Long hostelId, Pageable pageable);
    Page<Admission> findByHostelIdAndStatus(Long hostelId, AdmissionStatus status, Pageable pageable);
    List<Admission> findByStudentIdOrderByCreatedAtDesc(Long studentId);
    long countByHostelIdAndStatus(Long hostelId, AdmissionStatus status);
}
