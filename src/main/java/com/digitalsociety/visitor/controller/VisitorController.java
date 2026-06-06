package com.digitalsociety.visitor.controller;

import com.digitalsociety.visitor.dto.request.*;
import com.digitalsociety.visitor.dto.response.ApiResponse;
import com.digitalsociety.visitor.dto.response.SearchByPhoneResponse;
import com.digitalsociety.visitor.dto.response.VisitorResponse;
import com.digitalsociety.visitor.service.VisitorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/visitors")
@RequiredArgsConstructor
public class VisitorController {

    private final VisitorService visitorService;

    // ── Search by phone (autofill) ─────────────────────────────────────────
    @PostMapping("/search-by-phone")
    public ResponseEntity<SearchByPhoneResponse> searchByPhone(
            @Valid @RequestBody SearchByPhoneRequest request) {
        return ResponseEntity.ok(visitorService.searchByPhone(request));
    }

    // ── Create visitor ────────────────────────────────────────────────────
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<VisitorResponse>> createVisitor(

            @RequestPart("visitor")
            @Valid
            CreateVisitorRequest request,

            @RequestPart("image")
            MultipartFile image

    ) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(visitorService.createVisitor(request, image));
    }

    // ── Get visitor by ID ─────────────────────────────────────────────────
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<VisitorResponse>> getVisitor(@PathVariable Long id) {
        return ResponseEntity.ok(visitorService.getVisitorById(id));
    }

    // ── All visitors (with optional status filter) ────────────────────────
    @GetMapping
    public ResponseEntity<Page<VisitorResponse>> getAllVisitors(
            @RequestParam Long societyId,
            @RequestParam(required = false) String status,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(visitorService.getAllVisitors(societyId, status, pageable));
    }

    // ── Active visitors ───────────────────────────────────────────────────
    @GetMapping("/active")
    public ResponseEntity<Page<VisitorResponse>> getActiveVisitors(
            @RequestParam Long societyId,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(visitorService.getActiveVisitors(societyId, pageable));
    }

    @GetMapping("/overdue")
    public ResponseEntity<Page<VisitorResponse>> getOverdueVisitors(
            @RequestParam Long societyId,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(visitorService.getOverdueVisitors(societyId, pageable));
    }

    @GetMapping("/search")
    public ResponseEntity<Page<VisitorResponse>> searchVisitors(
            @ModelAttribute VisitorSearchRequest request,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(visitorService.searchVisitors(request, pageable));
    }

    // ── Visitor history by phone ──────────────────────────────────────────
    @GetMapping("/phone/{phoneNumber}")
    public ResponseEntity<Page<VisitorResponse>> getVisitorsByPhone(
            @PathVariable String phoneNumber,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(visitorService.getVisitorsByPhone(phoneNumber, pageable));
    }



    // ── Update visitor (PENDING only) ─────────────────────────────────────
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<VisitorResponse>> updateVisitor(
            @PathVariable Long id,
            @Valid @RequestBody UpdateVisitorRequest request) {
        return ResponseEntity.ok(visitorService.updateVisitor(id, request));
    }

    // ── Approve ───────────────────────────────────────────────────────────
    @PutMapping("/{id}/approve")
    public ResponseEntity<ApiResponse<VisitorResponse>> approve(@PathVariable Long id) {
        return ResponseEntity.ok(visitorService.approveVisitor(id));
    }

    // ── Reject ────────────────────────────────────────────────────────────
    @PutMapping("/{id}/reject")
    public ResponseEntity<ApiResponse<VisitorResponse>> reject(
            @PathVariable Long id,
            @RequestBody(required = false) ApproveRejectRequest request) {
        return ResponseEntity.ok(visitorService.rejectVisitor(id,
                request != null ? request : new ApproveRejectRequest()));
    }

    // ── Check-In ──────────────────────────────────────────────────────────
    @PutMapping("/{id}/check-in")
    public ResponseEntity<ApiResponse<VisitorResponse>> checkIn(@PathVariable Long id) {
        return ResponseEntity.ok(visitorService.checkIn(id));
    }

    // ── Check-Out ─────────────────────────────────────────────────────────
    @PutMapping("/{id}/check-out")
    public ResponseEntity<ApiResponse<VisitorResponse>> checkOut(@PathVariable Long id) {
        return ResponseEntity.ok(visitorService.checkOut(id));
    }

    // ── Extend visit ──────────────────────────────────────────────────────
    @PutMapping("/{id}/extend")
    public ResponseEntity<ApiResponse<VisitorResponse>> extend(
            @PathVariable Long id,
            @Valid @RequestBody ExtendVisitRequest request) {
        return ResponseEntity.ok(visitorService.extendVisit(id, request));
    }

    // ── Resident confirms visitor left ────────────────────────────────────
    @PutMapping("/{id}/resident-confirm-left")
    public ResponseEntity<ApiResponse<VisitorResponse>> residentConfirmLeft(
            @PathVariable Long id) {
        return ResponseEntity.ok(visitorService.residentConfirmLeft(id));
    }

    // ── Option B: Resident reports visitor already left → notify guard ─────
    @PutMapping("/{id}/notify-guard-visitor-left")
    public ResponseEntity<ApiResponse<Void>> notifyGuardVisitorLeft(
            @PathVariable Long id) {
        return ResponseEntity.ok(visitorService.notifyGuardVisitorLeft(id));
    }

    // ── Delete (SUPER_ADMIN / SOCIETY_ADMIN) ──────────────────────────────
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteVisitor(@PathVariable Long id) {
        visitorService.deleteVisitor(id);
        return ResponseEntity.ok(ApiResponse.success("Visitor deleted", null));
    }
}