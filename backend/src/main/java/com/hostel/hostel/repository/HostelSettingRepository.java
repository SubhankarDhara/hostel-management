package com.hostel.hostel.repository;

import com.hostel.hostel.entity.HostelSetting;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface HostelSettingRepository extends JpaRepository<HostelSetting, Long> {
    List<HostelSetting> findByHostelId(Long hostelId);
    Optional<HostelSetting> findByHostelIdAndSettingKey(Long hostelId, String settingKey);
}
