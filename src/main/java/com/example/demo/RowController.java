package com.example.demo;

import jakarta.validation.Valid;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/rows")
public class RowController {
    private final RowService rowService;
    private final SimpMessagingTemplate messagingTemplate;

    public RowController(RowService rowService, SimpMessagingTemplate messagingTemplate) {
        this.rowService = rowService;
        this.messagingTemplate = messagingTemplate;
    }

    @GetMapping
    public List<GridRow> getRows() {
        return rowService.findAll();
    }

    @PostMapping
    public GridRow addRow(@Valid @RequestBody GridRow row) {
        GridRow saved = rowService.save(row);
        messagingTemplate.convertAndSend("/topic/rows", new RowUpdateEvent("UPSERT", saved));
        return saved;
    }
}
