package com.hostel.student.dto;

import com.hostel.student.enums.Gender;
import com.hostel.student.enums.StudentStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

public class StudentDtos {

    @Data
    public static class GuardianRequest {
        @NotBlank(message = "Guardian full name is required")
        private String fullName;
        @NotBlank(message = "Relationship is required")
        private String relationship;
        @NotBlank(message = "Guardian phone is required")
        private String phone;
        private String alternatePhone;
        @Email
        private String email;
        private String occupation;
        private String address;
        private boolean emergencyContact = true;
    }

    @Data
    public static class CreateStudentRequest {
        @NotNull(message = "Hostel id is required")
        private Long hostelId;

        private Long userId;

        @NotBlank(message = "Student code is required")
        private String studentCode;

        @NotBlank(message = "First name is required")
        private String firstName;

        @NotBlank(message = "Last name is required")
        private String lastName;

        @NotNull(message = "Gender is required")
        private Gender gender;

        private LocalDate dateOfBirth;
        @Email
        private String email;

        @NotBlank(message = "Phone is required")
        private String phone;

        private String nationalIdNumber;
        private String institutionName;
        private String courseName;
        private String academicYear;
        private String permanentAddress;
        private String photoUrl;

        @Valid
        private List<GuardianRequest> guardians;
    }

    @Data
    public static class UpdateStudentRequest {
        private String firstName;
        private String lastName;
        private LocalDate dateOfBirth;
        @Email
        private String email;
        private String phone;
        private String nationalIdNumber;
        private String institutionName;
        private String courseName;
        private String academicYear;
        private String permanentAddress;
        private String photoUrl;
        private StudentStatus status;
    }

    @Data
    public static class GuardianResponse {
        private Long id;
        private String fullName;
        private String relationship;
        private String phone;
        private String alternatePhone;
        private String email;
        private String occupation;
        private String address;
        private boolean emergencyContact;
    }

    @Data
    public static class StudentResponse {
        private Long id;
        private Long hostelId;
        private Long userId;
        private String studentCode;
        private String firstName;
        private String lastName;
        private Gender gender;
        private LocalDate dateOfBirth;
        private String email;
        private String phone;
        private String nationalIdNumber;
        private String institutionName;
        private String courseName;
        private String academicYear;
        private String permanentAddress;
        private String photoUrl;
        private StudentStatus status;
        private List<GuardianResponse> guardians;
    }
}
