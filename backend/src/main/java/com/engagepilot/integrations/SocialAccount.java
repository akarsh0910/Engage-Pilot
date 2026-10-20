package com.engagepilot.integrations;

import java.time.OffsetDateTime;
import java.util.UUID;

import com.engagepilot.integrations.security.AesEncryptor;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

@Entity
@Table(name = "social_accounts")
public class SocialAccount {

    @Id
    private UUID id;

    @Column(name = "workspace_id", nullable = false)
    private UUID workspaceId;

    @Column(nullable = false)
    private String platform;

    @Column(name = "external_account_id", nullable = false)
    private String externalAccountId;

    @Column(name = "display_name")
    private String displayName;

    @Column(nullable = false)
    private String status;

    @Convert(converter = AesEncryptor.class)
    @Column(name = "token_secret_ref", columnDefinition = "TEXT")
    private String tokenSecretRef;

    @Column(name = "connected_at", nullable = false)
    private OffsetDateTime connectedAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    protected SocialAccount() {
    }

    public SocialAccount(
            UUID workspaceId,
            String platform,
            String externalAccountId,
            String displayName,
            String status,
            String tokenSecretRef) {
        this.workspaceId = workspaceId;
        this.platform = platform;
        this.externalAccountId = externalAccountId;
        this.displayName = displayName;
        this.status = status;
        this.tokenSecretRef = tokenSecretRef;
    }

    @PrePersist
    protected void onCreate() {
        OffsetDateTime now = OffsetDateTime.now();
        if (id == null) {
            id = UUID.randomUUID();
        }
        if (connectedAt == null) {
            connectedAt = now;
        }
        if (updatedAt == null) {
            updatedAt = now;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = OffsetDateTime.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getWorkspaceId() {
        return workspaceId;
    }

    public String getPlatform() {
        return platform;
    }

    public String getExternalAccountId() {
        return externalAccountId;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getTokenSecretRef() {
        return tokenSecretRef;
    }

    public void setTokenSecretRef(String tokenSecretRef) {
        this.tokenSecretRef = tokenSecretRef;
    }

    public OffsetDateTime getConnectedAt() {
        return connectedAt;
    }

    public OffsetDateTime getUpdatedAt() {
        return updatedAt;
    }
}