package com.digitalsociety.visitor.service;

import com.digitalsociety.visitor.entity.Visitor;
import com.digitalsociety.visitor.enums.VisitStatus;
import com.digitalsociety.visitor.event.KafkaEventPublisher;
import com.digitalsociety.visitor.event.VisitorEvent;
import com.digitalsociety.visitor.repository.VisitorRepository;
import com.digitalsociety.visitor.websocket.VisitorWebSocketService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@EnableScheduling
public class SchedulerService {

    private final VisitorRepository      visitorRepository;
    private final KafkaEventPublisher    kafkaPublisher;
    private final VisitorWebSocketService webSocketService;

    /**
     * Every 15 minutes — notify residents about overdue visitors.
     */
    @Scheduled(cron = "0 */15 * * * *")
    @Transactional(readOnly = true)
    public void notifyOverdueVisitors() {
        List<Visitor> overdue = visitorRepository.findOverdueVisitors(LocalDateTime.now());
        log.info("[Scheduler] Found {} overdue visitors", overdue.size());

        for (Visitor v : overdue) {
            String msg = String.format(
                    "Visitor %s %s was expected to leave at %s. Is visitor still inside?",
                    v.getFirstName(), v.getLastName(), v.getExpectedOutTime()
            );
            webSocketService.notifyFlat(v.getVisitingFlatId(), msg);
        }
    }

    /**
     * End-of-day scheduler — 11:59 PM — auto-close all unclosed visits.
     */
    @Scheduled(cron = "0 59 23 * * *")
    @Transactional
    public void autoCloseUnclosedVisits() {
        List<Visitor> unclosed = visitorRepository.findUnclosedVisitors(LocalDateTime.now());
        log.info("[Scheduler] Auto-closing {} visitors at end of day", unclosed.size());

        for (Visitor v : unclosed) {
            v.setOutTime(LocalDateTime.now());
            v.setAutoCheckedOut(true);
            v.setStatus(VisitStatus.COMPLETED);
            visitorRepository.save(v);

            VisitorEvent event = VisitorEvent.of(
                    "VISITOR_AUTO_CHECKED_OUT",
                    v.getId(), v.getSocietyId(), v.getVisitingFlatId(),
                    v.getFirstName() + " " + v.getLastName(),
                    v.getPhoneNumber(), v.getVisitType(), VisitStatus.COMPLETED, null
            );
            kafkaPublisher.publishVisitorAutoCheckedOut(event);
        }
    }
}