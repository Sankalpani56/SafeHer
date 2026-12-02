
package com.safeher.safeher.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

@Entity
@Table(name = "safe_journeys",
        indexes = @Index(name = "idx_journey_user",
                columnList = "user_id"))
public class SafeJourney {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Destination is required")
    @Size(max = 150)
    private String destination;

    @NotNull(message = "Start time is required")
    private LocalDateTime startTime;

    @NotNull(message = "Expected arrival time is required")
    private LocalDateTime expectedArrivalTime;

    private String status = "IN_PROGRESS";

    private boolean alertTriggered = false;

    private LocalDateTime alertTriggeredAt;

    private LocalDateTime createdAt;

    // SMS Demo details
    @Column(length = 1000)
    private String demoSmsRecipients;

    @Column(columnDefinition = "TEXT")
    private String demoSmsMessage;

    private LocalDateTime demoSmsCreatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getDestination() {
        return destination;
    }

    public void setDestination(String destination) {
        this.destination = destination;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getExpectedArrivalTime() {
        return expectedArrivalTime;
    }

    public void setExpectedArrivalTime(LocalDateTime expectedArrivalTime) {
        this.expectedArrivalTime = expectedArrivalTime;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public boolean isAlertTriggered() {
        return alertTriggered;
    }

    public void setAlertTriggered(boolean alertTriggered) {
        this.alertTriggered = alertTriggered;
    }

    public LocalDateTime getAlertTriggeredAt() {
        return alertTriggeredAt;
    }

    public void setAlertTriggeredAt(LocalDateTime alertTriggeredAt) {
        this.alertTriggeredAt = alertTriggeredAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public String getDemoSmsRecipients() {
        return demoSmsRecipients;
    }

    public void setDemoSmsRecipients(String demoSmsRecipients) {
        this.demoSmsRecipients = demoSmsRecipients;
    }

    public String getDemoSmsMessage() {
        return demoSmsMessage;
    }

    public void setDemoSmsMessage(String demoSmsMessage) {
        this.demoSmsMessage = demoSmsMessage;
    }

    public LocalDateTime getDemoSmsCreatedAt() {
        return demoSmsCreatedAt;
    }

    public void setDemoSmsCreatedAt(LocalDateTime demoSmsCreatedAt) {
        this.demoSmsCreatedAt = demoSmsCreatedAt;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }
}
