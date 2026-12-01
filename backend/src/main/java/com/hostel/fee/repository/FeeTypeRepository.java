package com.hostel.fee.repository;

import com.hostel.fee.entity.FeeType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FeeTypeRepository extends JpaRepository<FeeType, Long> {
    List<FeeType> findByHostelIdAndActiveTrue(Long hostelId);
    boolean existsByHostelIdAndCodeIgnoreCase(Long hostelId, String code);
}
