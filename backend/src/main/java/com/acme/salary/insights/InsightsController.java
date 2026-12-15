package com.acme.salary.insights;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/insights")
public class InsightsController {

    private final InsightsService service;

    public InsightsController(InsightsService service) {
        this.service = service;
    }

    @GetMapping("/summary")
    public OrgSummary summary() {
        return service.summary();
    }

    @GetMapping("/pay")
    public PayInsight pay(@RequestParam GroupBy groupBy, @RequestParam(required = false) String country) {
        return service.payBy(groupBy, country);
    }
}
