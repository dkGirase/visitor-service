package com.digitalsociety.visitor.repository;

import com.digitalsociety.visitor.entity.Visitor;
import com.digitalsociety.visitor.enums.VisitStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface VisitorRepository extends JpaRepository<Visitor, Long>,
        JpaSpecificationExecutor<Visitor> {

    // Search last visitor by phone (for autofill)
    @Query("SELECT v FROM Visitor v WHERE v.phoneNumber = :phone ORDER BY v.createdAt DESC")
    Page<Visitor> findLatestByPhoneNumber(@Param("phone") String phone, Pageable pageable);

    // 2. Update the helper method to extract the first element
    default Optional<Visitor> findLatestByPhoneNumber(String phone) {
        Page<Visitor> result = findLatestByPhoneNumber(phone,
                org.springframework.data.domain.PageRequest.of(0, 1));

        return result.hasContent() ? Optional.of(result.getContent().get(0)) : Optional.empty();
    }

    // Active visit check - PENDING, APPROVED, or checked-in but not checked-out
    @Query("""
            SELECT v FROM Visitor v
            WHERE v.phoneNumber = :phone
              AND v.societyId = :societyId
              AND (
                v.status = 'PENDING'
                OR v.status = 'APPROVED'
                OR (v.inTime IS NOT NULL AND v.outTime IS NULL)
              )
            """)
    List<Visitor> findActiveVisit(@Param("phone") String phone,
                                  @Param("societyId") Long societyId);

    // Overdue visitors (scheduler)
    @Query("""
            SELECT v FROM Visitor v
            WHERE v.expectedOutTime < :now
              AND v.inTime IS NOT NULL
              AND v.outTime IS NULL
            """)
    List<Visitor> findOverdueVisitors(@Param("now") LocalDateTime now);

    // End-of-day auto close
    @Query("""
            SELECT v FROM Visitor v
            WHERE v.expectedOutTime < :now
              AND v.outTime IS NULL
              AND v.inTime IS NOT NULL
            """)
    List<Visitor> findUnclosedVisitors(@Param("now") LocalDateTime now);

    // All active visitors in a society
    @Query("""
            SELECT v FROM Visitor v
            WHERE v.societyId = :societyId
              AND v.inTime IS NOT NULL
              AND v.outTime IS NULL
            """)
    Page<Visitor> findActiveVisitorsBySociety(@Param("societyId") Long societyId,
                                              Pageable pageable);

    // Visitors by flat
    Page<Visitor> findByVisitingFlatId(Long flatId, Pageable pageable);

    // By phone number (history)
    Page<Visitor> findByPhoneNumber(String phoneNumber, Pageable pageable);

    // By society and status
    Page<Visitor> findBySocietyIdAndStatus(Long societyId, VisitStatus status,
                                           Pageable pageable);

    @Query("""
        SELECT v FROM Visitor v
        WHERE v.expectedOutTime < :now
          AND v.inTime IS NOT NULL
          AND v.outTime IS NULL
          AND v.societyId = :societyId
        """)
    Page<Visitor> findOverdueVisitorsBySociety(@Param("societyId") Long societyId,
                                               @Param("now") LocalDateTime now,
                                               Pageable pageable);
}