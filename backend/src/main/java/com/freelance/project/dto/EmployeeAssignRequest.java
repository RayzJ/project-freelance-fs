package com.freelance.project.dto;

import jakarta.validation.constraints.NotNull;

public class EmployeeAssignRequest {
    
    @NotNull(message = "Employee ID is required")
    private Long employeeId;
    
    private String notes;
    
    // Constructors
    public EmployeeAssignRequest() {}
    
    public EmployeeAssignRequest(Long employeeId) {
        this.employeeId = employeeId;
    }
    
    public EmployeeAssignRequest(Long employeeId, String notes) {
        this.employeeId = employeeId;
        this.notes = notes;
    }
    
    // Getters and Setters
    public Long getEmployeeId() {
        return employeeId;
    }
    
    public void setEmployeeId(Long employeeId) {
        this.employeeId = employeeId;
    }
    
    public String getNotes() {
        return notes;
    }
    
    public void setNotes(String notes) {
        this.notes = notes;
    }
}