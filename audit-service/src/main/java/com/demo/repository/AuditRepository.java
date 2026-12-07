package com.demo.audit.repository;

import com.demo.audit.entity.AuditEntity;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditRepository
        extends JpaRepository<AuditEntity,String> {
}