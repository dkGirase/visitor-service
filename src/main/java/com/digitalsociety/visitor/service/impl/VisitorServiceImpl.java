package com.digitalsociety.visitor.service.impl;

import com.digitalsociety.grpc.society.FlatResponse;
import com.digitalsociety.grpc.user.GuardResponse;
import com.digitalsociety.grpc.user.ResidentResponse;
import com.digitalsociety.visitor.dto.request.*;
import com.digitalsociety.visitor.dto.response.ApiResponse;
import com.digitalsociety.visitor.dto.response.SearchByPhoneResponse;
import com.digitalsociety.visitor.dto.response.VisitorResponse;
import com.digitalsociety.visitor.entity.Visitor;
import com.digitalsociety.visitor.enums.UserRole;
import com.digitalsociety.visitor.enums.VisitStatus;
import com.digitalsociety.visitor.event.KafkaEventPublisher;
import com.digitalsociety.visitor.event.VisitorEvent;
import com.digitalsociety.visitor.exception.VisitorException;
import com.digitalsociety.visitor.grpc.client.SocietyGrpcClient;
import com.digitalsociety.visitor.grpc.client.UserGrpcClient;
import com.digitalsociety.visitor.mapper.VisitorMapper;
import com.digitalsociety.visitor.repository.VisitorRepository;
import com.digitalsociety.visitor.repository.VisitorSpecification;
import com.digitalsociety.visitor.security.AuthorizationService;
import com.digitalsociety.visitor.service.CloudinaryService;
import com.digitalsociety.visitor.service.VisitorService;
import com.digitalsociety.visitor.util.ValidationConstants;
import com.digitalsociety.visitor.websocket.VisitorWebSocketService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;

