package com.digitalsociety.visitor.service;

import com.digitalsociety.visitor.dto.request.*;
import com.digitalsociety.visitor.dto.response.ApiResponse;
import com.digitalsociety.visitor.dto.response.SearchByPhoneResponse;
import com.digitalsociety.visitor.dto.response.VisitorResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

public interface VisitorService {

    SearchByPhoneResponse searchByPhone(SearchByPhoneRequest request);

    ApiResponse<VisitorResponse> createVisitor(CreateVisitorRequest request,
                                               MultipartFile image);

    ApiResponse<VisitorResponse> approveVisitor(Long id);

    ApiResponse<VisitorResponse> rejectVisitor(Long id, ApproveRejectRequest request);

    ApiResponse<VisitorResponse> checkIn(Long id);

    ApiResponse<VisitorResponse> checkOut(Long id);

    ApiResponse<VisitorResponse> updateVisitor(Long id, UpdateVisitorRequest request);

    ApiResponse<VisitorResponse> extendVisit(Long id, ExtendVisitRequest request);

    ApiResponse<VisitorResponse> residentConfirmLeft(Long id);

    ApiResponse<VisitorResponse> getVisitorById(Long id);

    Page<VisitorResponse> getAllVisitors(Long societyId, String status, Pageable pageable);

    Page<VisitorResponse> getActiveVisitors(Long societyId, Pageable pageable);

    Page<VisitorResponse> getVisitorsByPhone(String phone, Pageable pageable);

    void deleteVisitor(Long id);

    ApiResponse<Void> notifyGuardVisitorLeft(Long id);

    Page<VisitorResponse> getOverdueVisitors(Long societyId, Pageable pageable);

    Page<VisitorResponse> searchVisitors(VisitorSearchRequest request, Pageable pageable);
}