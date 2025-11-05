package com.freelance.project.dto;

import com.freelance.project.entity.ProjectStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class ProjectDto {
    
    private Long projectId;
    private Long clientCompanyId;
    private Long vendorCompanyId;
    private String projectTitle;
    private String projectDescription;
    private List<Long> projectDomain;
    private Integer requiredMembers;
    private BigDecimal projectBudget;
    private Integer projectDuration;
    private LocalDate projectStartDate;
    private LocalDate projectEndDate;
    private ProjectStatus projectStatus;
    private LocalDateTime projectCreatedDate;
    private LocalDateTime projectUpdatedDate;
    private String attachments;
    private List<ProjectEmployeeDto> projectEmployees;
    
    // Constructors
    public ProjectDto() {}
    
    // Getters and Setters
    public Long getProjectId() { return projectId; }
    public void setProjectId(Long projectId) { this.projectId = projectId; }
    
    public Long getClientCompanyId() { return clientCompanyId; }
    public void setClientCompanyId(Long clientCompanyId) { this.clientCompanyId = clientCompanyId; }
    
    public Long getVendorCompanyId() { return vendorCompanyId; }
    public void setVendorCompanyId(Long vendorCompanyId) { this.vendorCompanyId = vendorCompanyId; }
    
    public String getProjectTitle() { return projectTitle; }
    public void setProjectTitle(String projectTitle) { this.projectTitle = projectTitle; }
    
    public String getProjectDescription() { return projectDescription; }
    public void setProjectDescription(String projectDescription) { this.projectDescription = projectDescription; }
    
    public List<Long> getProjectDomain() { return projectDomain; }
    public void setProjectDomain(List<Long> projectDomain) { this.projectDomain = projectDomain; }
    
    public Integer getRequiredMembers() { return requiredMembers; }
    public void setRequiredMembers(Integer requiredMembers) { this.requiredMembers = requiredMembers; }
    
    public BigDecimal getProjectBudget() { return projectBudget; }
    public void setProjectBudget(BigDecimal projectBudget) { this.projectBudget = projectBudget; }
    
    public Integer getProjectDuration() { return projectDuration; }
    public void setProjectDuration(Integer projectDuration) { this.projectDuration = projectDuration; }
    
    public LocalDate getProjectStartDate() { return projectStartDate; }
    public void setProjectStartDate(LocalDate projectStartDate) { this.projectStartDate = projectStartDate; }
    
    public LocalDate getProjectEndDate() { return projectEndDate; }
    public void setProjectEndDate(LocalDate projectEndDate) { this.projectEndDate = projectEndDate; }
    
    public ProjectStatus getProjectStatus() { return projectStatus; }
    public void setProjectStatus(ProjectStatus projectStatus) { this.projectStatus = projectStatus; }
    
    public LocalDateTime getProjectCreatedDate() { return projectCreatedDate; }
    public void setProjectCreatedDate(LocalDateTime projectCreatedDate) { this.projectCreatedDate = projectCreatedDate; }
    
    public LocalDateTime getProjectUpdatedDate() { return projectUpdatedDate; }
    public void setProjectUpdatedDate(LocalDateTime projectUpdatedDate) { this.projectUpdatedDate = projectUpdatedDate; }
    
    public String getAttachments() { return attachments; }
    public void setAttachments(String attachments) { this.attachments = attachments; }
    
    public List<ProjectEmployeeDto> getProjectEmployees() { return projectEmployees; }
    public void setProjectEmployees(List<ProjectEmployeeDto> projectEmployees) { this.projectEmployees = projectEmployees; }
}