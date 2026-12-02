
package com.safeher.safeher.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "incident_reports",
        indexes = {
                @Index(name = "idx_incident_reported_at", columnList = "reported_at")
        }
)
public class IncidentReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Reporter name is required")
    @Size(max = 100, message = "Name cannot exceed 100 characters")
    @Column(nullable = false, length = 100)
    private String reporterName;

    @NotBlank(message = "Please select an incident type")
    @Size(max = 50, message = "Incident type is too long")
    @Column(nullable = false, length = 50)
    private String incidentType;

    @NotBlank(message = "Please provide an incident description")
    @Size(min = 10, max = 2000,
            message = "Description must contain 10 to 2000 characters")
    @Column(nullable = false, length = 2000)
    private String description;

    @Size(max = 255, message = "Location cannot exceed 255 characters")
    @Column(length = 255)
    private String location;

    @Column(nullable = false, updatable = false)
    private LocalDateTime reportedAt;

    public IncidentReport() {
    }

    @PrePersist
    public void prePersist() {
        if (reportedAt == null) {
            reportedAt = LocalDateTime.now();
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getReporterName() {
        return reporterName;
    }

    public void setReporterName(String reporterName) {
        this.reporterName = reporterName;
    }

    public String getIncidentType() {
        return incidentType;
    }

    public void setIncidentType(String incidentType) {
        this.incidentType = incidentType;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public LocalDateTime getReportedAt() {
        return reportedAt;
    }

    public void setReportedAt(LocalDateTime reportedAt) {
        this.reportedAt = reportedAt;
    }
}
