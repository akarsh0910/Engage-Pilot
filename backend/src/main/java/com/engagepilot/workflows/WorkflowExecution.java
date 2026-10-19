package com.engagepilot.workflows;

import java.time.OffsetDateTime;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "workflow_executions")
public class WorkflowExecution {

    @Id
    private UUID id;

    @Column(name = "workflow_id", nullable = false)
    private UUID workflowId;

    @Column(name = "event_id", nullable = false)
    private UUID eventId;

    @Column(nullable = false)
    private String status;

    @Column(name = "matched_keyword")
    private String matchedKeyword;

    @Column(name = "response_sent", columnDefinition = "TEXT")
    private String responseSent;

    @Column(name = "error_summary", columnDefinition = "TEXT")
    private String errorSummary;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    protected WorkflowExecution() {
    }

    public WorkflowExecution(
            UUID workflowId,
            UUID eventId,
            String status,
            String matchedKeyword,
            String responseSent,
            String errorSummary) {
        this.workflowId = workflowId;
        this.eventId = eventId;
        this.status = status;
        this.matchedKeyword = matchedKeyword;
        this.responseSent = responseSent;
        this.errorSummary = errorSummary;
    }

    @PrePersist
    protected void onCreate() {
        if (id == null) {
            id = UUID.randomUUID();
        }
        if (createdAt == null) {
            createdAt = OffsetDateTime.now();
        }
    }

    public UUID getId() {
        return id;
    }

    public UUID getWorkflowId() {
        return workflowId;
    }

    public UUID getEventId() {
        return eventId;
    }

    public String getStatus() {
        return status;
    }

    public String getMatchedKeyword() {
        return matchedKeyword;
    }

    public String getResponseSent() {
        return responseSent;
    }

    public String getErrorSummary() {
        return errorSummary;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }
}
