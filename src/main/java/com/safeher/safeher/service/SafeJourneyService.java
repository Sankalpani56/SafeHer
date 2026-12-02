
package com.safeher.safeher.service;

import com.safeher.safeher.entity.SafeJourney;
import com.safeher.safeher.entity.User;
import com.safeher.safeher.entity.EmergencyContact;
import com.safeher.safeher.repository.SafeJourneyRepository;
import com.safeher.safeher.repository.EmergencyContactRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class SafeJourneyService {

    private final SafeJourneyRepository journeyRepository;
    private final EmergencyContactRepository contactRepository;

    public SafeJourneyService(
            SafeJourneyRepository journeyRepository,
            EmergencyContactRepository contactRepository) {
        this.journeyRepository = journeyRepository;
        this.contactRepository = contactRepository;
    }

    public SafeJourney createJourney(
            String destination,
            LocalDateTime startTime,
            LocalDateTime expectedArrivalTime,
            User user) {

        if (destination == null || destination.trim().isEmpty()) {
            throw new IllegalArgumentException("Destination is required");
        }

        if (startTime == null || expectedArrivalTime == null) {
            throw new IllegalArgumentException("Journey times are required");
        }

        if (!expectedArrivalTime.isAfter(startTime)) {
            throw new IllegalArgumentException(
                    "Arrival time must be after start time");
        }

        SafeJourney journey = new SafeJourney();

        journey.setDestination(destination.trim());
        journey.setStartTime(startTime);
        journey.setExpectedArrivalTime(expectedArrivalTime);
        journey.setStatus("IN_PROGRESS");
        journey.setAlertTriggered(false);
        journey.setUser(user);

        return journeyRepository.save(journey);
    }

    public List<SafeJourney> getUserJourneys(User user) {
        return journeyRepository.findByUserOrderByCreatedAtDesc(user);
    }

    public SafeJourney markAsSafe(Long journeyId, User user) {

        SafeJourney journey = journeyRepository.findById(journeyId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Journey not found"));

        if (!journey.getUser().getId().equals(user.getId())) {
            throw new IllegalArgumentException("Unauthorized access");
        }

        if (!"IN_PROGRESS".equals(journey.getStatus())) {
            throw new IllegalStateException(
                    "This journey cannot be marked as safe");
        }

        journey.setStatus("SAFE");
        journey.setAlertTriggered(false);

        return journeyRepository.save(journey);
    }

    public SafeJourney extendJourney(
            Long journeyId,
            LocalDateTime newArrivalTime,
            User user) {

        SafeJourney journey = journeyRepository.findById(journeyId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Journey not found"));

        if (!journey.getUser().getId().equals(user.getId())) {
            throw new IllegalArgumentException("Unauthorized access");
        }

        if (!"IN_PROGRESS".equals(journey.getStatus())) {
            throw new IllegalStateException(
                    "Only active journeys can be extended");
        }

        if (newArrivalTime == null ||
                !newArrivalTime.isAfter(LocalDateTime.now()) ||
                !newArrivalTime.isAfter(journey.getExpectedArrivalTime())) {
            throw new IllegalArgumentException(
                    "New arrival time must be later than the current arrival time");
        }

        journey.setExpectedArrivalTime(newArrivalTime);
        journey.setAlertTriggered(false);
        journey.setAlertTriggeredAt(null);

        return journeyRepository.save(journey);
    }

    @Transactional
    public void checkOverdueJourneys() {

        LocalDateTime cutoffTime = LocalDateTime.now().minusMinutes(10);

        List<SafeJourney> overdueJourneys =
                journeyRepository
                        .findByStatusAndAlertTriggeredFalseAndExpectedArrivalTimeBefore(
                                "IN_PROGRESS", cutoffTime);

        for (SafeJourney journey : overdueJourneys) {

            journey.setStatus("OVERDUE");
            journey.setAlertTriggered(true);
            journey.setAlertTriggeredAt(LocalDateTime.now());

            User user = journey.getUser();

            List<EmergencyContact> contacts =
                    contactRepository.findByUser(user);

            if (contacts != null && !contacts.isEmpty()) {

                String recipients = contacts.stream()
                        .map(contact ->
                                contact.getContactName() + " - " +
                                        contact.getPhoneNumber())
                        .collect(Collectors.joining(", "));

                String message =
                        "SAFEHER EMERGENCY ALERT (DEMO)\n\n" +
                                "Hello,\n\n" +
                                "The journey of " + user.getFullName() +
                                " is now overdue.\n\n" +
                                "Destination: " + journey.getDestination() + "\n" +
                                "Expected Arrival: " +
                                journey.getExpectedArrivalTime() + "\n\n" +
                                "Please contact " + user.getFullName() +
                                " and check their safety.\n\n" +
                                "This is a demonstration message only.";

                journey.setDemoSmsRecipients(recipients);
                journey.setDemoSmsMessage(message);
                journey.setDemoSmsCreatedAt(LocalDateTime.now());

            } else {

                journey.setDemoSmsRecipients(
                        "No emergency contacts available");

                journey.setDemoSmsMessage(
                        "No SMS demo message could be prepared because no emergency contacts are registered.");

                journey.setDemoSmsCreatedAt(LocalDateTime.now());
            }
        }

        journeyRepository.saveAll(overdueJourneys);
    }
}
