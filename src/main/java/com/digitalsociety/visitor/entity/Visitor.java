package com.digitalsociety.visitor.entity;

import com.digitalsociety.visitor.enums.VisitStatus;
import com.digitalsociety.visitor.enums.VisitType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;

@Entity
@Table(name = "visitors")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Visitor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "society_id", nullable = false)
    private Long societyId;

    @Column(name = "first_name", nullable = false, length = 50)
    private String firstName;

    @Column(name = "last_name", length = 50)
    private String lastName;

    @Column(name = "phone_number", nullable = false, length = 15)
    private String phoneNumber;

    @Column(name = "image_url")
    private String imageUrl;

    @Column(name = "vehicle_number", length = 20)
    private String vehicleNumber;

    @Column(name = "visiting_flat_id", nullable = false)
    private Long visitingFlatId;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM) // Tells Hibernate it's a native DB Enum
    @Column(name = "visit_type", nullable = false)
    private VisitType visitType;

    @Column(name = "reason_for_visit", columnDefinition = "TEXT")
    private String reasonForVisit;

    @Column(name = "approved_by_user_id")
    private Long approvedByUserId;

    @Column(name = "approved_at")
    private LocalDateTime approvedAt;

    @Column(name = "checked_in_by_guard_id")
    private Long checkedInByGuardId;

    @Column(name = "in_time")
    private LocalDateTime inTime;

    @Column(name = "expected_out_time")
    private LocalDateTime expectedOutTime;

    @Column(name = "checked_out_by_guard_id")
    private Long checkedOutByGuardId;

    @Column(name = "out_time")
    private LocalDateTime outTime;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM) // Tells Hibernate it's a native DB Enum
    @Column(name = "status")
    @Builder.Default
    private VisitStatus status = VisitStatus.PENDING;

    @Column(name = "auto_checked_out")
    @Builder.Default
    private Boolean autoCheckedOut = false;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}