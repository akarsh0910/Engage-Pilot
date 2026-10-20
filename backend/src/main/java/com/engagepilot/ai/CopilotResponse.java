package com.engagepilot.ai;

import java.util.List;

public class CopilotResponse {
    private String triggerKeyword;
    private String responseMessage;
    private List<String> publicReplyVariations;

    // Getters and Setters
    public String getTriggerKeyword() { return triggerKeyword; }
    public void setTriggerKeyword(String triggerKeyword) { this.triggerKeyword = triggerKeyword; }
    
    public String getResponseMessage() { return responseMessage; }
    public void setResponseMessage(String responseMessage) { this.responseMessage = responseMessage; }
    
    public List<String> getPublicReplyVariations() { return publicReplyVariations; }
    public void setPublicReplyVariations(List<String> publicReplyVariations) { this.publicReplyVariations = publicReplyVariations; }
}