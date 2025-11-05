package com.freelance.project.dto;

import java.io.Serializable;

public class SkillDto implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    private Long skillId;
    private String skillName;
    private String category;
    private String subcategory;
    private String description;
    private Boolean isTechnical;
    private java.time.LocalDateTime createdAt;
    private java.time.LocalDateTime updatedAt;
    
    // Employee-specific skill data (from employee_skills table)
    private String proficiencyLevel; // 'Beginner', 'Intermediate', 'Advanced', 'Expert'
    private java.math.BigDecimal yearsOfExperience;
    private Boolean isPrimarySkill;
    private java.time.LocalDateTime skillCreatedAt;
    private java.time.LocalDateTime skillUpdatedAt;
    
    // Constructors
    public SkillDto() {}
    
    public SkillDto(Long skillId, String skillName, String proficiencyLevel) {
        this.skillId = skillId;
        this.skillName = skillName;
        this.proficiencyLevel = proficiencyLevel;
    }
    
    // Getters and Setters
    public Long getSkillId() { return skillId; }
    public void setSkillId(Long skillId) { this.skillId = skillId; }
    
    public String getSkillName() { return skillName; }
    public void setSkillName(String skillName) { this.skillName = skillName; }
    
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    
    public String getSubcategory() { return subcategory; }
    public void setSubcategory(String subcategory) { this.subcategory = subcategory; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public Boolean getIsTechnical() { return isTechnical; }
    public void setIsTechnical(Boolean isTechnical) { this.isTechnical = isTechnical; }
    
    public java.time.LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(java.time.LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public java.time.LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(java.time.LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    
    public String getProficiencyLevel() { return proficiencyLevel; }
    public void setProficiencyLevel(String proficiencyLevel) { this.proficiencyLevel = proficiencyLevel; }
    
    public java.math.BigDecimal getYearsOfExperience() { return yearsOfExperience; }
    public void setYearsOfExperience(java.math.BigDecimal yearsOfExperience) { this.yearsOfExperience = yearsOfExperience; }
    
    public Boolean getIsPrimarySkill() { return isPrimarySkill; }
    public void setIsPrimarySkill(Boolean isPrimarySkill) { this.isPrimarySkill = isPrimarySkill; }
    
    public java.time.LocalDateTime getSkillCreatedAt() { return skillCreatedAt; }
    public void setSkillCreatedAt(java.time.LocalDateTime skillCreatedAt) { this.skillCreatedAt = skillCreatedAt; }
    
    public java.time.LocalDateTime getSkillUpdatedAt() { return skillUpdatedAt; }
    public void setSkillUpdatedAt(java.time.LocalDateTime skillUpdatedAt) { this.skillUpdatedAt = skillUpdatedAt; }
}