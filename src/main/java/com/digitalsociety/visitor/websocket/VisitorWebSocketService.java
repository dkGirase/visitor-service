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

    public void notifyFlat(Long flatId, String message) {
        String destination = "/topic/flat/" + flatId;
        log.info("WebSocket notification to flat {}: {}", flatId, message);
        messagingTemplate.convertAndSend(destination, message);
    }

    public void notifyGuard(Long guardId, String message) {
        String destination = "/topic/guard/" + guardId;
        log.info("WebSocket notification to guard {}: {}", guardId, message);
        messagingTemplate.convertAndSend(destination, message);
    }

    public void notifySociety(Long societyId, String message) {
        String destination = "/topic/society/" + societyId;
        messagingTemplate.convertAndSend(destination, message);
    }
}