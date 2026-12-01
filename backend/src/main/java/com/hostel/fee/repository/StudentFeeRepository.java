package com.hostel.fee.repository;

import com.hostel.fee.entity.StudentFee;
import com.hostel.fee.enums.StudentFeeStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface StudentFeeRepository extends JpaRepository<StudentFee, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT sf FROM StudentFee sf WHERE sf.id = :id")
    Optional<StudentFee> findByIdForUpdate(@Param("id") Long id);

    boolean existsByHostelIdAndInvoiceNumberIgnoreCase(Long hostelId, String invoiceNumber);

    boolean existsByHostelIdAndStudentIdAndFeeTypeIdAndBillingMonth(
            Long hostelId, Long studentId, Long feeTypeId, String billingMonth
    );

    @Query("""
            SELECT sf FROM StudentFee sf
            WHERE sf.hostelId = :hostelId
              AND (:studentId IS NULL OR sf.studentId = :studentId)
              AND (:status IS NULL OR sf.status = :status)
            ORDER BY sf.dueDate ASC, sf.id DESC
            """)
    Page<StudentFee> findFiltered(
            @Param("hostelId") Long hostelId,
            @Param("studentId") Long studentId,
            @Param("status") StudentFeeStatus status,
            Pageable pageable
    );

    List<StudentFee> findByHostelIdAndStatusIn(Long hostelId, List<StudentFeeStatus> statuses);

    @Query("""
            SELECT COALESCE(SUM(sf.balanceAmount), 0)
            FROM StudentFee sf
            WHERE sf.hostelId = :hostelId
              AND sf.status IN (com.hostel.fee.enums.StudentFeeStatus.DUE, com.hostel.fee.enums.StudentFeeStatus.PARTIALLY_PAID)
            """)
    BigDecimal sumOutstandingBalanceByHostelId(@Param("hostelId") Long hostelId);
}
