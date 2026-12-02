
package com.safeher.safeher.repository;

import com.safeher.safeher.entity.SafeJourney;
import com.safeher.safeher.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.time.LocalDateTime;

public interface SafeJourneyRepository
        extends JpaRepository<SafeJourney, Long> {

    List<SafeJourney> findByUserOrderByCreatedAtDesc(User user);

    List<SafeJourney> findByStatusAndAlertTriggeredFalseAndExpectedArrivalTimeBefore(
            String status,
            LocalDateTime time
    );

    boolean existsByIdAndUser(Long id, User user);
}
