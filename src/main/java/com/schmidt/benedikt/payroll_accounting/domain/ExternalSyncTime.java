package com.schmidt.benedikt.payroll_accounting.domain;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.FieldType;

import java.time.LocalDateTime;

/**
 * Sync times for sync jobs connected to external systems to make sure time based synchronizations
 * know which data was already pulled, even after a reboot
 */
@Document(collection = "externalsynctime")
public class ExternalSyncTime {

    @Id
    private String system;

    @Field(targetType = FieldType.STRING)
    private LocalDateTime syncTime;

    public String getSystem() {
        return system;
    }

    public void setSystem(String system) {
        this.system = system;
    }

    public LocalDateTime getSyncTime() {
        return syncTime;
    }

    public void setSyncTime(LocalDateTime syncTime) {
        this.syncTime = syncTime;
    }

    @Override
    public String toString() {
        return "ExternalSyncTime{" +
                "system='" + system + '\'' +
                ", syncTime=" + syncTime +
                '}';
    }
}
