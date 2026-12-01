package com.hostel.building.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

public class BuildingDtos {

    @Data
    public static class CreateBuildingRequest {
        @NotNull(message = "Hostel id is required")
        private Long hostelId;

        @NotBlank(message = "Building code is required")
        private String code;

        @NotBlank(message = "Building name is required")
        private String name;

        @Min(1)
        private int totalFloors = 1;

        private String description;
    }

    @Data
    public static class BuildingResponse {
        private Long id;
        private Long hostelId;
        private String code;
        private String name;
        private int totalFloors;
        private String description;
        private String status;
    }

    @Data
    public static class CreateFloorRequest {
        @NotNull(message = "Hostel id is required")
        private Long hostelId;

        @NotNull(message = "Building id is required")
        private Long buildingId;

        @NotNull(message = "Floor number is required")
        private Integer floorNumber;

        @NotBlank(message = "Floor name is required")
        private String name;
    }

    @Data
    public static class FloorResponse {
        private Long id;
        private Long hostelId;
        private Long buildingId;
        private int floorNumber;
        private String name;
        private String status;
    }
}
