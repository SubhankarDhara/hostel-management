package com.hostel.student.repository;

import com.hostel.student.entity.Student;
import com.hostel.student.enums.StudentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long> {
    boolean existsByHostelIdAndStudentCodeIgnoreCase(Long hostelId, String studentCode);
    Optional<Student> findByUserId(Long userId);
    long countByHostelIdAndStatus(Long hostelId, StudentStatus status);

    @Query("""
            SELECT s FROM Student s
            WHERE s.hostelId = :hostelId
              AND (:status IS NULL OR s.status = :status)
              AND (:q IS NULL OR LOWER(s.firstName) LIKE LOWER(CONCAT('%', :q, '%'))
                   OR LOWER(s.lastName) LIKE LOWER(CONCAT('%', :q, '%'))
                   OR LOWER(s.studentCode) LIKE LOWER(CONCAT('%', :q, '%'))
                   OR LOWER(s.phone) LIKE LOWER(CONCAT('%', :q, '%')))
            """)
    Page<Student> searchStudents(
            @Param("hostelId") Long hostelId,
            @Param("status") StudentStatus status,
            @Param("q") String q,
            Pageable pageable
    );
}
