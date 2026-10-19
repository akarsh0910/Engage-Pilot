package com.engagepilot.workflows;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.engagepilot.integrations.WebhookEvent;
import com.engagepilot.integrations.WebhookEventRepository;

@Service
public class WorkflowEngineService {

    private static final Logger logger = LoggerFactory.getLogger(WorkflowEngineService.class);

    private final WorkflowRepository workflowRepository;
    private final WorkflowExecutionRepository workflowExecutionRepository;
    private final WebhookEventRepository webhookEventRepository;

    public WorkflowEngineService(
            WorkflowRepository workflowRepository,
            WorkflowExecutionRepository workflowExecutionRepository,
            WebhookEventRepository webhookEventRepository) {
        this.workflowRepository = workflowRepository;
        this.workflowExecutionRepository = workflowExecutionRepository;
        this.webhookEventRepository = webhookEventRepository;
    }

    @Transactional
    public void processCommentEvent(WebhookEvent event, UUID socialAccountId, String commentText) {
        if (workflowExecutionRepository.existsByEventId(event.getId())) {
            logger.info("Skipping already processed webhook event {}", event.getId());
            return;
        }

        List<Workflow> workflows = workflowRepository.findBySocialAccountIdAndStatus(
                socialAccountId, "ACTIVE");
        String normalizedComment = commentText.toLowerCase(Locale.ROOT);
        boolean matched = false;

        for (Workflow workflow : workflows) {
            String keyword = workflow.getTriggerKeyword();
            if (normalizedComment.contains(keyword.toLowerCase(Locale.ROOT))) {
                workflowExecutionRepository.save(new WorkflowExecution(
                        workflow.getId(),
                        event.getId(),
                        "SUCCEEDED",
                        keyword,
                        workflow.getResponseMessage(),
                        null));
                matched = true;
                logger.info("[SIMULATED IG DM] Sending to user: {}", workflow.getResponseMessage());
            } else {
                workflowExecutionRepository.save(new WorkflowExecution(
                        workflow.getId(),
                        event.getId(),
                        "SKIPPED",
                        null,
                        null,
                        null));
            }
        }

        if (matched) {
            event.setProcessingStatus("PROCESSED");
            webhookEventRepository.save(event);
        }
    }
}
