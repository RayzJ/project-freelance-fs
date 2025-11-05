package com.freelance.project.entity;

/**
 * Enum representing the status of a project in the system.
 * Defines the lifecycle states a project can be in.
 */
public enum ProjectStatus {
    /**
     * Project has been created but work has not started yet
     */
    YET_TO_START,
    
    /**
     * Project is currently being worked on
     */
    IN_PROGRESS,
    
    /**
     * Project has been completed
     */
    COMPLETED
}