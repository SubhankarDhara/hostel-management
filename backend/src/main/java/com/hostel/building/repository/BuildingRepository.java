package com.hostel.building.repository;

import com.hostel.building.entity.Building;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BuildingRepository extends JpaRepository<Building, Long> {
    List<Building> findByHostelIdOrderByNameAsc(Long hostelId);
    boolean existsByHostelIdAndCodeIgnoreCase(Long hostelId, String code);
}
