package com.hostel.payment;

import com.hostel.common.audit.AuditLogService;
import com.hostel.common.exception.BusinessRuleException;
import com.hostel.fee.entity.StudentFee;
import com.hostel.fee.enums.StudentFeeStatus;
import com.hostel.fee.repository.StudentFeeRepository;
import com.hostel.fee.service.FeeService;
import com.hostel.payment.dto.PaymentDtos;
import com.hostel.payment.entity.Payment;
import com.hostel.payment.entity.PaymentTransaction;
import com.hostel.payment.enums.PaymentMethod;
import com.hostel.payment.repository.PaymentRepository;
import com.hostel.payment.repository.PaymentTransactionRepository;
import com.hostel.payment.repository.RefundRepository;
import com.hostel.payment.service.PaymentService;
import com.hostel.security.HostelAccessGuard;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock private PaymentRepository paymentRepository;
    @Mock private PaymentTransactionRepository transactionRepository;
    @Mock private RefundRepository refundRepository;
    @Mock private StudentFeeRepository studentFeeRepository;
    @Mock private HostelAccessGuard hostelGuard;
    @Mock private AuditLogService auditLogService;

    @InjectMocks
    private PaymentService paymentService;

    @Test
    void partialPaymentUpdatesPaidAndBalanceAndMarksPartiallyPaid() {
        StudentFee fee = StudentFee.builder()
                .id(50L).hostelId(1L).studentId(10L).feeTypeId(2L)
                .invoiceNumber("INV-1").dueDate(LocalDate.now())
                .baseAmount(new BigDecimal("5000.00"))
                .discountAmount(BigDecimal.ZERO)
                .penaltyAmount(BigDecimal.ZERO)
                .netAmount(new BigDecimal("5000.00"))
                .paidAmount(BigDecimal.ZERO)
                .balanceAmount(new BigDecimal("5000.00"))
                .status(StudentFeeStatus.DUE)
                .build();

        when(studentFeeRepository.findByIdForUpdate(50L)).thenReturn(Optional.of(fee));
        when(paymentRepository.save(any(Payment.class))).thenAnswer(inv -> {
            Payment p = inv.getArgument(0);
            p.setId(77L);
            return p;
        });

        PaymentDtos.RecordPaymentRequest req = new PaymentDtos.RecordPaymentRequest();
        req.setHostelId(1L);
        req.setStudentFeeId(50L);
        req.setAmount(new BigDecimal("2000.00"));
        req.setPaymentMethod(PaymentMethod.UPI);

        PaymentDtos.PaymentResponse resp = paymentService.recordPayment(req);

        assertEquals(new BigDecimal("3000.00"), resp.getUpdatedFeeBalance());
        assertEquals(StudentFeeStatus.PARTIALLY_PAID, resp.getUpdatedFeeStatus());
        assertEquals(new BigDecimal("2000.00"), fee.getPaidAmount());
        verify(transactionRepository).save(any(PaymentTransaction.class));
    }

    @Test
    void paymentExceedingBalanceThrowsBusinessRuleException() {
        StudentFee fee = StudentFee.builder()
                .id(50L).hostelId(1L).studentId(10L).feeTypeId(2L)
                .invoiceNumber("INV-1").dueDate(LocalDate.now())
                .baseAmount(new BigDecimal("5000.00"))
                .netAmount(new BigDecimal("5000.00"))
                .paidAmount(new BigDecimal("4000.00"))
                .balanceAmount(new BigDecimal("1000.00"))
                .status(StudentFeeStatus.PARTIALLY_PAID)
                .build();

        when(studentFeeRepository.findByIdForUpdate(50L)).thenReturn(Optional.of(fee));

        PaymentDtos.RecordPaymentRequest req = new PaymentDtos.RecordPaymentRequest();
        req.setHostelId(1L);
        req.setStudentFeeId(50L);
        req.setAmount(new BigDecimal("1500.00"));
        req.setPaymentMethod(PaymentMethod.CASH);

        assertThrows(BusinessRuleException.class, () -> paymentService.recordPayment(req));
        verify(paymentRepository, never()).save(any());
    }

    @Test
    void calculateNetAppliesDiscountAndPenaltyCorrectly() {
        BigDecimal net = FeeService.calculateNet(
                new BigDecimal("5000.00"),
                new BigDecimal("500.00"),
                new BigDecimal("250.00")
        );
        assertEquals(new BigDecimal("4750.00"), net);
        assertThrows(BusinessRuleException.class, () -> FeeService.calculateNet(
                new BigDecimal("1000.00"), new BigDecimal("1500.00"), BigDecimal.ZERO
        ));
    }
}
