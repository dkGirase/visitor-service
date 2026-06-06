package com.digitalsociety.visitor.dto.request;

import com.digitalsociety.visitor.enums.VisitStatus;
import com.digitalsociety.visitor.enums.VisitType;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

@Data
public class VisitorSearchRequest {

    // From spec filters:
    // status, visitType, flatId, societyId, dateRange, visitorName, phoneNumber

    private Long societyId;

    private Long flatId;

    private VisitStatus status;

    private VisitType visitType;

    private String visitorName;       // searches firstName + lastName

    private String phoneNumber;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime dateFrom;   // createdAt >= dateFrom

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime dateTo;     // createdAt <= dateTo
}