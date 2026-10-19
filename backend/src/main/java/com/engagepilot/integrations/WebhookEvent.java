package com.engagepilot.integrations;

import java.time.OffsetDateTime;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "webhook_events")
public class WebhookEvent {

    @Id
    private UUID id;

    @Column(nullable = false)
    private String platform;

    @Column(name = "external_event_id", nullable = false, unique = true)
    private String externalEventId;

    @Column(name = "event_type", nullable = false)
    private String eventType;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String payload;

    @Column(name = "processing_status", nullable = false)
    private String processingStatus;

    @Column(name = "received_at", nullable = false)
    private OffsetDateTime receivedAt;

    protected WebhookEvent() {
    }

    public WebhookEvent(
            String platform,
            String externalEventId,
            String eventType,
            String payload,
            String processingStatus) {
        this.platform = platform;
        this.externalEventId = externalEventId;
        this.eventType = eventType;
        this.payload = payload;
        this.processingStatus = processingStatus;
    }

    @PrePersist
    protected void onCreate() {
        if (id == null) {
            id = UUID.randomUUID();
        }
        if (receivedAt == null) {
            receivedAt = OffsetDateTime.now();
        }
    }

    public UUID getId() {
        return id;
    }

    public String getPlatform() {
        return platform;
    }

    public String getExternalEventId() {
        return externalEventId;
    }

    public String getEventType() {
        return eventType;
    }

    public String getPayload() {
        return payload;
    }

    public String getProcessingStatus() {
        return processingStatus;
    }

    public void setProcessingStatus(String processingStatus) {
        this.processingStatus = processingStatus;
    }

    public OffsetDateTime getReceivedAt() {
        return receivedAt;
    }
}
