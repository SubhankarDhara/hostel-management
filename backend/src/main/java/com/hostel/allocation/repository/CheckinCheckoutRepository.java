package com.hostel.allocation.repository;

import com.hostel.allocation.entity.CheckinCheckout;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CheckinCheckoutRepository extends JpaRepository<CheckinCheckout, Long> {
    List<CheckinCheckout> findByStudentIdOrderByEventTimestampDesc(Long studentId);
}
