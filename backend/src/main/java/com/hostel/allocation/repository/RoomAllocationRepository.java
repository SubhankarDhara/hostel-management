package com.hostel.allocation.repository;

import com.hostel.allocation.entity.RoomAllocation;
import com.hostel.allocation.enums.AllocationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RoomAllocationRepository extends JpaRepository<RoomAllocation, Long> {
    boolean existsByBedIdAndStatus(Long bedId, AllocationStatus status);
    boolean existsByAdmissionIdAndStatus(Long admissionId, AllocationStatus status);
    Page<RoomAllocation> findByHostelId(Long hostelId, Pageable pageable);
    Page<RoomAllocation> findByHostelIdAndStatus(Long hostelId, AllocationStatus status, Pageable pageable);
    List<RoomAllocation> findByStudentIdOrderByCreatedAtDesc(Long studentId);
}
