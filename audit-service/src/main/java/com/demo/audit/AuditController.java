package com.demo.audit;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AuditController {

    @GetMapping("/health")
    public String health() {

        return "Audit Service Running";
    }
}