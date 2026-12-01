package com.hostel.room.service;

import com.hostel.building.entity.Floor;
import com.hostel.building.repository.FloorRepository;
import com.hostel.common.exception.BusinessRuleException;
import com.hostel.common.exception.ConflictException;
import com.hostel.common.exception.ResourceNotFoundException;
import com.hostel.common.response.PageResponse;
import com.hostel.room.dto.RoomDtos;
import com.hostel.room.entity.Bed;
import com.hostel.room.entity.Room;
import com.hostel.room.enums.InventoryStatus;
import com.hostel.room.enums.RoomType;
import com.hostel.room.repository.BedRepository;
import com.hostel.room.repository.RoomRepository;
import com.hostel.security.HostelAccessGuard;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RoomService {

    private final RoomRepository roomRepository;
    private final BedRepository bedRepository;
    private final FloorRepository floorRepository;
    private final HostelAccessGuard hostelGuard;

    @Transactional
    public RoomDtos.RoomResponse createRoom(RoomDtos.CreateRoomRequest req) {
        hostelGuard.requirePermission(req.getHostelId(), "ROOM:CREATE");
        Floor floor = floorRepository.findById(req.getFloorId())
                .orElseThrow(() -> new ResourceNotFoundException("Floor", req.getFloorId()));

        if (!floor.getHostelId().equals(req.getHostelId()) || !floor.getBuildingId().equals(req.getBuildingId())) {
            throw new BusinessRuleException("Floor does not belong to the specified hostel and building");
        }
        String roomNumber = req.getRoomNumber().trim();
        if (roomRepository.existsByFloorIdAndRoomNumberIgnoreCase(req.getFloorId(), roomNumber)) {
            throw new ConflictException("Room number already exists on floor: " + roomNumber);
        }

        Room room = Room.builder()
                .hostelId(req.getHostelId())
                .buildingId(req.getBuildingId())
                .floorId(req.getFloorId())
                .roomNumber(roomNumber)
                .roomType(req.getRoomType())
                .capacity(req.getCapacity())
                .monthlyRent(req.getMonthlyRent())
                .acAvailable(req.isAcAvailable())
                .attachedBath(req.isAttachedBath())
                .status(InventoryStatus.AVAILABLE)
                .remarks(req.getRemarks())
                .build();
        room = roomRepository.save(room);

        List<Bed> beds = new ArrayList<>();
        if (req.isAutoCreateBeds()) {
            for (int i = 1; i <= req.getCapacity(); i++) {
                Bed bed = Bed.builder()
                        .hostelId(room.getHostelId())
                        .roomId(room.getId())
                        .bedCode(room.getRoomNumber() + "-B" + i)
                        .status(InventoryStatus.AVAILABLE)
                        .build();
                beds.add(bedRepository.save(bed));
            }
        }
        return toRoomResponse(room, beds);
    }

    @Transactional(readOnly = true)
    public PageResponse<RoomDtos.RoomResponse> listRooms(Long hostelId, Pageable pageable) {
        hostelGuard.requirePermission(hostelId, "ROOM:VIEW");
        Page<Room> page = roomRepository.findByHostelId(hostelId, pageable);
        return PageResponse.from(page.map(r -> toRoomResponse(r, bedRepository.findByRoomIdOrderByBedCodeAsc(r.getId()))));
    }

    @Transactional(readOnly = true)
    public RoomDtos.RoomResponse getRoom(Long id) {
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Room", id));
        hostelGuard.requirePermission(room.getHostelId(), "ROOM:VIEW");
        return toRoomResponse(room, bedRepository.findByRoomIdOrderByBedCodeAsc(room.getId()));
    }

    @Transactional
    public RoomDtos.BedResponse createBed(RoomDtos.CreateBedRequest req) {
        hostelGuard.requirePermission(req.getHostelId(), "ROOM:CREATE");
        Room room = roomRepository.findById(req.getRoomId())
                .orElseThrow(() -> new ResourceNotFoundException("Room", req.getRoomId()));
        if (!room.getHostelId().equals(req.getHostelId())) {
            throw new BusinessRuleException("Room does not belong to hostel id: " + req.getHostelId());
        }
        String code = req.getBedCode().trim().toUpperCase();
        if (bedRepository.existsByRoomIdAndBedCodeIgnoreCase(req.getRoomId(), code)) {
            throw new ConflictException("Bed code already exists in room: " + code);
        }
        Bed bed = Bed.builder()
                .hostelId(req.getHostelId())
                .roomId(req.getRoomId())
                .bedCode(code)
                .status(InventoryStatus.AVAILABLE)
                .remarks(req.getRemarks())
                .build();
        return toBedResponse(bedRepository.save(bed), room);
    }

    @Transactional
    public RoomDtos.BedResponse updateBedStatus(Long bedId, RoomDtos.UpdateBedStatusRequest req) {
        Bed bed = bedRepository.findByIdForUpdate(bedId)
                .orElseThrow(() -> new ResourceNotFoundException("Bed", bedId));
        hostelGuard.requirePermission(bed.getHostelId(), "ROOM:EDIT");

        if (bed.getStatus() == InventoryStatus.OCCUPIED && req.getStatus() != InventoryStatus.OCCUPIED) {
            throw new BusinessRuleException("Cannot change status of an occupied bed directly; check out or transfer the student first");
        }
        if (req.getStatus() == InventoryStatus.OCCUPIED) {
            throw new BusinessRuleException("Use the allocation endpoint to mark a bed as occupied");
        }
        bed.setStatus(req.getStatus());
        if (req.getRemarks() != null) {
            bed.setRemarks(req.getRemarks());
        }
        bed = bedRepository.save(bed);
        Room room = roomRepository.findById(bed.getRoomId()).orElse(null);
        refreshRoomStatus(bed.getRoomId());
        return toBedResponse(bed, room);
    }

    @Transactional(readOnly = true)
    public List<RoomDtos.BedResponse> findAvailableBeds(Long hostelId, Long buildingId, Long floorId, RoomType roomType) {
        hostelGuard.requirePermission(hostelId, "ROOM:VIEW");
        List<Bed> beds = bedRepository.findAvailableBeds(hostelId, buildingId, floorId, roomType);
        Map<Long, Room> roomMap = roomRepository.findAllById(
                beds.stream().map(Bed::getRoomId).distinct().toList()
        ).stream().collect(Collectors.toMap(Room::getId, Function.identity()));

        return beds.stream()
                .map(b -> toBedResponse(b, roomMap.get(b.getRoomId())))
                .toList();
    }

    @Transactional
    public void refreshRoomStatus(Long roomId) {
        Room room = roomRepository.findById(roomId).orElse(null);
        if (room == null || room.getStatus() == InventoryStatus.MAINTENANCE || room.getStatus() == InventoryStatus.INACTIVE) {
            return;
        }
        long availableCount = bedRepository.countByRoomIdAndStatus(roomId, InventoryStatus.AVAILABLE);
        long occupiedCount = bedRepository.countByRoomIdAndStatus(roomId, InventoryStatus.OCCUPIED);
        if (availableCount > 0) {
            room.setStatus(InventoryStatus.AVAILABLE);
        } else if (occupiedCount > 0) {
            room.setStatus(InventoryStatus.OCCUPIED);
        }
        roomRepository.save(room);
    }

    private RoomDtos.RoomResponse toRoomResponse(Room r, List<Bed> beds) {
        RoomDtos.RoomResponse dto = new RoomDtos.RoomResponse();
        dto.setId(r.getId());
        dto.setHostelId(r.getHostelId());
        dto.setBuildingId(r.getBuildingId());
        dto.setFloorId(r.getFloorId());
        dto.setRoomNumber(r.getRoomNumber());
        dto.setRoomType(r.getRoomType());
        dto.setCapacity(r.getCapacity());
        dto.setMonthlyRent(r.getMonthlyRent());
        dto.setAcAvailable(r.isAcAvailable());
        dto.setAttachedBath(r.isAttachedBath());
        dto.setStatus(r.getStatus());
        dto.setRemarks(r.getRemarks());
        dto.setBeds(beds.stream().map(b -> toBedResponse(b, r)).toList());
        return dto;
    }

    private RoomDtos.BedResponse toBedResponse(Bed b, Room r) {
        RoomDtos.BedResponse dto = new RoomDtos.BedResponse();
        dto.setId(b.getId());
        dto.setHostelId(b.getHostelId());
        dto.setRoomId(b.getRoomId());
        dto.setBedCode(b.getBedCode());
        dto.setStatus(b.getStatus());
        dto.setRemarks(b.getRemarks());
        if (r != null) {
            dto.setRoomNumber(r.getRoomNumber());
            dto.setRoomType(r.getRoomType());
            dto.setMonthlyRent(r.getMonthlyRent());
        }
        return dto;
    }
}
