package com.hostel.payment.repository;

import com.hostel.payment.entity.Payment;
import com.hostel.payment.enums.PaymentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    @Query("""
            SELECT p FROM Payment p
            WHERE p.hostelId = :hostelId
              AND (:studentId IS NULL OR p.studentId = :studentId)
            ORDER BY p.paymentDate DESC
            """)
    Page<Payment> findFiltered(@Param("hostelId") Long hostelId, @Param("studentId") Long studentId, Pageable pageable);

    @Query("""
            SELECT COALESCE(SUM(p.amount), 0)
            FROM Payment p
            WHERE p.hostelId = :hostelId
              AND p.status = com.hostel.payment.enums.PaymentStatus.POSTED
              AND p.paymentDate >= :from
              AND p.paymentDate < :to
            """)
    BigDecimal sumPostedBetween(@Param("hostelId") Long hostelId, @Param("from") Instant from, @Param("to") Instant to);

    List<Payment> findByHostelIdAndStatusAndPaymentDateBetweenOrderByPaymentDateDesc(
            Long hostelId, PaymentStatus status, Instant from, Instant to
    );
}
