package com.hostel.building.service;

import com.hostel.building.dto.BuildingDtos;
import com.hostel.building.entity.Building;
import com.hostel.building.entity.Floor;
import com.hostel.building.repository.BuildingRepository;
import com.hostel.building.repository.FloorRepository;
import com.hostel.common.exception.BusinessRuleException;
import com.hostel.common.exception.ConflictException;
import com.hostel.common.exception.ResourceNotFoundException;
import com.hostel.hostel.repository.HostelRepository;
import com.hostel.security.HostelAccessGuard;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BuildingService {

    private final BuildingRepository buildingRepository;
    private final FloorRepository floorRepository;
    private final HostelRepository hostelRepository;
    private final HostelAccessGuard hostelGuard;

    @Transactional
    public BuildingDtos.BuildingResponse createBuilding(BuildingDtos.CreateBuildingRequest req) {
        hostelGuard.requirePermission(req.getHostelId(), "BUILDING:CREATE");
        if (!hostelRepository.existsById(req.getHostelId())) {
            throw new ResourceNotFoundException("Hostel", req.getHostelId());
        }
        String code = req.getCode().trim().toUpperCase();
        if (buildingRepository.existsByHostelIdAndCodeIgnoreCase(req.getHostelId(), code)) {
            throw new ConflictException("Building code already exists in hostel: " + code);
        }
        Building building = Building.builder()
                .hostelId(req.getHostelId())
                .code(code)
                .name(req.getName().trim())
                .totalFloors(req.getTotalFloors())
                .description(req.getDescription())
                .status("ACTIVE")
                .build();
        return toBuildingResponse(buildingRepository.save(building));
    }

    @Transactional(readOnly = true)
    public List<BuildingDtos.BuildingResponse> listBuildings(Long hostelId) {
        hostelGuard.requirePermission(hostelId, "BUILDING:VIEW");
        return buildingRepository.findByHostelIdOrderByNameAsc(hostelId)
                .stream().map(this::toBuildingResponse).toList();
    }

    @Transactional
    public BuildingDtos.FloorResponse createFloor(BuildingDtos.CreateFloorRequest req) {
        hostelGuard.requirePermission(req.getHostelId(), "BUILDING:CREATE");
        Building building = buildingRepository.findById(req.getBuildingId())
                .orElseThrow(() -> new ResourceNotFoundException("Building", req.getBuildingId()));
        if (!building.getHostelId().equals(req.getHostelId())) {
            throw new BusinessRuleException("Building does not belong to hostel id: " + req.getHostelId());
        }
        if (floorRepository.existsByBuildingIdAndFloorNumber(req.getBuildingId(), req.getFloorNumber())) {
            throw new ConflictException("Floor number already exists in building: " + req.getFloorNumber());
        }
        Floor floor = Floor.builder()
                .hostelId(req.getHostelId())
                .buildingId(req.getBuildingId())
                .floorNumber(req.getFloorNumber())
                .name(req.getName().trim())
                .status("ACTIVE")
                .build();
        return toFloorResponse(floorRepository.save(floor));
    }

    @Transactional(readOnly = true)
    public List<BuildingDtos.FloorResponse> listFloors(Long hostelId, Long buildingId) {
        hostelGuard.requirePermission(hostelId, "BUILDING:VIEW");
        Building building = buildingRepository.findById(buildingId)
                .orElseThrow(() -> new ResourceNotFoundException("Building", buildingId));
        if (!building.getHostelId().equals(hostelId)) {
            throw new BusinessRuleException("Building does not belong to hostel id: " + hostelId);
        }
        return floorRepository.findByBuildingIdOrderByFloorNumberAsc(buildingId)
                .stream().map(this::toFloorResponse).toList();
    }

    private BuildingDtos.BuildingResponse toBuildingResponse(Building b) {
        BuildingDtos.BuildingResponse dto = new BuildingDtos.BuildingResponse();
        dto.setId(b.getId());
        dto.setHostelId(b.getHostelId());
        dto.setCode(b.getCode());
        dto.setName(b.getName());
        dto.setTotalFloors(b.getTotalFloors());
        dto.setDescription(b.getDescription());
        dto.setStatus(b.getStatus());
        return dto;
    }

    private BuildingDtos.FloorResponse toFloorResponse(Floor f) {
        BuildingDtos.FloorResponse dto = new BuildingDtos.FloorResponse();
        dto.setId(f.getId());
        dto.setHostelId(f.getHostelId());
        dto.setBuildingId(f.getBuildingId());
        dto.setFloorNumber(f.getFloorNumber());
        dto.setName(f.getName());
        dto.setStatus(f.getStatus());
        return dto;
    }
}
