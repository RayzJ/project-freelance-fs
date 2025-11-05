package com.freelance.project.entity;

/**
 * Enum representing the status of an employee's assignment to a project.
 * Defines the lifecycle states of an employee's involvement in a project.
 */
public enum ProjectEmployeeStatus {
    /**
     * Employee is being interviewed for the project
     */
    INTERVIEWING,
    
    /**
     * Employee has been selected for the project but not yet started working
     */
    SELECTED,
    
    /**
     * Employee is actively working on the project
     */
    WORKING,
    
    /**
     * Employee's assignment to the project has been terminated
     */
    TERMINATED
}