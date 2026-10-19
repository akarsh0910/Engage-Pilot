package com.engagepilot.workflows;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.engagepilot.integrations.SocialAccount;
import com.engagepilot.integrations.SocialAccountRepository;
import com.engagepilot.users.User;
import com.engagepilot.workspaces.WorkspaceRepository;

@RestController
@RequestMapping("/api/workflows")
public class WorkflowController {

    private final WorkflowRepository workflowRepository;
    private final SocialAccountRepository socialAccountRepository;
    private final WorkspaceRepository workspaceRepository;

    public WorkflowController(
            WorkflowRepository workflowRepository,
            SocialAccountRepository socialAccountRepository,
            WorkspaceRepository workspaceRepository) {
        this.workflowRepository = workflowRepository;
        this.socialAccountRepository = socialAccountRepository;
        this.workspaceRepository = workspaceRepository;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Workflow createWorkflow(
            @RequestBody CreateWorkflowRequest request,
            @AuthenticationPrincipal User user) {
        requireWorkspaceOwner(request.workspaceId(), user);
        SocialAccount socialAccount = socialAccountRepository.findById(request.socialAccountId())
                .filter(account -> account.getWorkspaceId().equals(request.workspaceId()))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Social account not found in this workspace"));

        Workflow workflow = new Workflow(
                request.workspaceId(),
                socialAccount.getId(),
                request.name(),
                request.triggerKeyword(),
                request.responseMessage());
        return workflowRepository.save(workflow);
    }

    @GetMapping
    public List<Workflow> listWorkflows(
            @RequestParam UUID workspaceId,
            @AuthenticationPrincipal User user) {
        requireWorkspaceOwner(workspaceId, user);
        return workflowRepository.findByWorkspaceId(workspaceId);
    }

    @PatchMapping("/{id}/toggle-status")
    public Workflow toggleWorkflowStatus(
            @PathVariable UUID id,
            @AuthenticationPrincipal User user) {
        Workflow workflow = workflowRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Workflow not found"));
        requireWorkspaceOwner(workflow.getWorkspaceId(), user);
        workflow.setStatus("ACTIVE".equals(workflow.getStatus()) ? "PAUSED" : "ACTIVE");
        return workflowRepository.save(workflow);
    }

    private void requireWorkspaceOwner(UUID workspaceId, User user) {
        if (workspaceId == null || user == null
                || !workspaceRepository.existsByIdAndOwnerUserId(workspaceId, user.getId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Workspace not found");
        }
    }
}
