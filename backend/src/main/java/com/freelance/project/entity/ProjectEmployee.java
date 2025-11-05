package com.freelance.project.entity;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;

/**
 * Entity representing the relationship between a project and an employee.
 * Maps to the 'project_employees' table in the database.
 */
@Entity
@Table(name = "project_employees",
       uniqueConstraints = @UniqueConstraint(columnNames = {"project_id", "employee_id"}))
public class ProjectEmployee implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "project_employee_id")
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false)
    @NotNull(message = "Project is required")
    private Project project;
    
    @Column(name = "employee_id", nullable = false)
    @NotNull(message = "Employee ID is required")
    private Long employeeId; // Foreign key reference to Employee microservice
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    @NotNull(message = "Employee status is required")
    private ProjectEmployeeStatus status = ProjectEmployeeStatus.INTERVIEWING;
    
    @Column(name = "worked_start_date")
    private LocalDate workedStartDate;
    
    @Column(name = "worked_end_date")
    private LocalDate workedEndDate;
    
    @Column(name = "working_days")
    private Integer workingDays;
    
    // Default constructor
    public ProjectEmployee() {}
    
    // Constructor with required fields
    public ProjectEmployee(Project project, Long employeeId) {
        this.project = project;
        this.employeeId = employeeId;
        this.status = ProjectEmployeeStatus.INTERVIEWING;
    }
    
    // Constructor with status
    public ProjectEmployee(Project project, Long employeeId, ProjectEmployeeStatus status) {
        this.project = project;
        this.employeeId = employeeId;
        this.status = status;
    }
    
    @PrePersist
    @PreUpdate
    protected void calculateWorkingDays() {
        if (workedStartDate != null && workedEndDate != null) {
            // Calculate working days excluding weekends
            workingDays = calculateBusinessDays(workedStartDate, workedEndDate);
        } else if (workedStartDate != null && status == ProjectEmployeeStatus.WORKING) {
            // If currently working, calculate days from start to today
            workingDays = calculateBusinessDays(workedStartDate, LocalDate.now());
        } else {
            workingDays = 0;
        }
    }
    
    /**
     * Calculate business days between two dates (excluding weekends)
     */
    private int calculateBusinessDays(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null || startDate.isAfter(endDate)) {
            return 0;
        }
        
        int businessDays = 0;
        LocalDate current = startDate;
        
        while (!current.isAfter(endDate)) {
            // Check if current day is not Saturday (6) or Sunday (7)
            if (current.getDayOfWeek().getValue() < 6) {
                businessDays++;
            }
            current = current.plusDays(1);
        }
        
        return businessDays;
    }
    
    /**
     * Helper method to start working on the project
     */
    public void startWorking() {
        this.status = ProjectEmployeeStatus.WORKING;
        this.workedStartDate = LocalDate.now();
        this.workedEndDate = null; // Clear end date when starting
    }
    
    /**
     * Helper method to terminate employment on the project
     */
    public void terminate() {
        this.status = ProjectEmployeeStatus.TERMINATED;
        if (this.workedStartDate != null && this.workedEndDate == null) {
            this.workedEndDate = LocalDate.now();
        }
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Project getProject() {
        return project;
    }
    
    public void setProject(Project project) {
        this.project = project;
    }
    
    public Long getEmployeeId() {
        return employeeId;
    }
    
    public void setEmployeeId(Long employeeId) {
        this.employeeId = employeeId;
    }
    
    public ProjectEmployeeStatus getStatus() {
        return status;
    }
    
    public void setStatus(ProjectEmployeeStatus status) {
        this.status = status;
    }
    
    public LocalDate getWorkedStartDate() {
        return workedStartDate;
    }
    
    public void setWorkedStartDate(LocalDate workedStartDate) {
        this.workedStartDate = workedStartDate;
    }
    
    public LocalDate getWorkedEndDate() {
        return workedEndDate;
    }
    
    public void setWorkedEndDate(LocalDate workedEndDate) {
        this.workedEndDate = workedEndDate;
    }
    
    public Integer getWorkingDays() {
        return workingDays;
    }
    
    public void setWorkingDays(Integer workingDays) {
        this.workingDays = workingDays;
    }
    
    @Override
    public String toString() {
        return "ProjectEmployee{" +
                "id=" + id +
                ", employeeId=" + employeeId +
                ", status=" + status +
                '}';
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ProjectEmployee that = (ProjectEmployee) o;
        return Objects.equals(id, that.id);
    }
    
    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}