import static com.digitalsociety.visitor.config.CacheConfig.*;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class VisitorServiceImpl implements VisitorService {

    private final VisitorRepository   repo;
    private final VisitorMapper       mapper;
    private final SocietyGrpcClient   societyClient;
    private final UserGrpcClient      userClient;
    private final KafkaEventPublisher kafkaPublisher;
    private final AuthorizationService auth;
    private final CloudinaryService cloudinaryService;
    private final VisitorWebSocketService webSocketService;


    // ─── SEARCH BY PHONE (autofill) ─────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public SearchByPhoneResponse searchByPhone(SearchByPhoneRequest request) {
        auth.requireRole(UserRole.SECURITY_GUARD);
        return repo.findLatestByPhoneNumber(request.getPhoneNumber())
                .map(v -> SearchByPhoneResponse.builder()
                        .found(true)
                        .firstName(v.getFirstName())
                        .lastName(v.getLastName())
                        .phoneNumber(v.getPhoneNumber())
                        .imageUrl(v.getImageUrl())
                        .vehicleNumber(v.getVehicleNumber())
                        .build())
                .orElse(SearchByPhoneResponse.builder().found(false).build());
    }

    // ─── CREATE VISITOR ──────────────────────────────────────────────────────

    @Override
    public ApiResponse<VisitorResponse> createVisitor(CreateVisitorRequest request, MultipartFile image) {
        auth.requireRole(UserRole.SECURITY_GUARD);

        if (request.getVehicleNumber() != null) {
            request.setVehicleNumber(request.getVehicleNumber().trim().toUpperCase());
        }

        // ── Extra service-layer guard (belt + suspenders) ────────────────────
        String vehicle = request.getVehicleNumber();
        if (vehicle == null || vehicle.isBlank()) {
            throw new VisitorException(ValidationConstants.VEHICLE_MANDATORY, HttpStatus.BAD_REQUEST);
        }
        if (!vehicle.equals("0") && !vehicle.matches(ValidationConstants.VEHICLE_REGEX)) {
            throw new VisitorException(ValidationConstants.VEHICLE_INVALID, HttpStatus.BAD_REQUEST);
        }
        if (request.getReasonForVisit() == null || request.getReasonForVisit().isBlank()) {
            throw new VisitorException(ValidationConstants.REASON_MANDATORY, HttpStatus.BAD_REQUEST);
        }

        Long societyId = auth.getCurrentSocietyId();
        Long guardId   = auth.getCurrentUserId();

        // 1. Validate society
        societyClient.getSociety(societyId);

        // 2. Validate flat
        FlatResponse flat = societyClient.getFlat(request.getVisitingFlatId());

        // 3. Flat belongs to society
        if (flat.getSocietyId() != societyId) {
            throw new VisitorException(ValidationConstants.FLAT_SOCIETY_MISMATCH, HttpStatus.BAD_REQUEST);
        }

        // 4. Active visit check
        List<Visitor> active = repo.findActiveVisit(request.getPhoneNumber(), societyId);
        if (!active.isEmpty()) {
            throw new VisitorException(
                    ValidationConstants.ACTIVE_VISIT_EXISTS + " | visitorId: " + active.get(0).getId(),
                    HttpStatus.CONFLICT
            );
        }

        String imageUrl = cloudinaryService.uploadImage(image);

        // 5. Create visitor record
        Visitor visitor = Visitor.builder()
                .societyId(societyId)
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .phoneNumber(request.getPhoneNumber())
                .imageUrl(imageUrl)
                .vehicleNumber(request.getVehicleNumber())
                .visitingFlatId(request.getVisitingFlatId())
                .visitType(request.getVisitType())
                .reasonForVisit(request.getReasonForVisit())
                .expectedOutTime(request.getExpectedOutTime())
                .status(VisitStatus.PENDING)
                .build();

        visitor = repo.save(visitor);
        log.info("Visitor created: id={}, phone={}", visitor.getId(), visitor.getPhoneNumber());

        // 6. Publish Kafka event
        kafkaPublisher.publishVisitorCreated(buildEvent("VISITOR_CREATED", visitor, guardId));

        return ApiResponse.success("Visitor created successfully", mapper.toResponse(visitor));
    }

    // ─── APPROVE ─────────────────────────────────────────────────────────────

    @Override
    @CacheEvict(value = VISITOR_CACHE, key = "#id")
    public ApiResponse<VisitorResponse> approveVisitor(Long id) {
        auth.requireRole(UserRole.OWNER, UserRole.TENANT);
        Long userId = auth.getCurrentUserId();

        Visitor visitor = getVisitorOrThrow(id);

        // Status must be PENDING
        if (visitor.getStatus() != VisitStatus.PENDING) {
            throw new VisitorException("Visitor is not in PENDING status", HttpStatus.BAD_REQUEST);
        }

        // Resident belongs to same flat
        validateResidentBelongsToFlat(userId, visitor.getVisitingFlatId());

        visitor.setStatus(VisitStatus.APPROVED);
        visitor.setApprovedByUserId(userId);
        visitor.setApprovedAt(LocalDateTime.now());
        repo.save(visitor);

        kafkaPublisher.publishVisitorApproved(buildEvent("VISITOR_APPROVED", visitor, userId));
        return ApiResponse.success("Visitor approved", mapper.toResponse(visitor));
    }

    // ─── REJECT ──────────────────────────────────────────────────────────────

    @Override
    @CacheEvict(value = VISITOR_CACHE, key = "#id")
    public ApiResponse<VisitorResponse> rejectVisitor(Long id, ApproveRejectRequest request) {
        auth.requireRole(UserRole.OWNER, UserRole.TENANT);
        Long userId = auth.getCurrentUserId();

        Visitor visitor = getVisitorOrThrow(id);

        if (visitor.getStatus() != VisitStatus.PENDING) {
            throw new VisitorException("Only PENDING visitors can be rejected", HttpStatus.BAD_REQUEST);
        }

        validateResidentBelongsToFlat(userId, visitor.getVisitingFlatId());

        visitor.setStatus(VisitStatus.REJECTED);
        repo.save(visitor);

        kafkaPublisher.publishVisitorRejected(buildEvent("VISITOR_REJECTED", visitor, userId));
        return ApiResponse.success("Visitor rejected", mapper.toResponse(visitor));
    }

    // ─── CHECK-IN ────────────────────────────────────────────────────────────

    @Override
    @CacheEvict(value = VISITOR_CACHE, key = "#id")
    public ApiResponse<VisitorResponse> checkIn(Long id) {
        auth.requireRole(UserRole.SECURITY_GUARD);
        Long guardId   = auth.getCurrentUserId();
        Long societyId = auth.getCurrentSocietyId();

        Visitor visitor = getVisitorOrThrow(id);

        // Status must be APPROVED
        if (visitor.getStatus() != VisitStatus.APPROVED) {
            throw new VisitorException(ValidationConstants.VISITOR_NOT_APPROVED, HttpStatus.BAD_REQUEST);
        }

        // Not already checked in
        if (visitor.getInTime() != null) {
            throw new VisitorException("Visitor already checked in", HttpStatus.CONFLICT);
        }

        // Guard belongs to same society
        GuardResponse guard = userClient.getGuardById(guardId);
        if (guard.getSocietyId() != societyId) {
            throw new VisitorException(ValidationConstants.GUARD_SOCIETY_MISMATCH, HttpStatus.FORBIDDEN);
        }

        visitor.setInTime(LocalDateTime.now());
        visitor.setCheckedInByGuardId(guardId);
        visitor.setStatus(VisitStatus.CHECK_IN);
        repo.save(visitor);

        kafkaPublisher.publishVisitorCheckedIn(buildEvent("VISITOR_CHECKED_IN", visitor, guardId));
        return ApiResponse.success("Visitor checked in", mapper.toResponse(visitor));
    }

    // ─── CHECK-OUT ───────────────────────────────────────────────────────────

    @Override
    @CacheEvict(value = VISITOR_CACHE, key = "#id")
    public ApiResponse<VisitorResponse> checkOut(Long id) {
        auth.requireRole(UserRole.SECURITY_GUARD);
        Long guardId = auth.getCurrentUserId();

        Visitor visitor = getVisitorOrThrow(id);

        if (visitor.getInTime() == null) {
            throw new VisitorException(ValidationConstants.VISITOR_NOT_CHECKED_IN, HttpStatus.BAD_REQUEST);
        }
        if (visitor.getOutTime() != null) {
            throw new VisitorException(ValidationConstants.VISITOR_ALREADY_OUT, HttpStatus.CONFLICT);
        }

        visitor.setOutTime(LocalDateTime.now());
        visitor.setCheckedOutByGuardId(guardId);
        visitor.setAutoCheckedOut(false);
        visitor.setStatus(VisitStatus.COMPLETED);
        repo.save(visitor);

        kafkaPublisher.publishVisitorCheckedOut(buildEvent("VISITOR_CHECKED_OUT", visitor, guardId));
        return ApiResponse.success("Visitor checked out", mapper.toResponse(visitor));
    }

    // ─── UPDATE VISITOR (PENDING only) ───────────────────────────────────────

    @Override
    @CacheEvict(value = VISITOR_CACHE, key = "#id")
    public ApiResponse<VisitorResponse> updateVisitor(Long id, UpdateVisitorRequest request) {
        auth.requireRole(UserRole.SECURITY_GUARD);

        Visitor visitor = getVisitorOrThrow(id);

        if (visitor.getStatus() != VisitStatus.PENDING) {
            throw new VisitorException(ValidationConstants.INVALID_STATUS_PENDING, HttpStatus.BAD_REQUEST);
        }

        if (request.getFirstName()      != null) visitor.setFirstName(request.getFirstName());
        if (request.getLastName()       != null) visitor.setLastName(request.getLastName());
        if (request.getPhoneNumber()    != null) visitor.setPhoneNumber(request.getPhoneNumber());
        if (request.getVehicleNumber()  != null) visitor.setVehicleNumber(request.getVehicleNumber());
        if (request.getReasonForVisit() != null) visitor.setReasonForVisit(request.getReasonForVisit());
        if (request.getVisitType()      != null) visitor.setVisitType(request.getVisitType());
        if (request.getExpectedOutTime() != null) visitor.setExpectedOutTime(request.getExpectedOutTime());

        repo.save(visitor);
        return ApiResponse.success("Visitor updated", mapper.toResponse(visitor));
    }

    // ─── EXTEND VISIT ────────────────────────────────────────────────────────

    @Override
    @CacheEvict(value = VISITOR_CACHE, key = "#id")
    public ApiResponse<VisitorResponse> extendVisit(Long id, ExtendVisitRequest request) {
        auth.requireRole(UserRole.OWNER, UserRole.TENANT);
        Long userId = auth.getCurrentUserId();

        Visitor visitor = getVisitorOrThrow(id);

        if (visitor.getInTime() == null) {
            throw new VisitorException(ValidationConstants.VISITOR_NOT_CHECKED_IN, HttpStatus.BAD_REQUEST);
        }
        if (visitor.getOutTime() != null) {
            throw new VisitorException(ValidationConstants.VISITOR_ALREADY_OUT, HttpStatus.CONFLICT);
        }
        if (!request.getExpectedOutTime().isAfter(LocalDateTime.now())) {
            throw new VisitorException("New expected out time must be in the future", HttpStatus.BAD_REQUEST);
        }

        validateResidentBelongsToFlat(userId, visitor.getVisitingFlatId());

        visitor.setExpectedOutTime(request.getExpectedOutTime());
        repo.save(visitor);

        kafkaPublisher.publishVisitorTimeExtended(buildEvent("VISITOR_TIME_EXTENDED", visitor, userId));
        return ApiResponse.success("Visit extended", mapper.toResponse(visitor));
    }

    // ─── RESIDENT CONFIRM LEFT ───────────────────────────────────────────────

    @Override
    @CacheEvict(value = VISITOR_CACHE, key = "#id")
    public ApiResponse<VisitorResponse> residentConfirmLeft(Long id) {
        auth.requireRole(UserRole.OWNER, UserRole.TENANT);
        Long userId = auth.getCurrentUserId();

        Visitor visitor = getVisitorOrThrow(id);

        if (visitor.getInTime() == null) {
            throw new VisitorException(ValidationConstants.VISITOR_NOT_CHECKED_IN, HttpStatus.BAD_REQUEST);
        }
        if (visitor.getOutTime() != null) {
            throw new VisitorException(ValidationConstants.VISITOR_ALREADY_OUT, HttpStatus.CONFLICT);
        }

        validateResidentBelongsToFlat(userId, visitor.getVisitingFlatId());

        visitor.setOutTime(LocalDateTime.now());
        visitor.setAutoCheckedOut(true);
        visitor.setStatus(VisitStatus.COMPLETED);
        repo.save(visitor);

        kafkaPublisher.publishVisitorAutoCheckedOut(
                buildEvent("VISITOR_AUTO_CHECKED_OUT", visitor, userId));
        return ApiResponse.success("Visitor marked as left", mapper.toResponse(visitor));
    }

    // ─── GET VISITOR ─────────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = VISITOR_CACHE, key = "#id")
    public ApiResponse<VisitorResponse> getVisitorById(Long id) {
        return ApiResponse.success(mapper.toResponse(getVisitorOrThrow(id)));
    }

    // ─── LIST / SEARCH ───────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public Page<VisitorResponse> getAllVisitors(Long societyId, String status, Pageable pageable) {
        if (status != null) {
            VisitStatus vs = VisitStatus.valueOf(status.toUpperCase());
            return repo.findBySocietyIdAndStatus(societyId, vs, pageable)
                    .map(mapper::toResponse);
        }
        return repo.findAll(pageable).map(mapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<VisitorResponse> getActiveVisitors(Long societyId, Pageable pageable) {
        return repo.findActiveVisitorsBySociety(societyId, pageable).map(mapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<VisitorResponse> getVisitorsByPhone(String phone, Pageable pageable) {
        return repo.findByPhoneNumber(phone, pageable).map(mapper::toResponse);
    }

    // ─── DELETE ──────────────────────────────────────────────────────────────

    @Override
    @CacheEvict(value = VISITOR_CACHE, key = "#id")
    public void deleteVisitor(Long id) {
        auth.requireRole(UserRole.SUPER_ADMIN, UserRole.SOCIETY_ADMIN);
        Visitor visitor = getVisitorOrThrow(id);
        repo.delete(visitor);
    }

    // ─── OPTION B: Resident notifies guard that visitor already left ─────────

    @Override
    @Transactional(readOnly = true)
    public ApiResponse<Void> notifyGuardVisitorLeft(Long id) {
        auth.requireRole(UserRole.OWNER, UserRole.TENANT);
        Long userId = auth.getCurrentUserId();

        Visitor visitor = getVisitorOrThrow(id);

        // Validations
        if (visitor.getInTime() == null) {
            throw new VisitorException(
                    ValidationConstants.VISITOR_NOT_CHECKED_IN, HttpStatus.BAD_REQUEST);
        }
        if (visitor.getOutTime() != null) {
            throw new VisitorException(
                    ValidationConstants.VISITOR_ALREADY_OUT, HttpStatus.CONFLICT);
        }

        // Resident must belong to same flat
        validateResidentBelongsToFlat(userId, visitor.getVisitingFlatId());

        // Who is the guard that checked them in? Notify that guard.
        Long notifyGuardId = visitor.getCheckedInByGuardId();

        String visitorName = visitor.getFirstName() + " "
                + (visitor.getLastName() != null ? visitor.getLastName() : "");

        String message = String.format(
                "⚠️ Visitor [%s | %s] was reported as already left by resident. " +
                        "Visitor ID: %d. Please verify and complete checkout: " +
                        "PUT /api/v1/visitors/%d/check-out",
                visitorName.trim(), visitor.getPhoneNumber(), visitor.getId(), visitor.getId()
        );

        if (notifyGuardId != null) {
            // Notify the specific guard who checked them in
            webSocketService.notifyGuard(notifyGuardId, message);
            log.info("Notified guard {} about visitor {} reported left by resident {}",
                    notifyGuardId, id, userId);
        } else {
            // Fallback: broadcast to all guards in the society via society channel
            String societyMessage = String.format(
                    "⚠️ Visitor [%s | %s] (ID: %d, Flat: %d) was reported left by resident. " +
                            "No guard on record. Please verify checkout.",
                    visitorName.trim(), visitor.getPhoneNumber(),
                    visitor.getId(), visitor.getVisitingFlatId()
            );
            webSocketService.notifyGuardsBySociety(visitor.getSocietyId(), societyMessage);
            log.info("No check-in guard found for visitor {}. Broadcast to society {}",
                    id, visitor.getSocietyId());
        }

        return ApiResponse.success("Guard notified. Awaiting guard confirmation.", null);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<VisitorResponse> getOverdueVisitors(Long societyId, Pageable pageable) {
        return repo.findOverdueVisitorsBySociety(societyId, LocalDateTime.now(), pageable)
                .map(mapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<VisitorResponse> searchVisitors(VisitorSearchRequest request, Pageable pageable) {
        return repo.findAll(VisitorSpecification.withFilters(request), pageable)
                .map(mapper::toResponse);
    }

    // ─── HELPERS ─────────────────────────────────────────────────────────────

    private Visitor getVisitorOrThrow(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new VisitorException(
                        ValidationConstants.VISITOR_NOT_FOUND, HttpStatus.NOT_FOUND));
    }

    private void validateResidentBelongsToFlat(Long userId, Long flatId) {
        String role = auth.getCurrentRole();
        if (UserRole.OWNER.name().equals(role)) {
            ResidentResponse owner = userClient.getOwnerByFlat(flatId);
            System.out.println("JWT User ID : " + userId);
            System.out.println("Owner Exists : " + owner.getExists());
            System.out.println("Owner User ID : " + owner.getUserId());
            System.out.println("Owner Flat ID : " + owner.getFlatId());
            if (!owner.getExists() || owner.getUserId() != userId) {
                throw new VisitorException(ValidationConstants.RESIDENT_FLAT_MISMATCH, HttpStatus.FORBIDDEN);
            }
        } else if (UserRole.TENANT.name().equals(role)) {
            ResidentResponse tenant = userClient.getTenantByFlat(flatId);
            System.out.println("JWT User ID : " + userId);
            System.out.println("Tenant Exists : " + tenant.getExists());
            System.out.println("Tenant User ID : " + tenant.getUserId());
            System.out.println("Tenant Flat ID : " + tenant.getFlatId());
            if (!tenant.getExists() || tenant.getUserId() != userId) {
                throw new VisitorException(ValidationConstants.RESIDENT_FLAT_MISMATCH, HttpStatus.FORBIDDEN);
            }
        }
    }

    private VisitorEvent buildEvent(String type, Visitor v, Long actorId) {
        return VisitorEvent.of(
                type, v.getId(), v.getSocietyId(), v.getVisitingFlatId(),
                v.getFirstName() + " " + v.getLastName(),
                v.getPhoneNumber(), v.getVisitType(), v.getStatus(), actorId
        );
    }
}