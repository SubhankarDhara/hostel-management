package com.hostel.student.controller;

import com.hostel.allocation.entity.RoomAllocation;
import com.hostel.allocation.enums.AllocationStatus;
import com.hostel.allocation.repository.RoomAllocationRepository;
import com.hostel.common.response.ApiResponse;
import com.hostel.fee.entity.StudentFee;
import com.hostel.fee.repository.StudentFeeRepository;
import com.hostel.hostel.entity.Hostel;
import com.hostel.hostel.repository.HostelRepository;
import com.hostel.payment.entity.Payment;
import com.hostel.payment.repository.PaymentRepository;
import com.hostel.room.entity.Bed;
import com.hostel.room.entity.Room;
import com.hostel.room.repository.BedRepository;
import com.hostel.room.repository.RoomRepository;
import com.hostel.security.SecurityContextUtils;
import com.hostel.security.UserPrincipal;
import com.hostel.student.entity.Student;
import com.hostel.student.repository.StudentRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Builder;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/portal")
@RequiredArgsConstructor
@Tag(name = "Student Portal", description = "Self-service summary for logged-in student users")
public class StudentPortalController {

    private final StudentRepository studentRepository;
    private final HostelRepository hostelRepository;
    private final RoomAllocationRepository allocationRepository;
    private final RoomRepository roomRepository;
    private final BedRepository bedRepository;
    private final StudentFeeRepository studentFeeRepository;
    private final PaymentRepository paymentRepository;

    @GetMapping("/my-summary")
    @Operation(summary = "Get logged-in student profile, active room/bed, fee dues, and payments")
    public ApiResponse<PortalSummary> mySummary() {
        UserPrincipal principal = SecurityContextUtils.getCurrentPrincipal();
        Student student = studentRepository.findByUserId(principal.getUserId()).orElse(null);

        if (student == null) {
            return ApiResponse.ok(PortalSummary.builder()
                    .fullName(principal.getFullName())
                    .username(principal.getUsername())
                    .linked(false)
                    .totalOutstanding(BigDecimal.ZERO)
                    .fees(List.of())
                    .payments(List.of())
                    .build());
        }

        Hostel hostel = hostelRepository.findById(student.getHostelId()).orElse(null);
        RoomAllocation activeAlloc = allocationRepository.findByStudentIdOrderByCreatedAtDesc(student.getId())
                .stream().filter(a -> a.getStatus() == AllocationStatus.ACTIVE).findFirst().orElse(null);

        Room room = activeAlloc != null ? roomRepository.findById(activeAlloc.getRoomId()).orElse(null) : null;
        Bed bed = activeAlloc != null ? bedRepository.findById(activeAlloc.getBedId()).orElse(null) : null;

        List<StudentFee> fees = studentFeeRepository.findFiltered(student.getHostelId(), student.getId(), null, Pageable.unpaged()).getContent();
        BigDecimal totalOutstanding = fees.stream()
                .map(StudentFee::getBalanceAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        List<Payment> payments = paymentRepository.findFiltered(student.getHostelId(), student.getId(), Pageable.unpaged()).getContent();

        return ApiResponse.ok(PortalSummary.builder()
                .linked(true)
                .studentId(student.getId())
                .studentCode(student.getStudentCode())
                .fullName(student.getFirstName() + " " + student.getLastName())
                .username(principal.getUsername())
                .hostelId(student.getHostelId())
                .hostelName(hostel != null ? hostel.getName() : null)
                .roomNumber(room != null ? room.getRoomNumber() : null)
                .bedCode(bed != null ? bed.getBedCode() : null)
                .totalOutstanding(totalOutstanding)
                .fees(fees.stream().map(f -> FeeItem.builder()
                        .id(f.getId())
                        .invoiceNumber(f.getInvoiceNumber())
                        .billingMonth(f.getBillingMonth())
                        .dueDate(f.getDueDate())
                        .netAmount(f.getNetAmount())
                        .paidAmount(f.getPaidAmount())
                        .balanceAmount(f.getBalanceAmount())
                        .status(f.getStatus().name())
                        .build()).toList())
                .payments(payments.stream().map(p -> PaymentItem.builder()
                        .id(p.getId())
                        .receiptNumber(p.getReceiptNumber())
                        .amount(p.getAmount())
                        .paymentMethod(p.getPaymentMethod().name())
                        .paymentDate(p.getPaymentDate())
                        .status(p.getStatus().name())
                        .build()).toList())
                .build());
    }

    @Data
    @Builder
    public static class PortalSummary {
        private boolean linked;
        private Long studentId;
        private String studentCode;
        private String fullName;
        private String username;
        private Long hostelId;
        private String hostelName;
        private String roomNumber;
        private String bedCode;
        private BigDecimal totalOutstanding;
        private List<FeeItem> fees;
        private List<PaymentItem> payments;
    }

    @Data
    @Builder
    public static class FeeItem {
        private Long id;
        private String invoiceNumber;
        private String billingMonth;
        private LocalDate dueDate;
        private BigDecimal netAmount;
        private BigDecimal paidAmount;
        private BigDecimal balanceAmount;
        private String status;
    }

    @Data
    @Builder
    public static class PaymentItem {
        private Long id;
        private String receiptNumber;
        private BigDecimal amount;
        private String paymentMethod;
        private Instant paymentDate;
        private String status;
    }
}
