package com.hostel.hostel.dto;

import com.hostel.hostel.enums.HostelType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

public class HostelDtos {

    @Data
    public static class CreateHostelRequest {
        private Long organizationId = 1L;

        @NotBlank(message = "Hostel code is required")
        private String code;

        @NotBlank(message = "Hostel name is required")
        private String name;

        @NotNull(message = "Hostel type is required")
        private HostelType hostelType;

        private String address;
        private String city;
        private String state;
        private String postalCode;
        private String phone;
        @Email
        private String email;
        private String facilities;
    }

    @Data
    public static class UpdateHostelRequest {
        private String name;
        private HostelType hostelType;
        private String address;
        private String city;
        private String state;
        private String postalCode;
        private String phone;
        @Email
        private String email;
        private String facilities;
        private String status;
    }

    @Data
    public static class HostelResponse {
        private Long id;
        private Long organizationId;
        private String code;
        private String name;
        private HostelType hostelType;
        private String address;
        private String city;
        private String state;
        private String postalCode;
        private String phone;
        private String email;
        private String facilities;
        private String status;
    }

    @Data
    public static class UpsertSettingRequest {
        @NotBlank(message = "Setting key is required")
        private String settingKey;
        private String settingValue;
        private String description;
    }

    @Data
    public static class SettingResponse {
        private Long id;
        private Long hostelId;
        private String settingKey;
        private String settingValue;
        private String description;
    }
}
