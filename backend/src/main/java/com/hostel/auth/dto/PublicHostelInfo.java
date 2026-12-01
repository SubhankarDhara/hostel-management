package com.hostel.auth.dto;

import com.hostel.hostel.enums.HostelType;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PublicHostelInfo {
    private Long id;
    private String code;
    private String name;
    private HostelType hostelType;
    private String city;
}
