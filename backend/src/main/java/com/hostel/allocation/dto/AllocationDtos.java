package com.hostel.allocation.dto;

import com.hostel.allocation.enums.AllocationStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

public class AllocationDtos {

    @Data
    public static class AllocateBedRequest {
        @NotNull(message = "Hostel id is required")
        private Long hostelId;

        @NotNull(message = "Admission id is required")
        private Long admissionId;

        @NotNull(message = "Bed id is required")
        private Long bedId;

        private LocalDate startDate = LocalDate.now();
        private boolean checkInNow = true;
        private String remarks;
    }

    @Data
    public static class TransferBedRequest {
        @NotNull(message = "New bed id is required")
        private Long newBedId;

        private LocalDate transferDate = LocalDate.now();
        private String reason;
    }

    @Data
    public static class CheckoutRequest {
        private LocalDate checkoutDate = LocalDate.now();
        private String remarks;
    }

    @Data
    public static class AllocationResponse {
        private Long id;
        private Long hostelId;
        private Long admissionId;
        private Long studentId;
        private Long roomId;
        private Long bedId;
        private LocalDate startDate;
        private LocalDate endDate;
        private AllocationStatus status;
        private String transferReason;
        private Long previousAllocationId;
    }
}
