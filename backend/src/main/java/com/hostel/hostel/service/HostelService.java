package com.hostel.hostel.service;

import com.hostel.common.audit.AuditLogService;
import com.hostel.common.exception.ConflictException;
import com.hostel.common.exception.ResourceNotFoundException;
import com.hostel.common.response.PageResponse;
import com.hostel.hostel.dto.HostelDtos;
import com.hostel.hostel.entity.Hostel;
import com.hostel.hostel.entity.HostelSetting;
import com.hostel.hostel.repository.HostelRepository;
import com.hostel.hostel.repository.HostelSettingRepository;
import com.hostel.hostel.repository.OrganizationRepository;
import com.hostel.security.HostelAccessGuard;
import com.hostel.security.SecurityContextUtils;
import com.hostel.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class HostelService {

    private final HostelRepository hostelRepository;
    private final OrganizationRepository organizationRepository;
    private final HostelSettingRepository settingRepository;
    private final HostelAccessGuard hostelGuard;
    private final AuditLogService auditLogService;

    @Transactional
    public HostelDtos.HostelResponse createHostel(HostelDtos.CreateHostelRequest req) {
        hostelGuard.requireSuperAdmin();
        Long orgId = req.getOrganizationId() != null ? req.getOrganizationId() : 1L;
        if (!organizationRepository.existsById(orgId)) {
            throw new ResourceNotFoundException("Organization", orgId);
        }
        String code = req.getCode().trim().toUpperCase();
        if (hostelRepository.existsByOrganizationIdAndCodeIgnoreCase(orgId, code)) {
            throw new ConflictException("Hostel code already exists in organization: " + code);
        }

        Hostel hostel = Hostel.builder()
                .organizationId(orgId)
                .code(code)
                .name(req.getName().trim())
                .hostelType(req.getHostelType())
                .address(req.getAddress())
                .city(req.getCity())
                .state(req.getState())
                .postalCode(req.getPostalCode())
                .phone(req.getPhone())
                .email(req.getEmail())
                .facilities(req.getFacilities())
                .status("ACTIVE")
                .build();
        hostel = hostelRepository.save(hostel);
        auditLogService.log(hostel.getId(), "HOSTEL", "CREATE", "Hostel", hostel.getId(), "Created hostel " + hostel.getCode());
        return toResponse(hostel);
    }

    @Transactional(readOnly = true)
    public PageResponse<HostelDtos.HostelResponse> listHostels(Pageable pageable) {
        UserPrincipal principal = SecurityContextUtils.getCurrentPrincipal();
        Page<Hostel> page;
        if (principal.isSuperAdmin()) {
            page = hostelRepository.findAll(pageable);
        } else {
            Set<Long> accessibleIds = principal.getAccessibleHostelIds();
            if (accessibleIds.isEmpty()) {
                return PageResponse.<HostelDtos.HostelResponse>builder()
                        .content(List.of())
                        .page(pageable.getPageNumber())
                        .size(pageable.getPageSize())
                        .totalElements(0)
                        .totalPages(0)
                        .last(true)
                        .build();
            }
            page = hostelRepository.findByIdIn(accessibleIds, pageable);
        }
        return PageResponse.from(page.map(this::toResponse));
    }

    @Transactional(readOnly = true)
    public HostelDtos.HostelResponse getHostel(Long id) {
        hostelGuard.requirePermission(id, "HOSTEL:VIEW");
        Hostel hostel = hostelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Hostel", id));
        return toResponse(hostel);
    }

    @Transactional
    public HostelDtos.HostelResponse updateHostel(Long id, HostelDtos.UpdateHostelRequest req) {
        hostelGuard.requirePermission(id, "HOSTEL:EDIT");
        Hostel hostel = hostelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Hostel", id));

        if (req.getName() != null) hostel.setName(req.getName().trim());
        if (req.getHostelType() != null) hostel.setHostelType(req.getHostelType());
        if (req.getAddress() != null) hostel.setAddress(req.getAddress());
        if (req.getCity() != null) hostel.setCity(req.getCity());
        if (req.getState() != null) hostel.setState(req.getState());
        if (req.getPostalCode() != null) hostel.setPostalCode(req.getPostalCode());
        if (req.getPhone() != null) hostel.setPhone(req.getPhone());
        if (req.getEmail() != null) hostel.setEmail(req.getEmail());
        if (req.getFacilities() != null) hostel.setFacilities(req.getFacilities());
        if (req.getStatus() != null) hostel.setStatus(req.getStatus().toUpperCase());

        return toResponse(hostelRepository.save(hostel));
    }

    @Transactional(readOnly = true)
    public List<HostelDtos.SettingResponse> listSettings(Long hostelId) {
        hostelGuard.requirePermission(hostelId, "SETTING:VIEW");
        return settingRepository.findByHostelId(hostelId).stream().map(this::toSettingResponse).toList();
    }

    @Transactional
    public HostelDtos.SettingResponse upsertSetting(Long hostelId, HostelDtos.UpsertSettingRequest req) {
        hostelGuard.requirePermission(hostelId, "SETTING:EDIT");
        if (!hostelRepository.existsById(hostelId)) {
            throw new ResourceNotFoundException("Hostel", hostelId);
        }
        String key = req.getSettingKey().trim().toUpperCase();
        HostelSetting setting = settingRepository.findByHostelIdAndSettingKey(hostelId, key)
                .orElseGet(() -> HostelSetting.builder().hostelId(hostelId).settingKey(key).build());
        setting.setSettingValue(req.getSettingValue());
        setting.setDescription(req.getDescription());
        return toSettingResponse(settingRepository.save(setting));
    }

    private HostelDtos.HostelResponse toResponse(Hostel h) {
        HostelDtos.HostelResponse dto = new HostelDtos.HostelResponse();
        dto.setId(h.getId());
        dto.setOrganizationId(h.getOrganizationId());
        dto.setCode(h.getCode());
        dto.setName(h.getName());
        dto.setHostelType(h.getHostelType());
        dto.setAddress(h.getAddress());
        dto.setCity(h.getCity());
        dto.setState(h.getState());
        dto.setPostalCode(h.getPostalCode());
        dto.setPhone(h.getPhone());
        dto.setEmail(h.getEmail());
        dto.setFacilities(h.getFacilities());
        dto.setStatus(h.getStatus());
        return dto;
    }

    private HostelDtos.SettingResponse toSettingResponse(HostelSetting s) {
        HostelDtos.SettingResponse dto = new HostelDtos.SettingResponse();
        dto.setId(s.getId());
        dto.setHostelId(s.getHostelId());
        dto.setSettingKey(s.getSettingKey());
        dto.setSettingValue(s.getSettingValue());
        dto.setDescription(s.getDescription());
        return dto;
    }
}
