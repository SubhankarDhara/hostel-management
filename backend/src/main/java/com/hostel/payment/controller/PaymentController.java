package com.hostel.payment.controller;

import com.hostel.common.response.ApiResponse;
import com.hostel.common.response.PageResponse;
import com.hostel.payment.dto.PaymentDtos;
import com.hostel.payment.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
@Tag(name = "Payments & Refunds", description = "Payment posting, receipts, partial payments, and refunds")
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Record a payment against a student fee invoice")
    public ApiResponse<PaymentDtos.PaymentResponse> recordPayment(@Valid @RequestBody PaymentDtos.RecordPaymentRequest request) {
        return ApiResponse.ok("Payment recorded", paymentService.recordPayment(request));
    }

    @PostMapping("/{id}/refund")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Process a refund against a payment")
    public ApiResponse<PaymentDtos.RefundResponse> refundPayment(
            @PathVariable Long id,
            @Valid @RequestBody PaymentDtos.RefundRequest request
    ) {
        return ApiResponse.ok("Refund processed", paymentService.refundPayment(id, request));
    }

    @GetMapping
    @Operation(summary = "List payments for a hostel")
    public ApiResponse<PageResponse<PaymentDtos.PaymentResponse>> listPayments(
            @RequestParam Long hostelId,
            @RequestParam(required = false) Long studentId,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        return ApiResponse.ok(paymentService.listPayments(hostelId, studentId, pageable));
    }

    @GetMapping("/{id}/receipt")
    @Operation(summary = "Get payment receipt details")
    public ApiResponse<PaymentDtos.PaymentResponse> getReceipt(@PathVariable Long id) {
        return ApiResponse.ok(paymentService.getPaymentReceipt(id));
    }
}
