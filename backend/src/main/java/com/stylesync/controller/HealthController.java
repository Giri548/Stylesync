package com.stylesync.controller;

import com.stylesync.dto.common.ApiResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/health")
public class HealthController {

    private final String applicationName;

    public HealthController(@Value("${spring.application.name:stylesync-backend}") String applicationName) {
        this.applicationName = applicationName;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Map<String, String>>> checkHealth() {
        Map<String, String> details = new LinkedHashMap<>();
        details.put("status", "UP");
        details.put("service", applicationName);
        details.put("timestamp", Instant.now().toString());
        return ResponseEntity.ok(ApiResponse.ok("Service is healthy", details));
    }
}
