package com.hostel.allocation.service;

import com.hostel.admission.entity.Admission;
import com.hostel.admission.enums.AdmissionStatus;
import com.hostel.admission.repository.AdmissionRepository;
import com.hostel.allocation.dto.AllocationDtos;
import com.hostel.allocation.entity.CheckinCheckout;
import com.hostel.allocation.entity.RoomAllocation;
import com.hostel.allocation.enums.AllocationStatus;
import com.hostel.allocation.enums.CheckEventType;
import com.hostel.allocation.repository.CheckinCheckoutRepository;
import com.hostel.allocation.repository.RoomAllocationRepository;
import com.hostel.common.audit.AuditLogService;
import com.hostel.common.exception.BusinessRuleException;
import com.hostel.common.exception.ConflictException;
import com.hostel.common.exception.ResourceNotFoundException;
import com.hostel.common.response.PageResponse;
import com.hostel.room.entity.Bed;
import com.hostel.room.enums.InventoryStatus;
import com.hostel.room.repository.BedRepository;
import com.hostel.room.service.RoomService;
import com.hostel.security.HostelAccessGuard;
import com.hostel.security.SecurityContextUtils;
import com.hostel.student.entity.Student;
import com.hostel.student.enums.StudentStatus;
import com.hostel.student.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AllocationService {

    private final RoomAllocationRepository allocationRepository;
    private final CheckinCheckoutRepository checkinCheckoutRepository;
    private final AdmissionRepository admissionRepository;
    private final StudentRepository studentRepository;
    private final BedRepository bedRepository;
    private final RoomService roomService;
    private final HostelAccessGuard hostelGuard;
    private final AuditLogService auditLogService;

    @Transactional
    public AllocationDtos.AllocationResponse allocateBed(AllocationDtos.AllocateBedRequest req) {
        hostelGuard.requirePermission(req.getHostelId(), "ALLOCATION:CREATE");

        Admission admission = admissionRepository.findById(req.getAdmissionId())
                .orElseThrow(() -> new ResourceNotFoundException("Admission", req.getAdmissionId()));

        if (!admission.getHostelId().equals(req.getHostelId())) {
            throw new BusinessRuleException("Admission does not belong to hostel id: " + req.getHostelId());
        }
        if (admission.getStatus() != AdmissionStatus.APPROVED && admission.getStatus() != AdmissionStatus.CHECKED_IN) {
            throw new BusinessRuleException("Admission must be APPROVED before allocating a bed; current status: " + admission.getStatus());
        }
        if (allocationRepository.existsByAdmissionIdAndStatus(admission.getId(), AllocationStatus.ACTIVE)) {
            throw new ConflictException("Admission already has an active bed allocation");
        }

        // Pessimistic write lock on bed prevents concurrent double-allocation
        Bed bed = bedRepository.findByIdForUpdate(req.getBedId())
                .orElseThrow(() -> new ResourceNotFoundException("Bed", req.getBedId()));

        if (!bed.getHostelId().equals(req.getHostelId())) {
            throw new BusinessRuleException("Bed does not belong to hostel id: " + req.getHostelId());
        }
        if (bed.getStatus() != InventoryStatus.AVAILABLE
                || allocationRepository.existsByBedIdAndStatus(bed.getId(), AllocationStatus.ACTIVE)) {
            throw new ConflictException("Selected bed is not available for allocation");
        }

        LocalDate startDate = req.getStartDate() != null ? req.getStartDate() : LocalDate.now();
        RoomAllocation allocation = RoomAllocation.builder()
                .hostelId(req.getHostelId())
                .admissionId(admission.getId())
                .studentId(admission.getStudentId())
                .roomId(bed.getRoomId())
                .bedId(bed.getId())
                .startDate(startDate)
                .status(AllocationStatus.ACTIVE)
                .build();
        allocation = allocationRepository.save(allocation);

        bed.setStatus(InventoryStatus.OCCUPIED);
        bedRepository.save(bed);
        roomService.refreshRoomStatus(bed.getRoomId());

        if (req.isCheckInNow()) {
            admission.setStatus(AdmissionStatus.CHECKED_IN);
            if (admission.getActualCheckInDate() == null) {
                admission.setActualCheckInDate(startDate);
            }
            admissionRepository.save(admission);
            recordCheckEvent(admission.getHostelId(), admission.getId(), admission.getStudentId(),
                    allocation.getId(), CheckEventType.CHECK_IN, req.getRemarks());
        }

        auditLogService.log(req.getHostelId(), "ALLOCATION", "CREATE", "RoomAllocation", allocation.getId(),
                "Allocated bed " + bed.getBedCode() + " to student id " + admission.getStudentId());
        return toResponse(allocation);
    }

    @Transactional
    public AllocationDtos.AllocationResponse transferBed(Long allocationId, AllocationDtos.TransferBedRequest req) {
        RoomAllocation current = allocationRepository.findById(allocationId)
                .orElseThrow(() -> new ResourceNotFoundException("RoomAllocation", allocationId));
        hostelGuard.requirePermission(current.getHostelId(), "ALLOCATION:EDIT");

        if (current.getStatus() != AllocationStatus.ACTIVE) {
            throw new BusinessRuleException("Only ACTIVE allocations can be transferred");
        }
        if (current.getBedId().equals(req.getNewBedId())) {
            throw new BusinessRuleException("New bed must be different from the current bed");
        }

        Bed oldBed = bedRepository.findByIdForUpdate(current.getBedId())
                .orElseThrow(() -> new ResourceNotFoundException("Bed", current.getBedId()));
        Bed newBed = bedRepository.findByIdForUpdate(req.getNewBedId())
                .orElseThrow(() -> new ResourceNotFoundException("Bed", req.getNewBedId()));

        if (!newBed.getHostelId().equals(current.getHostelId())) {
            throw new BusinessRuleException("Cannot transfer across different hostels");
        }
        if (newBed.getStatus() != InventoryStatus.AVAILABLE
                || allocationRepository.existsByBedIdAndStatus(newBed.getId(), AllocationStatus.ACTIVE)) {
            throw new ConflictException("Target bed is not available");
        }

        LocalDate transferDate = req.getTransferDate() != null ? req.getTransferDate() : LocalDate.now();
        current.setStatus(AllocationStatus.TRANSFERRED);
        current.setEndDate(transferDate);
        current.setTransferReason(req.getReason());
        allocationRepository.saveAndFlush(current);

        oldBed.setStatus(InventoryStatus.AVAILABLE);
        bedRepository.save(oldBed);
        roomService.refreshRoomStatus(oldBed.getRoomId());

        RoomAllocation next = RoomAllocation.builder()
                .hostelId(current.getHostelId())
                .admissionId(current.getAdmissionId())
                .studentId(current.getStudentId())
                .roomId(newBed.getRoomId())
                .bedId(newBed.getId())
                .startDate(transferDate)
                .status(AllocationStatus.ACTIVE)
                .previousAllocationId(current.getId())
                .transferReason(req.getReason())
                .build();
        next = allocationRepository.save(next);

        newBed.setStatus(InventoryStatus.OCCUPIED);
        bedRepository.save(newBed);
        roomService.refreshRoomStatus(newBed.getRoomId());

        recordCheckEvent(current.getHostelId(), current.getAdmissionId(), current.getStudentId(),
                current.getId(), CheckEventType.TRANSFER_OUT, req.getReason());
        recordCheckEvent(current.getHostelId(), current.getAdmissionId(), current.getStudentId(),
                next.getId(), CheckEventType.TRANSFER_IN, req.getReason());

        auditLogService.log(current.getHostelId(), "ALLOCATION", "TRANSFER", "RoomAllocation", next.getId(),
                "Transferred student id " + current.getStudentId() + " from bed " + oldBed.getBedCode() + " to " + newBed.getBedCode());
        return toResponse(next);
    }

    @Transactional
    public AllocationDtos.AllocationResponse checkout(Long allocationId, AllocationDtos.CheckoutRequest req) {
        RoomAllocation current = allocationRepository.findById(allocationId)
                .orElseThrow(() -> new ResourceNotFoundException("RoomAllocation", allocationId));
        hostelGuard.requirePermission(current.getHostelId(), "ALLOCATION:EDIT");

        if (current.getStatus() != AllocationStatus.ACTIVE) {
            throw new BusinessRuleException("Only ACTIVE allocations can be checked out");
        }

        LocalDate checkoutDate = (req != null && req.getCheckoutDate() != null) ? req.getCheckoutDate() : LocalDate.now();
        current.setStatus(AllocationStatus.CLOSED);
        current.setEndDate(checkoutDate);
        allocationRepository.save(current);

        Bed bed = bedRepository.findByIdForUpdate(current.getBedId())
                .orElseThrow(() -> new ResourceNotFoundException("Bed", current.getBedId()));
        bed.setStatus(InventoryStatus.AVAILABLE);
        bedRepository.save(bed);
        roomService.refreshRoomStatus(bed.getRoomId());

        Admission admission = admissionRepository.findById(current.getAdmissionId()).orElse(null);
        if (admission != null) {
            admission.setStatus(AdmissionStatus.CHECKED_OUT);
            admission.setActualCheckOutDate(checkoutDate);
            admissionRepository.save(admission);
        }

        Student student = studentRepository.findById(current.getStudentId()).orElse(null);
        if (student != null) {
            student.setStatus(StudentStatus.CHECKED_OUT);
            studentRepository.save(student);
        }

        recordCheckEvent(current.getHostelId(), current.getAdmissionId(), current.getStudentId(),
                current.getId(), CheckEventType.CHECK_OUT, req != null ? req.getRemarks() : null);

        auditLogService.log(current.getHostelId(), "ALLOCATION", "CHECKOUT", "RoomAllocation", current.getId(),
                "Checked out student id " + current.getStudentId());
        return toResponse(current);
    }

    @Transactional(readOnly = true)
    public PageResponse<AllocationDtos.AllocationResponse> listAllocations(
            Long hostelId,
            AllocationStatus status,
            Pageable pageable
    ) {
        hostelGuard.requirePermission(hostelId, "ALLOCATION:VIEW");
        Page<RoomAllocation> page = status != null
                ? allocationRepository.findByHostelIdAndStatus(hostelId, status, pageable)
                : allocationRepository.findByHostelId(hostelId, pageable);
        return PageResponse.from(page.map(this::toResponse));
    }

    @Transactional(readOnly = true)
    public List<AllocationDtos.AllocationResponse> getStudentAllocationHistory(Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student", studentId));
        hostelGuard.requirePermission(student.getHostelId(), "ALLOCATION:VIEW");
        return allocationRepository.findByStudentIdOrderByCreatedAtDesc(studentId)
                .stream().map(this::toResponse).toList();
    }

    private void recordCheckEvent(Long hostelId, Long admissionId, Long studentId, Long allocationId,
                                  CheckEventType type, String remarks) {
        checkinCheckoutRepository.save(CheckinCheckout.builder()
                .hostelId(hostelId)
                .admissionId(admissionId)
                .studentId(studentId)
                .allocationId(allocationId)
                .eventType(type)
                .eventTimestamp(Instant.now())
                .remarks(remarks)
                .recordedBy(SecurityContextUtils.getCurrentUserIdOrNull())
                .build());
    }

    private AllocationDtos.AllocationResponse toResponse(RoomAllocation a) {
        AllocationDtos.AllocationResponse dto = new AllocationDtos.AllocationResponse();
        dto.setId(a.getId());
        dto.setHostelId(a.getHostelId());
        dto.setAdmissionId(a.getAdmissionId());
        dto.setStudentId(a.getStudentId());
        dto.setRoomId(a.getRoomId());
        dto.setBedId(a.getBedId());
        dto.setStartDate(a.getStartDate());
        dto.setEndDate(a.getEndDate());
        dto.setStatus(a.getStatus());
        dto.setTransferReason(a.getTransferReason());
        dto.setPreviousAllocationId(a.getPreviousAllocationId());
        return dto;
    }
}
