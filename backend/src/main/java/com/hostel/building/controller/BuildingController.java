package com.hostel.building.controller;

import com.hostel.building.dto.BuildingDtos;
import com.hostel.building.service.BuildingService;
import com.hostel.common.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Tag(name = "Buildings & Floors", description = "Hostel building and floor hierarchy setup")
public class BuildingController {

    private final BuildingService buildingService;

    @PostMapping("/buildings")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create building in a hostel")
    public ApiResponse<BuildingDtos.BuildingResponse> createBuilding(@Valid @RequestBody BuildingDtos.CreateBuildingRequest request) {
        return ApiResponse.ok("Building created", buildingService.createBuilding(request));
    }

    @GetMapping("/buildings")
    @Operation(summary = "List buildings for a hostel")
    public ApiResponse<List<BuildingDtos.BuildingResponse>> listBuildings(@RequestParam Long hostelId) {
        return ApiResponse.ok(buildingService.listBuildings(hostelId));
    }

    @PostMapping("/floors")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create floor in a building")
    public ApiResponse<BuildingDtos.FloorResponse> createFloor(@Valid @RequestBody BuildingDtos.CreateFloorRequest request) {
        return ApiResponse.ok("Floor created", buildingService.createFloor(request));
    }

    @GetMapping("/floors")
    @Operation(summary = "List floors for a building")
    public ApiResponse<List<BuildingDtos.FloorResponse>> listFloors(
            @RequestParam Long hostelId,
            @RequestParam Long buildingId
    ) {
        return ApiResponse.ok(buildingService.listFloors(hostelId, buildingId));
    }
}
