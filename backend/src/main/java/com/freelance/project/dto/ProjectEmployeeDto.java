package com.freelance.project.dto;

import com.freelance.project.entity.ProjectEmployeeStatus;
import java.time.LocalDate;

public class ProjectEmployeeDto {
    
    private Long id;
    private Long projectId;
    private Long employeeId;
    private ProjectEmployeeStatus status;
    private LocalDate workedStartDate;
    private LocalDate workedEndDate;
    private Integer workingDays;
    private EmployeeDto employeeDetails; // Optional: populated when needed
    
    // Constructors
    public ProjectEmployeeDto() {}
    
    public ProjectEmployeeDto(Long id, Long projectId, Long employeeId, ProjectEmployeeStatus status) {
        this.id = id;
        this.projectId = projectId;
        this.employeeId = employeeId;
        this.status = status;
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public Long getProjectId() { return projectId; }
    public void setProjectId(Long projectId) { this.projectId = projectId; }
    
    public Long getEmployeeId() { return employeeId; }
    public void setEmployeeId(Long employeeId) { this.employeeId = employeeId; }
    
    public ProjectEmployeeStatus getStatus() { return status; }
    public void setStatus(ProjectEmployeeStatus status) { this.status = status; }
    
    public LocalDate getWorkedStartDate() { return workedStartDate; }
    public void setWorkedStartDate(LocalDate workedStartDate) { this.workedStartDate = workedStartDate; }
    
    public LocalDate getWorkedEndDate() { return workedEndDate; }
    public void setWorkedEndDate(LocalDate workedEndDate) { this.workedEndDate = workedEndDate; }
    
    public Integer getWorkingDays() { return workingDays; }
    public void setWorkingDays(Integer workingDays) { this.workingDays = workingDays; }
    
    public EmployeeDto getEmployeeDetails() { return employeeDetails; }
    public void setEmployeeDetails(EmployeeDto employeeDetails) { this.employeeDetails = employeeDetails; }
}