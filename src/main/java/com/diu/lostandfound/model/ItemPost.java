package com.diu.lostandfound.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * Entity mapped to the 'item_posts' MySQL table.
 *
 * OOP Principles Demonstrated:
 * - Inheritance: Extends BaseEntity to reuse id and createdAt.
 * - Encapsulation: All fields are private and exposed via validated getters/setters.
 */
@Entity
@Table(name = "item_posts")
public class ItemPost extends BaseEntity {

    @NotBlank(message = "Item title is required")
    @Size(max = 120, message = "Title cannot exceed 120 characters")
    @Column(nullable = false, length = 120)
    private String title;

    @NotBlank(message = "Please provide a detailed description of the item")
    @Size(max = 1500, message = "Description cannot exceed 1500 characters")
    @Column(nullable = false, length = 1500)
    private String description;

    @NotBlank(message = "Please select a category")
    @Size(max = 60, message = "Category cannot exceed 60 characters")
    @Column(nullable = false, length = 60)
    private String category;

    @NotBlank(message = "Campus location is required")
    @Size(max = 120, message = "Location cannot exceed 120 characters")
    @Column(nullable = false, length = 120)
    private String location;

    @NotNull(message = "Please select the date the item was lost or found")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @Column(name = "event_date", nullable = false)
    private LocalDate eventDate;

    @NotNull(message = "Please choose whether this is a Lost or Found item")
    @Enumerated(EnumType.STRING)
    @Column(name = "post_type", nullable = false, length = 20)
    private PostType postType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private PostStatus status = PostStatus.OPEN;

    @NotBlank(message = "Reporter name is required")
    @Size(max = 100, message = "Name cannot exceed 100 characters")
    @Column(name = "reporter_name", nullable = false, length = 100)
    private String reporterName;

    @NotBlank(message = "Student or Employee ID is required (e.g., 252-15-256)")
    @Size(max = 40, message = "ID cannot exceed 40 characters")
    @Column(name = "reporter_student_id", nullable = false, length = 40)
    private String reporterStudentId;

    @NotBlank(message = "Phone number or DIU email is required")
    @Size(max = 120, message = "Contact info cannot exceed 120 characters")
    @Column(name = "reporter_contact", nullable = false, length = 120)
    private String reporterContact;

    @Column(name = "image_path", length = 255)
    private String imagePath;

    /**
     * Required default no-arg constructor for JPA/Hibernate.
     */
    public ItemPost() {
    }

    /**
     * Convenience constructor for creating sample or programmatic ItemPost objects.
     */
    public ItemPost(String title,
                    String description,
                    String category,
                    String location,
                    LocalDate eventDate,
                    PostType postType,
                    PostStatus status,
                    String reporterName,
                    String reporterStudentId,
                    String reporterContact,
                    String imagePath) {
        this.title = title;
        this.description = description;
        this.category = category;
        this.location = location;
        this.eventDate = eventDate;
        this.postType = postType;
        this.status = (status != null) ? status : PostStatus.OPEN;
        this.reporterName = reporterName;
        this.reporterStudentId = reporterStudentId;
        this.reporterContact = reporterContact;
        this.imagePath = imagePath;
    }

    // Explicit Getters & Setters (Encapsulation)

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public LocalDate getEventDate() {
        return eventDate;
    }

    public void setEventDate(LocalDate eventDate) {
        this.eventDate = eventDate;
    }

    public PostType getPostType() {
        return postType;
    }

    public void setPostType(PostType postType) {
        this.postType = postType;
    }

    public PostStatus getStatus() {
        return status;
    }

    public void setStatus(PostStatus status) {
        this.status = status;
    }

    public String getReporterName() {
        return reporterName;
    }

    public void setReporterName(String reporterName) {
        this.reporterName = reporterName;
    }

    public String getReporterStudentId() {
        return reporterStudentId;
    }

    public void setReporterStudentId(String reporterStudentId) {
        this.reporterStudentId = reporterStudentId;
    }

    public String getReporterContact() {
        return reporterContact;
    }

    public void setReporterContact(String reporterContact) {
        this.reporterContact = reporterContact;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }
}
