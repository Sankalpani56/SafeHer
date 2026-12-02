
package com.safeher.safeher.service;

import com.safeher.safeher.entity.EmergencyContact;
import com.safeher.safeher.entity.User;
import com.safeher.safeher.repository.EmergencyContactRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EmergencyContactService {

    private final EmergencyContactRepository contactRepository;

    public EmergencyContactService(
            EmergencyContactRepository contactRepository) {

        this.contactRepository = contactRepository;
    }

    // Add New Emergency Contact
    @Transactional
    public EmergencyContact saveContact(
            EmergencyContact contact, User user) {

        if (user == null || user.getId() == null) {
            throw new IllegalArgumentException(
                    "Valid user account is required"
            );
        }

        if (contact == null) {
            throw new IllegalArgumentException(
                    "Contact information is required"
            );
        }

        // Clean input values
        contact.setContactName(contact.getContactName().trim());
        contact.setPhoneNumber(contact.getPhoneNumber().trim());
        contact.setRelationship(contact.getRelationship().trim());

        // Prevent duplicate phone numbers for the same user
        boolean duplicate = contactRepository.findByUser(user)
                .stream()
                .anyMatch(existing ->
                        existing.getPhoneNumber().equals(
                                contact.getPhoneNumber()
                        )
                );

        if (duplicate) {
            throw new IllegalArgumentException(
                    "This phone number is already saved!"
            );
        }

        // Always create a new contact
        contact.setId(null);

        // Assign contact to logged-in user
        contact.setUser(user);

        return contactRepository.save(contact);
    }

    // Get Contacts Belonging to a User
    @Transactional(readOnly = true)
    public List<EmergencyContact> getContactsForUser(User user) {

        if (user == null || user.getId() == null) {
            throw new IllegalArgumentException(
                    "Valid user account is required"
            );
        }

        return contactRepository.findByUser(user);
    }

    // Delete Contact Belonging to a Specific User
    @Transactional
    public void deleteContact(Long id, Long userId) {

        if (id == null || userId == null) {
            throw new IllegalArgumentException(
                    "Contact ID and User ID are required"
            );
        }

        contactRepository.deleteByIdAndUser_Id(id, userId);
    }
}
