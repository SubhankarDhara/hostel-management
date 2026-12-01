package com.hostel.fee.repository;

import com.hostel.fee.entity.FeeStructure;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FeeStructureRepository extends JpaRepository<FeeStructure, Long> {
    List<FeeStructure> findByHostelIdAndActiveTrue(Long hostelId);
}
