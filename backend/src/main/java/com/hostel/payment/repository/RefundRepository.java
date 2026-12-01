package com.hostel.payment.repository;

import com.hostel.payment.entity.Refund;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface RefundRepository extends JpaRepository<Refund, Long> {
    List<Refund> findByHostelIdOrderByRefundDateDesc(Long hostelId);

    @Query("""
            SELECT COALESCE(SUM(r.amount), 0)
            FROM Refund r
            WHERE r.paymentId = :paymentId
              AND r.status = com.hostel.payment.enums.RefundStatus.COMPLETED
            """)
    BigDecimal sumCompletedRefundsForPayment(@Param("paymentId") Long paymentId);
}
