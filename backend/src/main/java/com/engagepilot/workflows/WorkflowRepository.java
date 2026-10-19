package com.engagepilot.workflows;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkflowRepository extends JpaRepository<Workflow, UUID> {

    List<Workflow> findByWorkspaceId(UUID workspaceId);

    List<Workflow> findBySocialAccountIdAndStatus(UUID socialAccountId, String status);

    Optional<Workflow> findByIdAndWorkspaceId(UUID id, UUID workspaceId);
}
