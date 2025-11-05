package com.freelance.project.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class ProjectCreateRequest {
    
    @NotNull(message = "Client company ID is required")
    private Long clientCompanyId;
    
    @NotNull(message = "Vendor company ID is required")
    private Long vendorCompanyId;
    
    @NotBlank(message = "Project title is required")
    @Size(max = 150, message = "Project title must not exceed 150 characters")
    private String projectTitle;
    
    @NotBlank(message = "Project description is required")
    @Size(max = 1000, message = "Project description must not exceed 1000 characters")
    private String projectDescription;
    
    @NotEmpty(message = "At least one skill requirement is needed")
    private List<Long> projectDomain;
    
    @NotNull(message = "Required members count is required")
    @Min(value = 1, message = "At least 1 member is required")
    private Integer requiredMembers;
    
    @NotNull(message = "Project budget is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Project budget must be greater than 0")
    private BigDecimal projectBudget;
    
    @NotNull(message = "Project duration is required")
    @Min(value = 1, message = "Project duration must be at least 1 day")
    private Integer projectDuration;
    
    @NotNull(message = "Project start date is required")
    private LocalDate projectStartDate;
    
    @NotNull(message = "Project end date is required")
    private LocalDate projectEndDate;
    
    @NotBlank(message = "Attachments field is required")
    @Size(max = 500, message = "Attachments must not exceed 500 characters")
    private String attachments;
    
    // Constructors
    public ProjectCreateRequest() {}
    
    // Getters and Setters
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
    
    public String getAttachments() { return attachments; }
    public void setAttachments(String attachments) { this.attachments = attachments; }
}