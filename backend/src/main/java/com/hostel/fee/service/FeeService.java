package com.hostel.fee.service;

import com.hostel.allocation.entity.RoomAllocation;
import com.hostel.allocation.enums.AllocationStatus;
import com.hostel.allocation.repository.RoomAllocationRepository;
import com.hostel.common.audit.AuditLogService;
import com.hostel.common.exception.BusinessRuleException;
import com.hostel.common.exception.ConflictException;
import com.hostel.common.exception.ResourceNotFoundException;
import com.hostel.common.response.PageResponse;
import com.hostel.fee.dto.FeeDtos;
import com.hostel.fee.entity.FeeStructure;
import com.hostel.fee.entity.FeeType;
import com.hostel.fee.entity.StudentFee;
import com.hostel.fee.enums.StudentFeeStatus;
import com.hostel.fee.repository.FeeStructureRepository;
import com.hostel.fee.repository.FeeTypeRepository;
import com.hostel.fee.repository.StudentFeeRepository;
import com.hostel.hostel.repository.HostelRepository;
import com.hostel.room.entity.Room;
import com.hostel.room.repository.RoomRepository;
import com.hostel.security.HostelAccessGuard;
import com.hostel.student.entity.Student;
import com.hostel.student.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FeeService {

    private final FeeTypeRepository feeTypeRepository;
    private final FeeStructureRepository feeStructureRepository;
    private final StudentFeeRepository studentFeeRepository;
    private final HostelRepository hostelRepository;
    private final StudentRepository studentRepository;
    private final RoomAllocationRepository allocationRepository;
    private final RoomRepository roomRepository;
    private final HostelAccessGuard hostelGuard;
    private final AuditLogService auditLogService;

    @Transactional
    public FeeDtos.FeeTypeResponse createFeeType(FeeDtos.CreateFeeTypeRequest req) {
        hostelGuard.requirePermission(req.getHostelId(), "FEE:CREATE");
        if (!hostelRepository.existsById(req.getHostelId())) {
            throw new ResourceNotFoundException("Hostel", req.getHostelId());
        }
        String code = req.getCode().trim().toUpperCase();
        if (feeTypeRepository.existsByHostelIdAndCodeIgnoreCase(req.getHostelId(), code)) {
            throw new ConflictException("Fee type code already exists: " + code);
        }
        FeeType ft = FeeType.builder()
                .hostelId(req.getHostelId())
                .code(code)
                .name(req.getName().trim())
                .category(req.getCategory())
                .description(req.getDescription())
                .active(true)
                .build();
        return toFeeTypeResponse(feeTypeRepository.save(ft));
    }

    @Transactional(readOnly = true)
    public List<FeeDtos.FeeTypeResponse> listFeeTypes(Long hostelId) {
        hostelGuard.requirePermission(hostelId, "FEE:VIEW");
        return feeTypeRepository.findByHostelIdAndActiveTrue(hostelId)
                .stream().map(this::toFeeTypeResponse).toList();
    }

    @Transactional
    public FeeDtos.FeeStructureResponse createFeeStructure(FeeDtos.CreateFeeStructureRequest req) {
        hostelGuard.requirePermission(req.getHostelId(), "FEE:CREATE");
        FeeType feeType = feeTypeRepository.findById(req.getFeeTypeId())
                .orElseThrow(() -> new ResourceNotFoundException("FeeType", req.getFeeTypeId()));
        if (!feeType.getHostelId().equals(req.getHostelId())) {
            throw new BusinessRuleException("Fee type does not belong to hostel id: " + req.getHostelId());
        }
        FeeStructure fs = FeeStructure.builder()
                .hostelId(req.getHostelId())
                .feeTypeId(req.getFeeTypeId())
                .roomType(req.getRoomType())
                .billingCycle(req.getBillingCycle())
                .amount(money(req.getAmount()))
                .effectiveFrom(req.getEffectiveFrom())
                .effectiveTo(req.getEffectiveTo())
                .active(true)
                .build();
        return toFeeStructureResponse(feeStructureRepository.save(fs));
    }

    @Transactional(readOnly = true)
    public List<FeeDtos.FeeStructureResponse> listFeeStructures(Long hostelId) {
        hostelGuard.requirePermission(hostelId, "FEE:VIEW");
        return feeStructureRepository.findByHostelIdAndActiveTrue(hostelId)
                .stream().map(this::toFeeStructureResponse).toList();
    }

    @Transactional
    public FeeDtos.StudentFeeResponse createStudentFee(FeeDtos.CreateStudentFeeRequest req) {
        hostelGuard.requirePermission(req.getHostelId(), "FEE:CREATE");
        Student student = studentRepository.findById(req.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("Student", req.getStudentId()));
        if (!student.getHostelId().equals(req.getHostelId())) {
            throw new BusinessRuleException("Student does not belong to hostel id: " + req.getHostelId());
        }
        FeeType feeType = feeTypeRepository.findById(req.getFeeTypeId())
                .orElseThrow(() -> new ResourceNotFoundException("FeeType", req.getFeeTypeId()));
        if (!feeType.getHostelId().equals(req.getHostelId())) {
            throw new BusinessRuleException("Fee type does not belong to hostel id: " + req.getHostelId());
        }

        String invoiceNum = (req.getInvoiceNumber() != null && !req.getInvoiceNumber().isBlank())
                ? req.getInvoiceNumber().trim().toUpperCase()
                : generateInvoiceNumber(req.getHostelId());
        if (studentFeeRepository.existsByHostelIdAndInvoiceNumberIgnoreCase(req.getHostelId(), invoiceNum)) {
            throw new ConflictException("Invoice number already exists: " + invoiceNum);
        }

        BigDecimal base = money(req.getBaseAmount());
        BigDecimal discount = money(req.getDiscountAmount() != null ? req.getDiscountAmount() : BigDecimal.ZERO);
        BigDecimal penalty = money(req.getPenaltyAmount() != null ? req.getPenaltyAmount() : BigDecimal.ZERO);
        BigDecimal net = calculateNet(base, discount, penalty);

        StudentFee sf = StudentFee.builder()
                .hostelId(req.getHostelId())
                .studentId(req.getStudentId())
                .admissionId(req.getAdmissionId())
                .feeTypeId(req.getFeeTypeId())
                .invoiceNumber(invoiceNum)
                .billingMonth(req.getBillingMonth())
                .dueDate(req.getDueDate())
                .baseAmount(base)
                .discountAmount(discount)
                .penaltyAmount(penalty)
                .netAmount(net)
                .paidAmount(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP))
                .balanceAmount(net)
                .status(net.compareTo(BigDecimal.ZERO) == 0 ? StudentFeeStatus.PAID : StudentFeeStatus.DUE)
                .remarks(req.getRemarks())
                .build();
        sf = studentFeeRepository.save(sf);
        auditLogService.log(sf.getHostelId(), "FEE", "CREATE", "StudentFee", sf.getId(),
                "Created fee invoice " + sf.getInvoiceNumber() + " amount " + sf.getNetAmount());
        return toStudentFeeResponse(sf);
    }

    @Transactional
    public FeeDtos.MonthlyGenerationSummary generateMonthlyRentFees(FeeDtos.GenerateMonthlyFeesRequest req) {
        hostelGuard.requirePermission(req.getHostelId(), "FEE:CREATE");
        FeeType feeType = feeTypeRepository.findById(req.getFeeTypeId())
                .orElseThrow(() -> new ResourceNotFoundException("FeeType", req.getFeeTypeId()));
        if (!feeType.getHostelId().equals(req.getHostelId())) {
            throw new BusinessRuleException("Fee type does not belong to hostel id: " + req.getHostelId());
        }

        List<RoomAllocation> activeAllocations = allocationRepository
                .findByHostelIdAndStatus(req.getHostelId(), AllocationStatus.ACTIVE, Pageable.unpaged())
                .getContent();

        int generated = 0;
        int skipped = 0;
        for (RoomAllocation alloc : activeAllocations) {
            boolean alreadyExists = studentFeeRepository.existsByHostelIdAndStudentIdAndFeeTypeIdAndBillingMonth(
                    req.getHostelId(), alloc.getStudentId(), req.getFeeTypeId(), req.getBillingMonth()
            );
            if (alreadyExists) {
                skipped++;
                continue;
            }
            Room room = roomRepository.findById(alloc.getRoomId()).orElse(null);
            BigDecimal rent = room != null ? money(room.getMonthlyRent()) : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
            if (rent.compareTo(BigDecimal.ZERO) <= 0) {
                skipped++;
                continue;
            }
            StudentFee sf = StudentFee.builder()
                    .hostelId(req.getHostelId())
                    .studentId(alloc.getStudentId())
                    .admissionId(alloc.getAdmissionId())
                    .feeTypeId(req.getFeeTypeId())
                    .invoiceNumber(generateInvoiceNumber(req.getHostelId()))
                    .billingMonth(req.getBillingMonth())
                    .dueDate(req.getDueDate())
                    .baseAmount(rent)
                    .discountAmount(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP))
                    .penaltyAmount(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP))
                    .netAmount(rent)
                    .paidAmount(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP))
                    .balanceAmount(rent)
                    .status(StudentFeeStatus.DUE)
                    .remarks("Monthly rent for " + req.getBillingMonth())
                    .build();
            studentFeeRepository.save(sf);
            generated++;
        }

        FeeDtos.MonthlyGenerationSummary summary = new FeeDtos.MonthlyGenerationSummary();
        summary.setBillingMonth(req.getBillingMonth());
        summary.setGeneratedCount(generated);
        summary.setSkippedCount(skipped);
        return summary;
    }

    @Transactional
    public FeeDtos.StudentFeeResponse adjustStudentFee(Long id, FeeDtos.AdjustStudentFeeRequest req) {
        StudentFee sf = studentFeeRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("StudentFee", id));
        hostelGuard.requirePermission(sf.getHostelId(), "FEE:EDIT");

        BigDecimal discount = req.getDiscountAmount() != null ? money(req.getDiscountAmount()) : sf.getDiscountAmount();
        BigDecimal penalty = req.getPenaltyAmount() != null ? money(req.getPenaltyAmount()) : sf.getPenaltyAmount();
        BigDecimal net = calculateNet(sf.getBaseAmount(), discount, penalty);
        if (net.compareTo(sf.getPaidAmount()) < 0) {
            throw new BusinessRuleException("Adjusted net amount cannot be less than already paid amount");
        }

        sf.setDiscountAmount(discount);
        sf.setPenaltyAmount(penalty);
        sf.setNetAmount(net);
        BigDecimal balance = net.subtract(sf.getPaidAmount()).setScale(2, RoundingMode.HALF_UP);
        sf.setBalanceAmount(balance);
        if (balance.compareTo(BigDecimal.ZERO) == 0) {
            sf.setStatus(StudentFeeStatus.PAID);
        } else if (sf.getPaidAmount().compareTo(BigDecimal.ZERO) > 0) {
            sf.setStatus(StudentFeeStatus.PARTIALLY_PAID);
        } else {
            sf.setStatus(StudentFeeStatus.DUE);
        }
        if (req.getRemarks() != null) {
            sf.setRemarks(req.getRemarks());
        }
        return toStudentFeeResponse(studentFeeRepository.save(sf));
    }

    @Transactional(readOnly = true)
    public PageResponse<FeeDtos.StudentFeeResponse> listStudentFees(
            Long hostelId, Long studentId, StudentFeeStatus status, Pageable pageable
    ) {
        hostelGuard.requirePermission(hostelId, "FEE:VIEW");
        Page<StudentFee> page = studentFeeRepository.findFiltered(hostelId, studentId, status, pageable);
        return PageResponse.from(page.map(this::toStudentFeeResponse));
    }

    public static BigDecimal calculateNet(BigDecimal base, BigDecimal discount, BigDecimal penalty) {
        BigDecimal net = base.subtract(discount).add(penalty).setScale(2, RoundingMode.HALF_UP);
        if (net.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessRuleException("Discount cannot exceed base amount plus penalty");
        }
        return net;
    }

    public static BigDecimal money(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }

    private String generateInvoiceNumber(Long hostelId) {
        return "INV-H" + hostelId + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    private FeeDtos.FeeTypeResponse toFeeTypeResponse(FeeType ft) {
        FeeDtos.FeeTypeResponse dto = new FeeDtos.FeeTypeResponse();
        dto.setId(ft.getId());
        dto.setHostelId(ft.getHostelId());
        dto.setCode(ft.getCode());
        dto.setName(ft.getName());
        dto.setCategory(ft.getCategory());
        dto.setDescription(ft.getDescription());
        dto.setActive(ft.isActive());
        return dto;
    }

    private FeeDtos.FeeStructureResponse toFeeStructureResponse(FeeStructure fs) {
        FeeDtos.FeeStructureResponse dto = new FeeDtos.FeeStructureResponse();
        dto.setId(fs.getId());
        dto.setHostelId(fs.getHostelId());
        dto.setFeeTypeId(fs.getFeeTypeId());
        dto.setRoomType(fs.getRoomType());
        dto.setBillingCycle(fs.getBillingCycle());
        dto.setAmount(fs.getAmount());
        dto.setEffectiveFrom(fs.getEffectiveFrom());
        dto.setEffectiveTo(fs.getEffectiveTo());
        dto.setActive(fs.isActive());
        return dto;
    }

    private FeeDtos.StudentFeeResponse toStudentFeeResponse(StudentFee sf) {
        FeeDtos.StudentFeeResponse dto = new FeeDtos.StudentFeeResponse();
        dto.setId(sf.getId());
        dto.setHostelId(sf.getHostelId());
        dto.setStudentId(sf.getStudentId());
        dto.setAdmissionId(sf.getAdmissionId());
        dto.setFeeTypeId(sf.getFeeTypeId());
        dto.setInvoiceNumber(sf.getInvoiceNumber());
        dto.setBillingMonth(sf.getBillingMonth());
        dto.setDueDate(sf.getDueDate());
        dto.setBaseAmount(sf.getBaseAmount());
        dto.setDiscountAmount(sf.getDiscountAmount());
        dto.setPenaltyAmount(sf.getPenaltyAmount());
        dto.setNetAmount(sf.getNetAmount());
        dto.setPaidAmount(sf.getPaidAmount());
        dto.setBalanceAmount(sf.getBalanceAmount());
        dto.setStatus(sf.getStatus());
        dto.setRemarks(sf.getRemarks());
        return dto;
    }
}
