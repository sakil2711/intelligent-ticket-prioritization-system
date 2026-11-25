
package com.ticket.system.controller;

import com.ticket.system.dto.AgentWorkloadResponse;
import com.ticket.system.service.AgentWorkloadService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/agents")
public class AgentWorkloadController {

    private final AgentWorkloadService agentWorkloadService;

    public AgentWorkloadController(
            AgentWorkloadService agentWorkloadService) {
        this.agentWorkloadService = agentWorkloadService;
    }

    // Allow only authenticated AGENT accounts to use these endpoints.
    private void requireAgent() {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getName())) {
            throw new AccessDeniedException("Please log in first.");
        }

        // Authentication name is the user's email in this application.
        // Resolve the actual role through the authenticated account.
        // See the service/repository-backed check below.
        if (!isAgentAccount(authentication.getName())) {
            throw new AccessDeniedException(
                    "Only support agents can access workload information.");
        }
    }

    private boolean isAgentAccount(String email) {
        return agentWorkloadService.isAgentEmail(email);
    }

    @GetMapping("/{agent}/workload")
    public AgentWorkloadResponse getAgentWorkload(
            @PathVariable String agent) {
        requireAgent();
        return agentWorkloadService.getAgentWorkload(agent);
    }

    @GetMapping("/workload")
    public List<AgentWorkloadResponse> getAllAgentWorkloads() {
        requireAgent();
        return agentWorkloadService.getAllAgentWorkloads();
    }

    @GetMapping("/recommend")
    public RecommendationResponse recommendAgent() {
        requireAgent();
        return new RecommendationResponse(
                agentWorkloadService.recommendLeastLoadedAgent());
    }

    public record RecommendationResponse(String agent) {}
}
