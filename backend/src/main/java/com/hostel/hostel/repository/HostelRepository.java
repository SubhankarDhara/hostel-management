package com.hostel.hostel.repository;

import com.hostel.hostel.entity.Hostel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;

public interface HostelRepository extends JpaRepository<Hostel, Long> {
    boolean existsByOrganizationIdAndCodeIgnoreCase(Long organizationId, String code);
    Page<Hostel> findByIdIn(Collection<Long> ids, Pageable pageable);
}
