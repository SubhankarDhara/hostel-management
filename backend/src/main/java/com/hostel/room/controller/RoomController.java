package com.hostel.room.controller;

import com.hostel.common.response.ApiResponse;
import com.hostel.common.response.PageResponse;
import com.hostel.room.dto.RoomDtos;
import com.hostel.room.enums.RoomType;
import com.hostel.room.service.RoomService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Tag(name = "Rooms & Beds", description = "Room configuration and bed inventory management")
public class RoomController {

    private final RoomService roomService;

    @PostMapping("/rooms")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a room (optionally auto-creates beds up to capacity)")
    public ApiResponse<RoomDtos.RoomResponse> createRoom(@Valid @RequestBody RoomDtos.CreateRoomRequest request) {
        return ApiResponse.ok("Room created", roomService.createRoom(request));
    }

    @GetMapping("/rooms")
    @Operation(summary = "List rooms in a hostel")
    public ApiResponse<PageResponse<RoomDtos.RoomResponse>> listRooms(
            @RequestParam Long hostelId,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        return ApiResponse.ok(roomService.listRooms(hostelId, pageable));
    }

    @GetMapping("/rooms/{id}")
    @Operation(summary = "Get room details with beds")
    public ApiResponse<RoomDtos.RoomResponse> getRoom(@PathVariable Long id) {
        return ApiResponse.ok(roomService.getRoom(id));
    }

    @GetMapping("/rooms/available-beds")
    @Operation(summary = "Find available beds in a hostel")
    public ApiResponse<List<RoomDtos.BedResponse>> findAvailableBeds(
            @RequestParam Long hostelId,
            @RequestParam(required = false) Long buildingId,
            @RequestParam(required = false) Long floorId,
            @RequestParam(required = false) RoomType roomType
    ) {
        return ApiResponse.ok(roomService.findAvailableBeds(hostelId, buildingId, floorId, roomType));
    }

    @PostMapping("/beds")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Add a bed to an existing room")
    public ApiResponse<RoomDtos.BedResponse> createBed(@Valid @RequestBody RoomDtos.CreateBedRequest request) {
        return ApiResponse.ok("Bed created", roomService.createBed(request));
    }

    @PatchMapping("/beds/{id}/status")
    @Operation(summary = "Update bed availability or maintenance status")
    public ApiResponse<RoomDtos.BedResponse> updateBedStatus(
            @PathVariable Long id,
            @Valid @RequestBody RoomDtos.UpdateBedStatusRequest request
    ) {
        return ApiResponse.ok("Bed status updated", roomService.updateBedStatus(id, request));
    }
}
