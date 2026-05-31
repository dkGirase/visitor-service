package com.digitalsociety.visitor.dto.response;

import com.digitalsociety.visitor.enums.VisitStatus;
import com.digitalsociety.visitor.enums.VisitType;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class VisitorResponse {

    private Long id;
    private Long societyId;
    private String firstName;
    private String lastName;
    private String phoneNumber;
    private String imageUrl;
    private String vehicleNumber;
    private Long visitingFlatId;
    private VisitType visitType;
    private String reasonForVisit;
    private Long approvedByUserId;
    private LocalDateTime approvedAt;
    private Long checkedInByGuardId;
    private LocalDateTime inTime;
    private LocalDateTime expectedOutTime;
    private Long checkedOutByGuardId;
    private LocalDateTime outTime;
    private VisitStatus status;
    private Boolean autoCheckedOut;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}