package com.demo.audit.controller;

import com.demo.audit.service.AuditService;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AuditController {

    private final AuditService service;

    public AuditController(
            AuditService service) {

        this.service = service;
    }

    @GetMapping("/health")
    public String health() {

        return "Audit Service Running";
    }

    @GetMapping("/audit/count")
    public long count() {

        return service.getAll().size();
    }
}