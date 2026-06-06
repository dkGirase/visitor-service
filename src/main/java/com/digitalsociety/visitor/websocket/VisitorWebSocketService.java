package com.digitalsociety.visitor.websocket;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class VisitorWebSocketService {

    private final SimpMessagingTemplate messagingTemplate;

    // Notify a specific flat (owner/tenant)
    public void notifyFlat(Long flatId, String message) {
        String destination = "/topic/flat/" + flatId;
        log.info("WebSocket → flat {}: {}", flatId, message);
        messagingTemplate.convertAndSend(destination, message);
    }

    // Notify a specific guard
    public void notifyGuard(Long guardId, String message) {
        String destination = "/topic/guard/" + guardId;
        log.info("WebSocket → guard {}: {}", guardId, message);
        messagingTemplate.convertAndSend(destination, message);
    }

    // Broadcast to ALL guards in a society (fallback when no specific guard)
    public void notifyGuardsBySociety(Long societyId, String message) {
        String destination = "/topic/society/" + societyId + "/guards";
        log.info("WebSocket → all guards in society {}: {}", societyId, message);
        messagingTemplate.convertAndSend(destination, message);
    }

    // General society broadcast
    public void notifySociety(Long societyId, String message) {
        String destination = "/topic/society/" + societyId;
        messagingTemplate.convertAndSend(destination, message);
    }
}