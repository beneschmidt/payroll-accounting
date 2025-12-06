package com.schmidt.benedikt.payroll_accounting.domain.external_sync_time;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/**
 * Sync times for sync jobs connected to external systems to make sure time based synchronizations
 * know which data was already pulled, even after a reboot
 */
@Entity
@Table(name="external_sync_times")
public class ExternalSyncTime {

    @Id
    private String system;
    @Column(nullable = false)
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
