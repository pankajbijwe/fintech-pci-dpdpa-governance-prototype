package com.demo.audit.service;

import com.demo.audit.entity.AuditEntity;
import com.demo.audit.repository.AuditRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AuditService {

    private final AuditRepository repo;

    public AuditService(AuditRepository repo) {

        this.repo = repo;
    }

    public AuditEntity save(
            AuditEntity entity) {

        return repo.save(entity);
    }

    public List<AuditEntity> getAll() {

        return repo.findAll();
    }
}