package com.schmidt.benedikt.payroll_accounting.repository;

import com.schmidt.benedikt.payroll_accounting.domain.ExternalSyncTime;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ExternalSyncRepository extends MongoRepository<ExternalSyncTime, String>{
    ExternalSyncTime findBySystem(String system);
}
