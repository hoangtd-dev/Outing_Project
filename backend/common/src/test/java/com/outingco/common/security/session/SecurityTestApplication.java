package com.outingco.common.security.session;

import org.springframework.boot.SpringBootConfiguration;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** Minimal boot configuration for web-slice tests of the shared security (no JPA). */
@SpringBootConfiguration
public class SecurityTestApplication {

    @RestController
    public static class PingTestController {
        @GetMapping("/api/test/ping")
        public String ping() {
            return "UP";
        }
    }
}
