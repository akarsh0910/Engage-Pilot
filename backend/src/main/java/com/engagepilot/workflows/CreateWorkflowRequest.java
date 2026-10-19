package com.engagepilot.workflows;

import java.util.UUID;

public record CreateWorkflowRequest(
        String name,
        String triggerKeyword,
        String responseMessage,
        UUID socialAccountId,
        UUID workspaceId) {
}
