package com.engagepilot.ai;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/copilot")
public class CopilotController {

    private final CopilotService copilotService;

    public CopilotController(CopilotService copilotService) {
        this.copilotService = copilotService;
    }

    @PostMapping("/generate")
    public ResponseEntity<CopilotResponse> generate(@RequestBody CopilotRequest request) {
        CopilotResponse response = copilotService.generateWorkflow(request.getPrompt());
        return ResponseEntity.ok(response);
    }
}