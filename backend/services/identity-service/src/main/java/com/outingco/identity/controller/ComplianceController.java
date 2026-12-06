package com.outingco.identity.controller;

import com.outingco.identity.dto.response.ComplianceResponse;
import com.outingco.identity.service.compliance.ComplianceEvaluator;
import com.outingco.identity.service.compliance.ComplianceKind;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * T12-3 STUB (tester): GET /api/identity/users/{userId}/compliance?kind=DRIVER&date=YYYY-MM-DD[&childrenAttending=true]
 * for any authenticated caller (other services pass the session local date, WS-04.2). date and kind required (400).
 */
@RestController
public class ComplianceController {

    private final ComplianceEvaluator evaluator;

    public ComplianceController(ComplianceEvaluator evaluator) {
        this.evaluator = evaluator;
    }

    @GetMapping("/api/identity/users/{userId}/compliance")
    public ComplianceResponse compliance(@PathVariable Long userId, @RequestParam ComplianceKind kind,
                                         @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                                         @RequestParam(defaultValue = "false") boolean childrenAttending) {
        throw new UnsupportedOperationException("T12-3 not implemented");
    }
}
