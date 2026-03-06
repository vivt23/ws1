package com.example.demo;

import jakarta.validation.Valid;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

@Controller
public class RowWebSocketController {
    private final RowService rowService;
    private final SimpMessagingTemplate messagingTemplate;

    public RowWebSocketController(RowService rowService, SimpMessagingTemplate messagingTemplate) {
        this.rowService = rowService;
        this.messagingTemplate = messagingTemplate;
    }

    @MessageMapping("/rows.add")
    public void addRow(@Valid @Payload GridRow row) {
        GridRow saved = rowService.save(row);
        messagingTemplate.convertAndSend("/topic/rows", new RowUpdateEvent("UPSERT", saved));
    }
}
