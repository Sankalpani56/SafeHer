
package com.safeher.safeher.repository;

import com.safeher.safeher.entity.IncidentReport;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface IncidentReportRepository
        extends JpaRepository<IncidentReport, Long> {

    // Get all reports with newest reports first
    List<IncidentReport> findAllByOrderByReportedAtDesc();

    // Find reports by incident type
    List<IncidentReport> findByIncidentTypeOrderByReportedAtDesc(
            String incidentType
    );

    // Count reports by incident type
    long countByIncidentType(String incidentType);

    // Get reports submitted after a specific date and time
    List<IncidentReport> findByReportedAtAfterOrderByReportedAtDesc(
            LocalDateTime dateTime
    );
}
