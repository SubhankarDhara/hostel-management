package com.hostel.room.dto;

import com.hostel.room.enums.InventoryStatus;
import com.hostel.room.enums.RoomType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

public class RoomDtos {

    @Data
    public static class CreateRoomRequest {
        @NotNull(message = "Hostel id is required")
        private Long hostelId;

        @NotNull(message = "Building id is required")
        private Long buildingId;

        @NotNull(message = "Floor id is required")
        private Long floorId;

        @NotBlank(message = "Room number is required")
        private String roomNumber;

        @NotNull(message = "Room type is required")
        private RoomType roomType;

        @Min(1)
        private int capacity = 1;

        @NotNull
        @DecimalMin("0.00")
        private BigDecimal monthlyRent = BigDecimal.ZERO;

        private boolean acAvailable = false;
        private boolean attachedBath = false;
        private boolean autoCreateBeds = true;
        private String remarks;
    }

    @Data
    public static class CreateBedRequest {
        @NotNull(message = "Hostel id is required")
        private Long hostelId;

        @NotNull(message = "Room id is required")
        private Long roomId;

        @NotBlank(message = "Bed code is required")
        private String bedCode;

        private String remarks;
    }

    @Data
    public static class UpdateBedStatusRequest {
        @NotNull(message = "Status is required")
        private InventoryStatus status;
        private String remarks;
    }

    @Data
    public static class BedResponse {
        private Long id;
        private Long hostelId;
        private Long roomId;
        private String roomNumber;
        private RoomType roomType;
        private BigDecimal monthlyRent;
        private String bedCode;
        private InventoryStatus status;
        private String remarks;
    }

    @Data
    public static class RoomResponse {
        private Long id;
        private Long hostelId;
        private Long buildingId;
        private Long floorId;
        private String roomNumber;
        private RoomType roomType;
        private int capacity;
        private BigDecimal monthlyRent;
        private boolean acAvailable;
        private boolean attachedBath;
        private InventoryStatus status;
        private String remarks;
        private List<BedResponse> beds;
    }
}
