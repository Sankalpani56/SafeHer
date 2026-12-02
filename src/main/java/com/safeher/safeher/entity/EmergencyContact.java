
package com.safeher.safeher.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Entity
@Table(
        name = "emergency_contacts",
        indexes = {
                @Index(
                        name = "idx_emergency_contact_user",
                        columnList = "user_id"
                )
        }
)
public class EmergencyContact {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Contact Name
    @NotBlank(message = "Contact name is required")
    @Size(
            min = 2,
            max = 100,
            message = "Contact name must contain 2 to 100 characters"
    )
    @Pattern(
            regexp = "^[\\p{L}\\p{M}][\\p{L}\\p{M} .'-]*$",
            message = "Please enter a valid contact name"
    )
    @Column(nullable = false, length = 100)
    private String contactName;

    // Sri Lankan Phone Number
    @NotBlank(message = "Phone number is required")
    @Pattern(
            regexp = "^(?:0|\\+94)?[1-9][0-9]{8}$",
            message = "Enter a valid Sri Lankan phone number"
    )
    @Column(nullable = false, length = 13)
    private String phoneNumber;

    // Relationship
    @NotBlank(message = "Relationship is required")
    @Size(
            max = 50,
            message = "Relationship cannot exceed 50 characters"
    )
    @Column(nullable = false, length = 50)
    private String relationship;

    // Contact Owner
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    public EmergencyContact() {
    }

    // Getters and Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getContactName() {
        return contactName;
    }

    public void setContactName(String contactName) {
        this.contactName = contactName;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getRelationship() {
        return relationship;
    }

    public void setRelationship(String relationship) {
        this.relationship = relationship;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }
}
