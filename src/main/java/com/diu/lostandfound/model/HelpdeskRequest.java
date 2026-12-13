package com.diu.lostandfound.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Entity mapped to the 'helpdesk_requests' MySQL table.
 *
 * Represents either:
 * - A CLAIM submitted by a student for a FOUND item, OR
 * - A FOUND_REPORT submitted by a student who found a LOST item.
 *
 * OOP Principles Demonstrated:
 * - Inheritance: Extends BaseEntity for id and createdAt.
 * - Association / Composition: Links to ItemPost via @ManyToOne foreign key (post_id).
 * - Encapsulation: Private attributes with explicit getters and setters.
 */
@Entity
@Table(name = "helpdesk_requests")
public class HelpdeskRequest extends BaseEntity {

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "post_id", nullable = false)
    private ItemPost itemPost;

    @Enumerated(EnumType.STRING)
    @Column(name = "request_type", nullable = false, length = 20)
    private RequestType requestType;

    @NotBlank(message = "Your full name is required")
    @Size(max = 100, message = "Name cannot exceed 100 characters")
    @Column(name = "requester_name", nullable = false, length = 100)
    private String requesterName;

    @NotBlank(message = "Your Student/Employee ID is required")
    @Size(max = 40, message = "Student ID cannot exceed 40 characters")
    @Column(name = "requester_student_id", nullable = false, length = 40)
    private String requesterStudentId;

    @NotBlank(message = "Your phone number or DIU email is required")
    @Size(max = 120, message = "Contact info cannot exceed 120 characters")
    @Column(name = "requester_contact", nullable = false, length = 120)
    private String requesterContact;

    @NotBlank(message = "Please provide verification details or drop-off information")
    @Size(max = 1500, message = "Note cannot exceed 1500 characters")
    @Column(name = "verification_note", nullable = false, length = 1500)
    private String verificationNote;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RequestStatus status = RequestStatus.PENDING;

    @Size(max = 500, message = "Admin remarks cannot exceed 500 characters")
    @Column(name = "admin_remarks", length = 500)
    private String adminRemarks;

    /**
     * Required default no-arg constructor for JPA/Hibernate.
     */
    public HelpdeskRequest() {
    }

    /**
     * Convenience constructor for creating HelpdeskRequest instances.
     */
    public HelpdeskRequest(ItemPost itemPost,
                           RequestType requestType,
                           String requesterName,
                           String requesterStudentId,
                           String requesterContact,
                           String verificationNote) {
        this.itemPost = itemPost;
        this.requestType = requestType;
        this.requesterName = requesterName;
        this.requesterStudentId = requesterStudentId;
        this.requesterContact = requesterContact;
        this.verificationNote = verificationNote;
        this.status = RequestStatus.PENDING;
    }

    /**
     * Generates a human-friendly Helpdesk Reference Code (e.g., DIU-HD-0001)
     * that students can show at the campus Lost & Found counter.
     */
    public String getReferenceCode() {
        Long idValue = getId();
        return String.format("DIU-HD-%04d", (idValue != null ? idValue : 0L));
    }

    // Explicit Getters & Setters (Encapsulation)

    public ItemPost getItemPost() {
        return itemPost;
    }

    public void setItemPost(ItemPost itemPost) {
        this.itemPost = itemPost;
    }

    public RequestType getRequestType() {
        return requestType;
    }

    public void setRequestType(RequestType requestType) {
        this.requestType = requestType;
    }

    public String getRequesterName() {
        return requesterName;
    }

    public void setRequesterName(String requesterName) {
        this.requesterName = requesterName;
    }

    public String getRequesterStudentId() {
        return requesterStudentId;
    }

    public void setRequesterStudentId(String requesterStudentId) {
        this.requesterStudentId = requesterStudentId;
    }

    public String getRequesterContact() {
        return requesterContact;
    }

    public void setRequesterContact(String requesterContact) {
        this.requesterContact = requesterContact;
    }

    public String getVerificationNote() {
        return verificationNote;
    }

    public void setVerificationNote(String verificationNote) {
        this.verificationNote = verificationNote;
    }

    public RequestStatus getStatus() {
        return status;
    }

    public void setStatus(RequestStatus status) {
        this.status = status;
    }

    public String getAdminRemarks() {
        return adminRemarks;
    }

    public void setAdminRemarks(String adminRemarks) {
        this.adminRemarks = adminRemarks;
    }
}
