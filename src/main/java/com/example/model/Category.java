package com.example.model;

import java.util.Date;
import java.util.UUID;

/**
 * Model class for Category entity
 * Supports image upload functionality
 */
public class Category {
  private String id;
  private String name;
  private String description;
  private String image; // Path to uploaded image
  private boolean status;
  private Date createdDate;
  private Date updatedDate;

  // Default constructor
  public Category() {
    this.id = UUID.randomUUID().toString();
    this.createdDate = new Date();
    this.updatedDate = new Date();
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
      boolean status, Date createdDate, Date updatedDate) {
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

  public Date getCreatedDate() {
    return createdDate;
  }

  public void setCreatedDate(Date createdDate) {
    this.createdDate = createdDate;
  }

  public Date getUpdatedDate() {
    return updatedDate;
  }

  public void setUpdatedDate(Date updatedDate) {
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