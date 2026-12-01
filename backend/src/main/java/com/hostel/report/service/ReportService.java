package com.hostel.report.service;

import com.hostel.admission.enums.AdmissionStatus;
import com.hostel.admission.repository.AdmissionRepository;
import com.hostel.fee.entity.StudentFee;
import com.hostel.fee.enums.StudentFeeStatus;
import com.hostel.fee.repository.StudentFeeRepository;
import com.hostel.payment.entity.Payment;
import com.hostel.payment.enums.PaymentStatus;
import com.hostel.payment.repository.PaymentRepository;
import com.hostel.report.dto.ReportDtos;
import com.hostel.room.enums.InventoryStatus;
import com.hostel.room.repository.BedRepository;
import com.hostel.room.repository.RoomRepository;
import com.hostel.security.HostelAccessGuard;
import com.hostel.student.enums.StudentStatus;
import com.hostel.student.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneOffset;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final StudentRepository studentRepository;
    private final RoomRepository roomRepository;
    private final BedRepository bedRepository;
    private final AdmissionRepository admissionRepository;
    private final StudentFeeRepository studentFeeRepository;
    private final PaymentRepository paymentRepository;
    private final HostelAccessGuard hostelGuard;

    @Transactional(readOnly = true)
    public ReportDtos.DashboardSummary getDashboardSummary(Long hostelId) {
        hostelGuard.requirePermission(hostelId, "REPORT:VIEW");

        long totalRooms = roomRepository.countByHostelId(hostelId);
        long totalBeds = bedRepository.countByHostelId(hostelId);
        long availableBeds = bedRepository.countByHostelIdAndStatus(hostelId, InventoryStatus.AVAILABLE);
        long occupiedBeds = bedRepository.countByHostelIdAndStatus(hostelId, InventoryStatus.OCCUPIED);
        long reservedBeds = bedRepository.countByHostelIdAndStatus(hostelId, InventoryStatus.RESERVED);
        long maintenanceBeds = bedRepository.countByHostelIdAndStatus(hostelId, InventoryStatus.MAINTENANCE);

        YearMonth currentMonth = YearMonth.now(ZoneOffset.UTC);
        Instant monthStart = currentMonth.atDay(1).atStartOfDay(ZoneOffset.UTC).toInstant();
        Instant nextMonthStart = currentMonth.plusMonths(1).atDay(1).atStartOfDay(ZoneOffset.UTC).toInstant();

        BigDecimal monthlyCollections = paymentRepository.sumPostedBetween(hostelId, monthStart, nextMonthStart);
        BigDecimal outstanding = studentFeeRepository.sumOutstandingBalanceByHostelId(hostelId);

        return ReportDtos.DashboardSummary.builder()
                .hostelId(hostelId)
                .totalActiveStudents(studentRepository.countByHostelIdAndStatus(hostelId, StudentStatus.ACTIVE))
                .totalRooms(totalRooms)
                .totalBeds(totalBeds)
                .availableBeds(availableBeds)
                .occupiedBeds(occupiedBeds)
                .reservedBeds(reservedBeds)
                .maintenanceBeds(maintenanceBeds)
                .occupancyRatePercent(calcOccupancyPercent(occupiedBeds, totalBeds))
                .monthlyCollections(monthlyCollections != null ? monthlyCollections : BigDecimal.ZERO)
                .totalOutstandingFees(outstanding != null ? outstanding : BigDecimal.ZERO)
                .pendingAdmissions(admissionRepository.countByHostelIdAndStatus(hostelId, AdmissionStatus.PENDING))
                .build();
    }

    @Transactional(readOnly = true)
    public ReportDtos.OccupancyReport getOccupancyReport(Long hostelId) {
        hostelGuard.requirePermission(hostelId, "REPORT:VIEW");

        long totalRooms = roomRepository.countByHostelId(hostelId);
        long totalBeds = bedRepository.countByHostelId(hostelId);
        long availableBeds = bedRepository.countByHostelIdAndStatus(hostelId, InventoryStatus.AVAILABLE);
        long occupiedBeds = bedRepository.countByHostelIdAndStatus(hostelId, InventoryStatus.OCCUPIED);
        long reservedBeds = bedRepository.countByHostelIdAndStatus(hostelId, InventoryStatus.RESERVED);
        long maintenanceBeds = bedRepository.countByHostelIdAndStatus(hostelId, InventoryStatus.MAINTENANCE);

        return ReportDtos.OccupancyReport.builder()
                .hostelId(hostelId)
                .totalRooms(totalRooms)
                .totalBeds(totalBeds)
                .availableBeds(availableBeds)
                .occupiedBeds(occupiedBeds)
                .reservedBeds(reservedBeds)
                .maintenanceBeds(maintenanceBeds)
                .occupancyRatePercent(calcOccupancyPercent(occupiedBeds, totalBeds))
                .build();
    }

    @Transactional(readOnly = true)
    public ReportDtos.FeeCollectionReport getFeeCollectionReport(Long hostelId, LocalDate fromDate, LocalDate toDate) {
        hostelGuard.requirePermission(hostelId, "REPORT:VIEW");
        LocalDate from = fromDate != null ? fromDate : LocalDate.now(ZoneOffset.UTC).withDayOfMonth(1);
        LocalDate to = toDate != null ? toDate : LocalDate.now(ZoneOffset.UTC);

        Instant fromInstant = from.atStartOfDay(ZoneOffset.UTC).toInstant();
        Instant toInstant = to.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant();

        List<Payment> payments = paymentRepository.findByHostelIdAndStatusAndPaymentDateBetweenOrderByPaymentDateDesc(
                hostelId, PaymentStatus.POSTED, fromInstant, toInstant
        );
        BigDecimal total = payments.stream().map(Payment::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);

        return ReportDtos.FeeCollectionReport.builder()
                .hostelId(hostelId)
                .fromDate(from)
                .toDate(to)
                .paymentCount(payments.size())
                .totalCollected(total)
                .items(payments.stream().map(p -> ReportDtos.CollectionItem.builder()
                        .paymentId(p.getId())
                        .receiptNumber(p.getReceiptNumber())
                        .studentId(p.getStudentId())
                        .amount(p.getAmount())
                        .paymentMethod(p.getPaymentMethod().name())
                        .paymentDate(p.getPaymentDate())
                        .build()).toList())
                .build();
    }

    @Transactional(readOnly = true)
    public ReportDtos.OutstandingFeesReport getOutstandingFeesReport(Long hostelId) {
        hostelGuard.requirePermission(hostelId, "REPORT:VIEW");
        List<StudentFee> dues = studentFeeRepository.findByHostelIdAndStatusIn(
                hostelId, List.of(StudentFeeStatus.DUE, StudentFeeStatus.PARTIALLY_PAID)
        );
        BigDecimal total = dues.stream().map(StudentFee::getBalanceAmount).reduce(BigDecimal.ZERO, BigDecimal::add);

        return ReportDtos.OutstandingFeesReport.builder()
                .hostelId(hostelId)
                .dueInvoiceCount(dues.size())
                .totalOutstanding(total)
                .items(dues.stream().map(sf -> ReportDtos.OutstandingItem.builder()
                        .studentFeeId(sf.getId())
                        .invoiceNumber(sf.getInvoiceNumber())
                        .studentId(sf.getStudentId())
                        .dueDate(sf.getDueDate())
                        .netAmount(sf.getNetAmount())
                        .paidAmount(sf.getPaidAmount())
                        .balanceAmount(sf.getBalanceAmount())
                        .status(sf.getStatus().name())
                        .build()).toList())
                .build();
    }

    private double calcOccupancyPercent(long occupied, long total) {
        if (total == 0) return 0.0;
        return Math.round((occupied * 10000.0) / total) / 100.0;
    }
}
