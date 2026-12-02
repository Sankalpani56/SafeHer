
package com.safeher.safeher.repository;

import com.safeher.safeher.entity.EmergencyContact;
import com.safeher.safeher.entity.User;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EmergencyContactRepository
        extends JpaRepository<EmergencyContact, Long> {

    // Get all contacts belonging to a user
    List<EmergencyContact> findByUser(User user);

    // Check duplicate phone number for a user
    boolean existsByUser_IdAndPhoneNumber(
            Long userId,
            String phoneNumber
    );

    // Check whether a contact belongs to a specific user
    boolean existsByIdAndUser_Id(
            Long contactId,
            Long userId
    );

    // Delete a specific contact belonging to a user
    void deleteByIdAndUser_Id(Long id, Long userId);

    // Delete all contacts belonging to a user
    void deleteByUser_Id(Long userId);
}
