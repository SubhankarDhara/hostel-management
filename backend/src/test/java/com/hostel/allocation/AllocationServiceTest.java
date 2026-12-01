package com.hostel.allocation;

import com.hostel.admission.entity.Admission;
import com.hostel.admission.enums.AdmissionStatus;
import com.hostel.admission.repository.AdmissionRepository;
import com.hostel.allocation.dto.AllocationDtos;
import com.hostel.allocation.entity.CheckinCheckout;
import com.hostel.allocation.entity.RoomAllocation;
import com.hostel.allocation.enums.AllocationStatus;
import com.hostel.allocation.repository.CheckinCheckoutRepository;
import com.hostel.allocation.repository.RoomAllocationRepository;
import com.hostel.allocation.service.AllocationService;
import com.hostel.common.audit.AuditLogService;
import com.hostel.common.exception.ConflictException;
import com.hostel.room.entity.Bed;
import com.hostel.room.enums.InventoryStatus;
import com.hostel.room.repository.BedRepository;
import com.hostel.room.service.RoomService;
import com.hostel.security.HostelAccessGuard;
import com.hostel.student.repository.StudentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AllocationServiceTest {

    @Mock private RoomAllocationRepository allocationRepository;
    @Mock private CheckinCheckoutRepository checkinCheckoutRepository;
    @Mock private AdmissionRepository admissionRepository;
    @Mock private StudentRepository studentRepository;
    @Mock private BedRepository bedRepository;
    @Mock private RoomService roomService;
    @Mock private HostelAccessGuard hostelGuard;
    @Mock private AuditLogService auditLogService;

    @InjectMocks
    private AllocationService allocationService;

    @Test
    void allocateBedMarksBedOccupiedAndChecksInAdmission() {
        Admission admission = Admission.builder()
                .id(10L).hostelId(1L).studentId(100L).admissionNumber("ADM-1")
                .applicationDate(LocalDate.now()).status(AdmissionStatus.APPROVED).build();
        Bed bed = Bed.builder()
                .id(20L).hostelId(1L).roomId(5L).bedCode("101-B1").status(InventoryStatus.AVAILABLE).build();

        when(admissionRepository.findById(10L)).thenReturn(Optional.of(admission));
        when(allocationRepository.existsByAdmissionIdAndStatus(10L, AllocationStatus.ACTIVE)).thenReturn(false);
        when(bedRepository.findByIdForUpdate(20L)).thenReturn(Optional.of(bed));
        when(allocationRepository.existsByBedIdAndStatus(20L, AllocationStatus.ACTIVE)).thenReturn(false);
        when(allocationRepository.save(any(RoomAllocation.class))).thenAnswer(inv -> {
            RoomAllocation ra = inv.getArgument(0);
            ra.setId(99L);
            return ra;
        });

        AllocationDtos.AllocateBedRequest req = new AllocationDtos.AllocateBedRequest();
        req.setHostelId(1L);
        req.setAdmissionId(10L);
        req.setBedId(20L);
        req.setCheckInNow(true);

        AllocationDtos.AllocationResponse resp = allocationService.allocateBed(req);

        assertEquals(99L, resp.getId());
        assertEquals(AllocationStatus.ACTIVE, resp.getStatus());
        assertEquals(InventoryStatus.OCCUPIED, bed.getStatus());
        assertEquals(AdmissionStatus.CHECKED_IN, admission.getStatus());
        verify(checkinCheckoutRepository).save(any(CheckinCheckout.class));
        verify(roomService).refreshRoomStatus(5L);
    }

    @Test
    void allocateBedThrowsConflictWhenBedIsNotAvailable() {
        Admission admission = Admission.builder()
                .id(10L).hostelId(1L).studentId(100L).admissionNumber("ADM-1")
                .applicationDate(LocalDate.now()).status(AdmissionStatus.APPROVED).build();
        Bed occupiedBed = Bed.builder()
                .id(20L).hostelId(1L).roomId(5L).bedCode("101-B1").status(InventoryStatus.OCCUPIED).build();

        when(admissionRepository.findById(10L)).thenReturn(Optional.of(admission));
        when(allocationRepository.existsByAdmissionIdAndStatus(10L, AllocationStatus.ACTIVE)).thenReturn(false);
        when(bedRepository.findByIdForUpdate(20L)).thenReturn(Optional.of(occupiedBed));

        AllocationDtos.AllocateBedRequest req = new AllocationDtos.AllocateBedRequest();
        req.setHostelId(1L);
        req.setAdmissionId(10L);
        req.setBedId(20L);

        assertThrows(ConflictException.class, () -> allocationService.allocateBed(req));
        verify(allocationRepository, never()).save(any());
    }
}
