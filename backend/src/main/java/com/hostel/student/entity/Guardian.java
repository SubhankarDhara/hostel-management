package com.hostel.student.entity;

import com.hostel.common.audit.BaseAuditEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "guardians")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Guardian extends BaseAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "hostel_id", nullable = false)
    private Long hostelId;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "full_name", nullable = false, length = 150)
    private String fullName;

    @Column(name = "relationship", nullable = false, length = 50)
    private String relationship;

    @Column(name = "phone", nullable = false, length = 30)
    private String phone;

    @Column(name = "alternate_phone", length = 30)
    private String alternatePhone;

    @Column(name = "email", length = 150)
    private String email;

    @Column(name = "occupation", length = 100)
    private String occupation;

    @Column(name = "address", length = 500)
    private String address;

    @Builder.Default
    @Column(name = "emergency_contact", nullable = false)
    private boolean emergencyContact = true;
}
