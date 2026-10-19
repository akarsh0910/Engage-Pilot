package com.engagepilot.auth;

import java.util.UUID;

public record AuthResponse(String token, UUID userId, UUID workspaceId) {
}
