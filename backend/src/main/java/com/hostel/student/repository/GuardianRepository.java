package com.hostel.student.repository;

import com.hostel.student.entity.Guardian;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GuardianRepository extends JpaRepository<Guardian, Long> {
    List<Guardian> findByStudentId(Long studentId);
}
