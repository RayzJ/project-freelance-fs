package com.freelance.project.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

import jakarta.persistence.CascadeType;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Entity representing a project in the freelance platform.
 * Maps to the 'projects' table in the database.
 */
@Entity
@Table(name = "projects")
public class Project implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "project_id")
    private Long projectId;
    
    @Column(name = "client_company_id", nullable = false)
    @NotNull(message = "Client company ID is required")
    private Long clientCompanyId;
    
    @Column(name = "vendor_company_id", nullable = false)
    @NotNull(message = "Vendor company ID is required")
    private Long vendorCompanyId;
    
    @Column(name = "project_title", nullable = false, length = 150)
    @NotBlank(message = "Project title is required")
    @Size(max = 150, message = "Project title must not exceed 150 characters")
    private String projectTitle;
    
    @Column(name = "project_description", nullable = false, length = 1000)
    @NotBlank(message = "Project description is required")
    @Size(max = 1000, message = "Project description must not exceed 1000 characters")
    private String projectDescription;
    
    @ElementCollection
    @CollectionTable(name = "project_skill_requirements", 
                    joinColumns = @JoinColumn(name = "project_id"))
    @Column(name = "skill_id")
    @NotEmpty(message = "At least one skill requirement is needed")
    private List<Long> projectDomain; // Skill IDs from Skills table
    
    @Column(name = "required_members", nullable = false)
    @NotNull(message = "Required members count is required")
    @Min(value = 1, message = "At least 1 member is required")
    private Integer requiredMembers;
    
    @Column(name = "project_budget", nullable = false, precision = 14, scale = 2)
    @NotNull(message = "Project budget is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Project budget must be greater than 0")
    private BigDecimal projectBudget;
    
    @Column(name = "project_duration", nullable = false)
    @NotNull(message = "Project duration is required")
    @Min(value = 1, message = "Project duration must be at least 1 day")
    private Integer projectDuration;
    
    @Column(name = "project_start_date", nullable = false)
    @NotNull(message = "Project start date is required")
    private LocalDate projectStartDate;
    
    @Column(name = "project_end_date", nullable = false)
    @NotNull(message = "Project end date is required")
    private LocalDate projectEndDate;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "project_status", nullable = false)
    @NotNull(message = "Project status is required")
    private ProjectStatus projectStatus = ProjectStatus.YET_TO_START;
    
    @Column(name = "project_created_date", nullable = false, updatable = false)
    private LocalDateTime projectCreatedDate;
    
    @Column(name = "project_updated_date")
    private LocalDateTime projectUpdatedDate;
    
    @Column(name = "attachments", nullable = false, length = 500)
    @NotBlank(message = "Attachments field is required")
    @Size(max = 500, message = "Attachments must not exceed 500 characters")
    private String attachments;
    
    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<ProjectEmployee> projectEmployees;
    
    // Default constructor
    public Project() {}
    
    // Constructor with required fields
    public Project(Long clientCompanyId, Long vendorCompanyId, String projectTitle, 
                   String projectDescription, List<Long> projectDomain, Integer requiredMembers,
                   BigDecimal projectBudget, Integer projectDuration, LocalDate projectStartDate,
                   LocalDate projectEndDate, String attachments) {
        this.clientCompanyId = clientCompanyId;
        this.vendorCompanyId = vendorCompanyId;
        this.projectTitle = projectTitle;
        this.projectDescription = projectDescription;
        this.projectDomain = projectDomain;
        this.requiredMembers = requiredMembers;
        this.projectBudget = projectBudget;
        this.projectDuration = projectDuration;
        this.projectStartDate = projectStartDate;
        this.projectEndDate = projectEndDate;
        this.attachments = attachments;
        this.projectStatus = ProjectStatus.YET_TO_START;
    }
    
    @PrePersist
    protected void onCreate() {
        projectCreatedDate = LocalDateTime.now();
        projectUpdatedDate = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        projectUpdatedDate = LocalDateTime.now();
    }
    
    @Override
    public String toString() {
        return "Project{" +
                "projectId=" + projectId +
                ", projectTitle='" + projectTitle + '\'' +
                ", projectStatus=" + projectStatus +
                '}';
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Project project = (Project) o;
        return Objects.equals(projectId, project.projectId);
    }
    
    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
    
    // Getters and Setters
    public Long getProjectId() {
        return projectId;
    }
    
    public void setProjectId(Long projectId) {
        this.projectId = projectId;
    }
    
    public Long getClientCompanyId() {
        return clientCompanyId;
    }
    
    public void setClientCompanyId(Long clientCompanyId) {
        this.clientCompanyId = clientCompanyId;
    }
    
    public Long getVendorCompanyId() {
        return vendorCompanyId;
    }
    
    public void setVendorCompanyId(Long vendorCompanyId) {
        this.vendorCompanyId = vendorCompanyId;
    }
    
    public String getProjectTitle() {
        return projectTitle;
    }
    
    public void setProjectTitle(String projectTitle) {
        this.projectTitle = projectTitle;
    }
    
    public String getProjectDescription() {
        return projectDescription;
    }
    
    public void setProjectDescription(String projectDescription) {
        this.projectDescription = projectDescription;
    }
    
    public List<Long> getProjectDomain() {
        return projectDomain;
    }
    
    public void setProjectDomain(List<Long> projectDomain) {
        this.projectDomain = projectDomain;
    }
    
    public Integer getRequiredMembers() {
        return requiredMembers;
    }
    
    public void setRequiredMembers(Integer requiredMembers) {
        this.requiredMembers = requiredMembers;
    }
    
    public BigDecimal getProjectBudget() {
        return projectBudget;
    }
    
    public void setProjectBudget(BigDecimal projectBudget) {
        this.projectBudget = projectBudget;
    }
    
    public Integer getProjectDuration() {
        return projectDuration;
    }
    
    public void setProjectDuration(Integer projectDuration) {
        this.projectDuration = projectDuration;
    }
    
    public LocalDate getProjectStartDate() {
        return projectStartDate;
    }
    
    public void setProjectStartDate(LocalDate projectStartDate) {
        this.projectStartDate = projectStartDate;
    }
    
    public LocalDate getProjectEndDate() {
        return projectEndDate;
    }
    
    public void setProjectEndDate(LocalDate projectEndDate) {
        this.projectEndDate = projectEndDate;
    }
    
    public ProjectStatus getProjectStatus() {
        return projectStatus;
    }
    
    public void setProjectStatus(ProjectStatus projectStatus) {
        this.projectStatus = projectStatus;
    }
    
    public LocalDateTime getProjectCreatedDate() {
        return projectCreatedDate;
    }
    
    public void setProjectCreatedDate(LocalDateTime projectCreatedDate) {
        this.projectCreatedDate = projectCreatedDate;
    }
    
    public LocalDateTime getProjectUpdatedDate() {
        return projectUpdatedDate;
    }
    
    public void setProjectUpdatedDate(LocalDateTime projectUpdatedDate) {
        this.projectUpdatedDate = projectUpdatedDate;
    }
    
    public String getAttachments() {
        return attachments;
    }
    
    public void setAttachments(String attachments) {
        this.attachments = attachments;
    }
    
    public List<ProjectEmployee> getProjectEmployees() {
        return projectEmployees;
    }
    
    public void setProjectEmployees(List<ProjectEmployee> projectEmployees) {
        this.projectEmployees = projectEmployees;
    }
}