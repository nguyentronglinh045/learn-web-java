package com.example.model;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Category entity class for database table
 * Supports image upload functionality
 * JPA Entity for Jakarta EE
 */
@Entity
@Table(name = "Categories")
public class Category {
    
    @Id
    @Column(name = "id", length = 50, nullable = false)
    private String id;
    
    @Column(name = "name", length = 100, nullable = false)
    private String name;
    
    @Column(name = "description", length = 500, nullable = true)
    private String description;
    
    @Column(name = "image", length = 255, nullable = true)
    private String image; // Path to uploaded image
    
    @Column(name = "status", nullable = false, columnDefinition = "BIT DEFAULT 1")
    private boolean status;
    
    @Column(name = "createdDate", nullable = false, columnDefinition = "DATETIME2 DEFAULT GETDATE()")
    private LocalDateTime createdDate;
    
    @Column(name = "updatedDate", nullable = false, columnDefinition = "DATETIME2 DEFAULT GETDATE()")
    private LocalDateTime updatedDate;

  // Default constructor
  public Category() {
    this.id = UUID.randomUUID().toString();
    this.createdDate = LocalDateTime.now();
    this.updatedDate = LocalDateTime.now();
    this.status = true;
  }

  // Constructor with name and description
  public Category(String name, String description) {
    this();
    this.name = name;
    this.description = description;
  }

  // Constructor with name, description and image
  public Category(String name, String description, String image) {
    this(name, description);
    this.image = image;
  }

  // Full constructor
  public Category(String id, String name, String description, String image,
      boolean status, LocalDateTime createdDate, LocalDateTime updatedDate) {
    this.id = id;
    this.name = name;
    this.description = description;
    this.image = image;
    this.status = status;
    this.createdDate = createdDate;
    this.updatedDate = updatedDate;
  }

  // Getters and Setters
  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public String getDescription() {
    return description;
  }

  public void setDescription(String description) {
    this.description = description;
  }

  public String getImage() {
    return image;
  }

  public void setImage(String image) {
    this.image = image;
  }

  public boolean isStatus() {
    return status;
  }

  public void setStatus(boolean status) {
    this.status = status;
  }

  public LocalDateTime getCreatedDate() {
    return createdDate;
  }

  public void setCreatedDate(LocalDateTime createdDate) {
    this.createdDate = createdDate;
  }

  public LocalDateTime getUpdatedDate() {
    return updatedDate;
  }

  public void setUpdatedDate(LocalDateTime updatedDate) {
    this.updatedDate = updatedDate;
  }

  // Utility method to get image URL for display
  public String getImageUrl() {
    if (image != null && !image.isEmpty()) {
      return "uploads/" + image;
    }
    return "images/no-image.png"; // Default image
  }

  // Utility method to get status text
  public String getStatusText() {
    return status ? "Active" : "Inactive";
  }

  // Utility method to format created date for JSP display
  public String getFormattedCreatedDate() {
    if (createdDate == null) {
      return "";
    }
    return createdDate.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
  }

  // Utility method to format updated date for JSP display
  public String getFormattedUpdatedDate() {
    if (updatedDate == null) {
      return "";
    }
    return updatedDate.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
  }

  @Override
  public boolean equals(Object obj) {
    if (this == obj) return true;
    if (obj == null || getClass() != obj.getClass()) return false;
    Category category = (Category) obj;
    return Objects.equals(id, category.id);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id);
  }

  @Override
  public String toString() {
    return "Category{" +
        "id='" + id + '\'' +
        ", name='" + name + '\'' +
        ", description='" + description + '\'' +
        ", image='" + image + '\'' +
        ", status=" + status +
        ", createdDate=" + createdDate +
        ", updatedDate=" + updatedDate +
        '}';
  }
}