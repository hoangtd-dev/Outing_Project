package com.outingco.identity.controller;

import com.outingco.identity.dto.response.PingResponse;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Skeleton liveness endpoint. Container health checks use /actuator/health. */
@RestController
@RequestMapping("/api/identity")
public class PingController {

    private final String serviceName;

    public PingController(@Value("${spring.application.name}") String serviceName) {
        this.serviceName = serviceName;
    }

    @Operation(summary = "Ping the identity service")
    @GetMapping("/ping")
    public PingResponse ping() {
        return new PingResponse(serviceName, "UP");
    }
}
