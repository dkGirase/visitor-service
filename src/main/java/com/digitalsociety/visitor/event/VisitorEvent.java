package com.digitalsociety.visitor.event;

import com.digitalsociety.visitor.enums.VisitStatus;
import com.digitalsociety.visitor.enums.VisitType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VisitorEvent {

    private String eventType;          // VISITOR_CREATED, VISITOR_APPROVED, etc.
    private Long visitorId;
    private Long societyId;
    private Long visitingFlatId;
    private String visitorName;
    private String phoneNumber;
    private VisitType visitType;
    private VisitStatus status;
    private Long actorUserId;          // who triggered the event
    private LocalDateTime eventTime;
    private String additionalInfo;

    public static VisitorEvent of(String eventType, Long visitorId, Long societyId,
                                  Long flatId, String visitorName, String phone,
                                  VisitType visitType, VisitStatus status, Long actorId) {
        return VisitorEvent.builder()
                .eventType(eventType)
                .visitorId(visitorId)
                .societyId(societyId)
                .visitingFlatId(flatId)
                .visitorName(visitorName)
                 .phoneNumber(phone)
                .visitType(visitType)
                .status(status)
                .actorUserId(actorId)
                .eventTime(LocalDateTime.now())
                .build();
    }
}