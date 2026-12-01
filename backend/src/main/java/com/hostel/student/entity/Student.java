package com.hostel.student.entity;

import com.hostel.common.audit.BaseAuditEntity;
import com.hostel.student.enums.Gender;
import com.hostel.student.enums.StudentStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "students")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Student extends BaseAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "hostel_id", nullable = false)
    private Long hostelId;

    @Column(name = "user_id")
    private Long userId;

    @Column(name = "student_code", nullable = false, length = 50)
    private String studentCode;

    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 100)
    private String lastName;

    @Enumerated(EnumType.STRING)
    @Column(name = "gender", nullable = false, length = 20)
    private Gender gender;

    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;

    @Column(name = "email", length = 150)
    private String email;

    @Column(name = "phone", nullable = false, length = 30)
    private String phone;

    @Column(name = "national_id_number", length = 100)
    private String nationalIdNumber;

    @Column(name = "institution_name", length = 200)
    private String institutionName;

    @Column(name = "course_name", length = 150)
    private String courseName;

    @Column(name = "academic_year", length = 50)
    private String academicYear;

    @Column(name = "permanent_address", length = 500)
    private String permanentAddress;

    @Column(name = "photo_url", length = 500)
    private String photoUrl;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private StudentStatus status = StudentStatus.ACTIVE;
}
