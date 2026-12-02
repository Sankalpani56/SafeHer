
package com.safeher.safeher.service;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class SafeJourneyScheduler {

    private final SafeJourneyService journeyService;

    public SafeJourneyScheduler(SafeJourneyService journeyService) {
        this.journeyService = journeyService;
    }

    @Scheduled(fixedRate = 60000)
    public void checkJourneys() {
        journeyService.checkOverdueJourneys();
    }
}
