package com.freelance.project.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.freelance.project.dto.EmployeeAssignRequest;
import com.freelance.project.dto.EmployeeDto;
import com.freelance.project.dto.ProjectEmployeeDto;
import com.freelance.project.entity.ProjectEmployeeStatus;
import com.freelance.project.service.ProjectEmployeeService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/projects/{projectId}/employees")
@CrossOrigin(origins = "*")
public class ProjectEmployeeController {
    
    private static final Logger logger = LoggerFactory.getLogger(ProjectEmployeeController.class);
    
    @Autowired
    private ProjectEmployeeService projectEmployeeService;
    
    /**
     * Assign employee to project (status: INTERVIEWING)
     */
    @PostMapping("/{employeeId}")
    public ResponseEntity<ProjectEmployeeDto> assignEmployee(@PathVariable Long projectId,
                                                           @PathVariable Long employeeId,
                                                           @Valid @RequestBody(required = false) EmployeeAssignRequest request) {
        logger.info("Assigning employee {} to project {}", employeeId, projectId);
        
        try {
            ProjectEmployeeDto assignment = projectEmployeeService.assignEmployeeToProject(projectId, employeeId);
            return ResponseEntity.status(HttpStatus.CREATED).body(assignment);
        } catch (Exception e) {
            logger.error("Error assigning employee {} to project {}: {}", employeeId, projectId, e.getMessage());
            throw e;
        }
    }
    
    /**
     * Update employee status (INTERVIEWING → SELECTED → WORKING → TERMINATED)
     */
    @PutMapping("/{employeeId}/status")
    public ResponseEntity<ProjectEmployeeDto> updateEmployeeStatus(@PathVariable Long projectId,
                                                                 @PathVariable Long employeeId,
                                                                 @RequestParam ProjectEmployeeStatus status) {
        logger.info("Updating employee {} status in project {} to {}", employeeId, projectId, status);
        
        try {
            ProjectEmployeeDto assignment = projectEmployeeService.updateEmployeeStatus(projectId, employeeId, status);
            return ResponseEntity.ok(assignment);
        } catch (Exception e) {
            logger.error("Error updating employee {} status in project {}: {}", employeeId, projectId, e.getMessage());
            throw e;
        }
    }
    
    /**
     * Remove employee from project
     */
    @DeleteMapping("/{employeeId}")
    public ResponseEntity<Void> removeEmployee(@PathVariable Long projectId,
                                             @PathVariable Long employeeId) {
        logger.info("Removing employee {} from project {}", employeeId, projectId);
        
        try {
            projectEmployeeService.removeEmployeeFromProject(projectId, employeeId);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            logger.error("Error removing employee {} from project {}: {}", employeeId, projectId, e.getMessage());
            throw e;
        }
    }
    
    /**
     * List all employees in project with their status
     */
    @GetMapping
    public ResponseEntity<List<ProjectEmployeeDto>> getProjectEmployees(@PathVariable Long projectId) {
        logger.debug("Fetching all employees for project: {}", projectId);
        
        try {
            List<ProjectEmployeeDto> employees = projectEmployeeService.getProjectEmployees(projectId);
            return ResponseEntity.ok(employees);
        } catch (Exception e) {
            logger.error("Error fetching employees for project {}: {}", projectId, e.getMessage());
            throw e;
        }
    }
    
    /**
     * Get only WORKING employees
     */
    @GetMapping("/working")
    public ResponseEntity<List<ProjectEmployeeDto>> getWorkingEmployees(@PathVariable Long projectId) {
        logger.debug("Fetching working employees for project: {}", projectId);
        
        try {
            List<ProjectEmployeeDto> employees = projectEmployeeService.getWorkingEmployees(projectId);
            return ResponseEntity.ok(employees);
        } catch (Exception e) {
            logger.error("Error fetching working employees for project {}: {}", projectId, e.getMessage());
            throw e;
        }
    }
    
    /**
     * Get employees available for assignment
     */
    @GetMapping("/available")
    public ResponseEntity<List<EmployeeDto>> getAvailableEmployees(@PathVariable Long projectId,
                                                                 @RequestParam(required = false) List<Long> skillIds) {
        logger.debug("Fetching available employees for project: {}", projectId);
        
        try {
            List<EmployeeDto> employees = projectEmployeeService.getAvailableEmployees(projectId, skillIds);
            return ResponseEntity.ok(employees);
        } catch (Exception e) {
            logger.error("Error fetching available employees for project {}: {}", projectId, e.getMessage());
            throw e;
        }
    }
    
    /**
     * Get employees by specific status
     */
    @GetMapping("/status/{status}")
    public ResponseEntity<List<ProjectEmployeeDto>> getEmployeesByStatus(@PathVariable Long projectId,
                                                                        @PathVariable ProjectEmployeeStatus status) {
        logger.debug("Fetching employees with status {} for project: {}", status, projectId);
        
        try {
            List<ProjectEmployeeDto> employees = projectEmployeeService.getEmployeesByStatus(projectId, status);
            return ResponseEntity.ok(employees);
        } catch (Exception e) {
            logger.error("Error fetching employees with status {} for project {}: {}", status, projectId, e.getMessage());
            throw e;
        }
    }
    
    /**
     * Get working days for specific employee
     */
    @GetMapping("/{employeeId}/working-days")
    public ResponseEntity<Integer> getEmployeeWorkingDays(@PathVariable Long projectId,
                                                        @PathVariable Long employeeId) {
        logger.debug("Fetching working days for employee {} in project {}", employeeId, projectId);
        
        try {
            Integer workingDays = projectEmployeeService.calculateWorkingDays(projectId, employeeId);
            return ResponseEntity.ok(workingDays);
        } catch (Exception e) {
            logger.error("Error fetching working days for employee {} in project {}: {}", employeeId, projectId, e.getMessage());
            throw e;
        }
    }
}