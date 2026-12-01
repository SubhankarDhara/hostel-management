package com.hostel.user.repository;

import com.hostel.user.entity.UserHostelRole;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserHostelRoleRepository extends JpaRepository<UserHostelRole, Long> {

    @EntityGraph(attributePaths = {"role", "role.permissions"})
    List<UserHostelRole> findByUserIdAndActiveTrue(Long userId);

    @EntityGraph(attributePaths = {"user", "role"})
    List<UserHostelRole> findByHostelIdAndActiveTrue(Long hostelId);

    Optional<UserHostelRole> findByUserIdAndHostelIdAndRoleId(Long userId, Long hostelId, Long roleId);
}
