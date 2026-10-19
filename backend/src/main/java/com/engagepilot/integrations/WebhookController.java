package com.engagepilot.integrations;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/webhooks/meta")
public class WebhookController {

    private static final String VERIFY_TOKEN = "engagepilot_meta_secret_123";

    private final WebhookEventRepository webhookEventRepository;

    public WebhookController(WebhookEventRepository webhookEventRepository) {
        this.webhookEventRepository = webhookEventRepository;
    }

    @GetMapping(produces = MediaType.TEXT_PLAIN_VALUE)
    public ResponseEntity<String> verifyWebhook(
            @RequestParam(name = "hub.mode", required = false) String mode,
            @RequestParam(name = "hub.challenge", required = false) String challenge,
            @RequestParam(name = "hub.verify_token", required = false) String verifyToken) {
        if (!"subscribe".equals(mode)
                || !VERIFY_TOKEN.equals(verifyToken)
                || challenge == null) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("");
        }
        return ResponseEntity.ok().contentType(MediaType.TEXT_PLAIN).body(challenge);
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> receiveWebhook(@RequestBody String payload) {
        WebhookEvent event = new WebhookEvent(
                "META",
                UUID.randomUUID().toString(),
                "META_WEBHOOK",
                payload,
                "RECEIVED");
        webhookEventRepository.save(event);
        return ResponseEntity.ok().build();
    }
}
