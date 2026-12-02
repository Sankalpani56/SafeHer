
package com.safeher.safeher.service;

import com.safeher.safeher.entity.IncidentReport;
import com.safeher.safeher.repository.IncidentReportRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Service
public class IncidentReportService {

    private final IncidentReportRepository reportRepository;

    private static final Set<String> ALLOWED_INCIDENT_TYPES = Set.of(
            "Harassment",
            "Stalking",
            "Domestic Violence",
            "Online Abuse",
            "Other"
    );

    public IncidentReportService(
            IncidentReportRepository reportRepository) {

        this.reportRepository = reportRepository;
    }

    // Save a new incident report
    @Transactional
    public IncidentReport saveReport(IncidentReport report) {

        if (report == null) {
            throw new IllegalArgumentException(
                    "Incident report is required"
            );
        }

        // Prevent updating an existing report through this method
        report.setId(null);

        // Clean input values
        if (report.getReporterName() != null) {
            report.setReporterName(
                    report.getReporterName().trim()
            );
        }

        if (report.getIncidentType() != null) {
            report.setIncidentType(
                    report.getIncidentType().trim()
            );
        }

        if (report.getDescription() != null) {
            report.setDescription(
                    report.getDescription().trim()
            );
        }

        if (report.getLocation() != null) {
            String location = report.getLocation().trim();

            report.setLocation(
                    location.isEmpty() ? null : location
            );
        }

        // Validate incident type
        if (!ALLOWED_INCIDENT_TYPES.contains(
                report.getIncidentType())) {

            throw new IllegalArgumentException(
                    "Please select a valid incident type"
            );
        }

        return reportRepository.save(report);
    }

    // Get all reports - newest first
    @Transactional(readOnly = true)
    public List<IncidentReport> getAllReports() {

        return reportRepository
                .findAllByOrderByReportedAtDesc();
    }

    // Get reports by incident type
    @Transactional(readOnly = true)
    public List<IncidentReport> getReportsByType(
            String incidentType) {

        if (incidentType == null ||
                !ALLOWED_INCIDENT_TYPES.contains(
                        incidentType.trim())) {

            throw new IllegalArgumentException(
                    "Invalid incident type"
            );
        }

        return reportRepository
                .findByIncidentTypeOrderByReportedAtDesc(
                        incidentType.trim()
                );
    }

    // Get total number of reports
    @Transactional(readOnly = true)
    public long getTotalReports() {

        return reportRepository.count();
    }

    // Delete an incident report
    @Transactional
    public void deleteReport(Long id) {

        if (id == null ||
                !reportRepository.existsById(id)) {

            throw new IllegalArgumentException(
                    "Incident report not found"
            );
        }

        reportRepository.deleteById(id);
    }
}
