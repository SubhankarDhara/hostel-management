package com.hostel.payment.service;

import com.hostel.common.audit.AuditLogService;
import com.hostel.common.exception.BusinessRuleException;
import com.hostel.common.exception.ResourceNotFoundException;
import com.hostel.common.response.PageResponse;
import com.hostel.fee.entity.StudentFee;
import com.hostel.fee.enums.StudentFeeStatus;
import com.hostel.fee.repository.StudentFeeRepository;
import com.hostel.fee.service.FeeService;
import com.hostel.payment.dto.PaymentDtos;
import com.hostel.payment.entity.Payment;
import com.hostel.payment.entity.PaymentTransaction;
import com.hostel.payment.entity.Refund;
import com.hostel.payment.enums.PaymentStatus;
import com.hostel.payment.enums.RefundStatus;
import com.hostel.payment.enums.TransactionType;
import com.hostel.payment.repository.PaymentRepository;
import com.hostel.payment.repository.PaymentTransactionRepository;
import com.hostel.payment.repository.RefundRepository;
import com.hostel.security.HostelAccessGuard;
import com.hostel.security.SecurityContextUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final PaymentTransactionRepository transactionRepository;
    private final RefundRepository refundRepository;
    private final StudentFeeRepository studentFeeRepository;
    private final HostelAccessGuard hostelGuard;
    private final AuditLogService auditLogService;

    @Transactional
    public PaymentDtos.PaymentResponse recordPayment(PaymentDtos.RecordPaymentRequest req) {
        hostelGuard.requirePermission(req.getHostelId(), "PAYMENT:CREATE");

        StudentFee fee = studentFeeRepository.findByIdForUpdate(req.getStudentFeeId())
                .orElseThrow(() -> new ResourceNotFoundException("StudentFee", req.getStudentFeeId()));

        if (!fee.getHostelId().equals(req.getHostelId())) {
            throw new BusinessRuleException("Fee record does not belong to hostel id: " + req.getHostelId());
        }
        if (fee.getStatus() == StudentFeeStatus.PAID
                || fee.getStatus() == StudentFeeStatus.WAIVED
                || fee.getStatus() == StudentFeeStatus.CANCELLED) {
            throw new BusinessRuleException("Fee record cannot accept payments in status: " + fee.getStatus());
        }

        BigDecimal amount = FeeService.money(req.getAmount());
        if (amount.compareTo(fee.getBalanceAmount()) > 0) {
            throw new BusinessRuleException("Payment amount (" + amount + ") exceeds outstanding balance (" + fee.getBalanceAmount() + ")");
        }

        String receiptNumber = "RCPT-H" + req.getHostelId() + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Payment payment = Payment.builder()
                .hostelId(req.getHostelId())
                .studentId(fee.getStudentId())
                .studentFeeId(fee.getId())
                .receiptNumber(receiptNumber)
                .amount(amount)
                .paymentMethod(req.getPaymentMethod())
                .transactionReference(req.getTransactionReference())
                .paymentDate(Instant.now())
                .status(PaymentStatus.POSTED)
                .remarks(req.getRemarks())
                .collectedBy(SecurityContextUtils.getCurrentUserIdOrNull())
                .build();
        payment = paymentRepository.save(payment);

        transactionRepository.save(PaymentTransaction.builder()
                .hostelId(payment.getHostelId())
                .paymentId(payment.getId())
                .transactionType(TransactionType.CREDIT)
                .amount(amount)
                .gatewayReference(req.getTransactionReference())
                .status("SUCCESS")
                .build());

        BigDecimal newPaid = fee.getPaidAmount().add(amount).setScale(2, RoundingMode.HALF_UP);
        BigDecimal newBalance = fee.getNetAmount().subtract(newPaid).setScale(2, RoundingMode.HALF_UP);
        fee.setPaidAmount(newPaid);
        fee.setBalanceAmount(newBalance);
        fee.setStatus(newBalance.compareTo(BigDecimal.ZERO) == 0 ? StudentFeeStatus.PAID : StudentFeeStatus.PARTIALLY_PAID);
        studentFeeRepository.save(fee);

        auditLogService.log(payment.getHostelId(), "PAYMENT", "CREATE", "Payment", payment.getId(),
                "Recorded payment " + receiptNumber + " amount " + amount + " for invoice " + fee.getInvoiceNumber());

        return toResponse(payment, fee.getBalanceAmount(), fee.getStatus());
    }

    @Transactional
    public PaymentDtos.RefundResponse refundPayment(Long paymentId, PaymentDtos.RefundRequest req) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment", paymentId));
        hostelGuard.requirePermission(payment.getHostelId(), "PAYMENT:APPROVE");

        if (payment.getStatus() == PaymentStatus.REVERSED) {
            throw new BusinessRuleException("Cannot refund a reversed payment");
        }
        BigDecimal alreadyRefunded = refundRepository.sumCompletedRefundsForPayment(paymentId);
        BigDecimal refundAmount = FeeService.money(req.getAmount());
        if (alreadyRefunded.add(refundAmount).compareTo(payment.getAmount()) > 0) {
            throw new BusinessRuleException("Total refund exceeds original payment amount");
        }

        String refundNumber = "RFND-H" + payment.getHostelId() + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Refund refund = Refund.builder()
                .hostelId(payment.getHostelId())
                .studentId(payment.getStudentId())
                .paymentId(payment.getId())
                .refundNumber(refundNumber)
                .amount(refundAmount)
                .refundMethod(req.getRefundMethod())
                .reason(req.getReason().trim())
                .status(RefundStatus.COMPLETED)
                .refundDate(Instant.now())
                .processedBy(SecurityContextUtils.getCurrentUserIdOrNull())
                .build();
        refund = refundRepository.save(refund);

        transactionRepository.save(PaymentTransaction.builder()
                .hostelId(payment.getHostelId())
                .paymentId(payment.getId())
                .transactionType(TransactionType.REFUND)
                .amount(refundAmount)
                .status("SUCCESS")
                .build());

        if (alreadyRefunded.add(refundAmount).compareTo(payment.getAmount()) == 0) {
            payment.setStatus(PaymentStatus.REFUNDED);
            paymentRepository.save(payment);
        }

        auditLogService.log(payment.getHostelId(), "PAYMENT", "REFUND", "Refund", refund.getId(),
                "Processed refund " + refundNumber + " amount " + refundAmount);

        return toRefundResponse(refund);
    }

    @Transactional(readOnly = true)
    public PageResponse<PaymentDtos.PaymentResponse> listPayments(Long hostelId, Long studentId, Pageable pageable) {
        hostelGuard.requirePermission(hostelId, "PAYMENT:VIEW");
        Page<Payment> page = paymentRepository.findFiltered(hostelId, studentId, pageable);
        return PageResponse.from(page.map(p -> toResponse(p, null, null)));
    }

    @Transactional(readOnly = true)
    public PaymentDtos.PaymentResponse getPaymentReceipt(Long paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment", paymentId));
        hostelGuard.requirePermission(payment.getHostelId(), "PAYMENT:VIEW");
        StudentFee fee = studentFeeRepository.findById(payment.getStudentFeeId()).orElse(null);
        return toResponse(payment, fee != null ? fee.getBalanceAmount() : null, fee != null ? fee.getStatus() : null);
    }

    private PaymentDtos.PaymentResponse toResponse(Payment p, BigDecimal updatedBalance, StudentFeeStatus updatedStatus) {
        PaymentDtos.PaymentResponse dto = new PaymentDtos.PaymentResponse();
        dto.setId(p.getId());
        dto.setHostelId(p.getHostelId());
        dto.setStudentId(p.getStudentId());
        dto.setStudentFeeId(p.getStudentFeeId());
        dto.setReceiptNumber(p.getReceiptNumber());
        dto.setAmount(p.getAmount());
        dto.setPaymentMethod(p.getPaymentMethod());
        dto.setTransactionReference(p.getTransactionReference());
        dto.setPaymentDate(p.getPaymentDate());
        dto.setStatus(p.getStatus());
        dto.setRemarks(p.getRemarks());
        dto.setUpdatedFeeBalance(updatedBalance);
        dto.setUpdatedFeeStatus(updatedStatus);
        return dto;
    }

    private PaymentDtos.RefundResponse toRefundResponse(Refund r) {
        PaymentDtos.RefundResponse dto = new PaymentDtos.RefundResponse();
        dto.setId(r.getId());
        dto.setHostelId(r.getHostelId());
        dto.setStudentId(r.getStudentId());
        dto.setPaymentId(r.getPaymentId());
        dto.setRefundNumber(r.getRefundNumber());
        dto.setAmount(r.getAmount());
        dto.setRefundMethod(r.getRefundMethod());
        dto.setReason(r.getReason());
        dto.setStatus(r.getStatus());
        dto.setRefundDate(r.getRefundDate());
        return dto;
    }
}
