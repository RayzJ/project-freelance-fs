package com.freelance.project.service;

import java.util.List;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.freelance.project.client.EmployeeServiceClient;
import com.freelance.project.dto.EmployeeDto;
import com.freelance.project.dto.ProjectEmployeeDto;
import com.freelance.project.entity.Project;
import com.freelance.project.entity.ProjectEmployee;
import com.freelance.project.entity.ProjectEmployeeStatus;
import com.freelance.project.repository.ProjectEmployeeRepository;
import com.freelance.project.repository.ProjectRepository;

@Service
@Transactional
public class ProjectEmployeeService {
    
    private static final Logger logger = LoggerFactory.getLogger(ProjectEmployeeService.class);
    
    @Autowired
    private ProjectEmployeeRepository projectEmployeeRepository;
    
    @Autowired
    private ProjectRepository projectRepository;
    
    @Autowired
    private EmployeeServiceClient employeeServiceClient;
    
    @Autowired
    private CompanyValidationService companyValidationService;
    
    /**
     * Assign employee to project with INTERVIEWING status
     */
    public ProjectEmployeeDto assignEmployeeToProject(Long projectId, Long employeeId) {
        logger.info("Assigning employee {} to project {}", employeeId, projectId);
        
        // Validate project exists
        Project project = projectRepository.findById(projectId)
            .orElseThrow(() -> new RuntimeException("Project not found: " + projectId));
        
        // Check if employee is already assigned
        if (projectEmployeeRepository.existsByProjectProjectIdAndEmployeeId(projectId, employeeId)) {
            throw new RuntimeException("Employee " + employeeId + " is already assigned to project " + projectId);
        }
        
        // Validate employee exists and is available
        if (!employeeServiceClient.isEmployeeAvailable(employeeId)) {
            throw new RuntimeException("Employee " + employeeId + " is not available for assignment");
        }
        
        // Validate employee belongs to project's vendor company
        if (!companyValidationService.validateEmployeeCompanyMatch(employeeId, project)) {
            throw new RuntimeException("Employee " + employeeId + " does not belong to the project's vendor company");
        }
        
        // Create assignment with INTERVIEWING status
        ProjectEmployee projectEmployee = new ProjectEmployee(project, employeeId, ProjectEmployeeStatus.INTERVIEWING);
        ProjectEmployee savedAssignment = projectEmployeeRepository.save(projectEmployee);
        
        logger.info("Employee {} assigned to project {} with status INTERVIEWING", employeeId, projectId);
        return convertToDto(savedAssignment);
    }
    
    /**
     * Update employee status with proper transitions
     */
    public ProjectEmployeeDto updateEmployeeStatus(Long projectId, Long employeeId, ProjectEmployeeStatus newStatus) {
        logger.info("Updating employee {} status in project {} to {}", employeeId, projectId, newStatus);
        
        ProjectEmployee projectEmployee = projectEmployeeRepository
            .findByProjectProjectIdAndEmployeeId(projectId, employeeId)
            .orElseThrow(() -> new RuntimeException("Employee assignment not found"));
        
        // Validate status transition
        validateStatusTransition(projectEmployee.getStatus(), newStatus);
        
        // Update status and handle special cases
        projectEmployee.setStatus(newStatus);
        
        if (newStatus == ProjectEmployeeStatus.WORKING) {
            projectEmployee.startWorking();
        } else if (newStatus == ProjectEmployeeStatus.TERMINATED) {
            projectEmployee.terminate();
        }
        
        ProjectEmployee updatedAssignment = projectEmployeeRepository.save(projectEmployee);
        logger.info("Employee {} status updated to {} in project {}", employeeId, newStatus, projectId);
        
        return convertToDto(updatedAssignment);
    }
    
    /**
     * Get all employees in a project
     */
    public List<ProjectEmployeeDto> getProjectEmployees(Long projectId) {
        logger.debug("Fetching all employees for project: {}", projectId);
        
        return projectEmployeeRepository.findByProjectProjectId(projectId).stream()
            .map(this::convertToDto)
            .collect(Collectors.toList());
    }
    
    /**
     * Get working employees in a project
     */
    public List<ProjectEmployeeDto> getWorkingEmployees(Long projectId) {
        logger.debug("Fetching working employees for project: {}", projectId);
        
        return projectEmployeeRepository.findWorkingEmployeesByProject(projectId).stream()
            .map(this::convertToDto)
            .collect(Collectors.toList());
    }
    
    /**
     * Get employees by status in project
     */
    public List<ProjectEmployeeDto> getEmployeesByStatus(Long projectId, ProjectEmployeeStatus status) {
        logger.debug("Fetching employees with status {} for project: {}", status, projectId);
        
        return projectEmployeeRepository.findByProjectProjectIdAndStatus(projectId, status).stream()
            .map(this::convertToDto)
            .collect(Collectors.toList());
    }
    
    /**
     * Remove employee from project
     */
    public void removeEmployeeFromProject(Long projectId, Long employeeId) {
        logger.info("Removing employee {} from project {}", employeeId, projectId);
        
        ProjectEmployee projectEmployee = projectEmployeeRepository
            .findByProjectProjectIdAndEmployeeId(projectId, employeeId)
            .orElseThrow(() -> new RuntimeException("Employee assignment not found"));
        
        // Check if employee can be removed (business rules)
        if (projectEmployee.getStatus() == ProjectEmployeeStatus.WORKING) {
            throw new RuntimeException("Cannot remove employee who is currently working. Terminate first.");
        }
        
        projectEmployeeRepository.delete(projectEmployee);
        logger.info("Employee {} removed from project {}", employeeId, projectId);
    }
    
    /**
     * Get employee assignments across all projects
     */
    public List<ProjectEmployeeDto> getEmployeeAssignments(Long employeeId) {
        logger.debug("Fetching all assignments for employee: {}", employeeId);
        
        return projectEmployeeRepository.findByEmployeeId(employeeId).stream()
            .map(this::convertToDto)
            .collect(Collectors.toList());
    }
    
    /**
     * Calculate working days for employee in project
     */
    public Integer calculateWorkingDays(Long projectId, Long employeeId) {
        logger.debug("Calculating working days for employee {} in project {}", employeeId, projectId);
        
        ProjectEmployee projectEmployee = projectEmployeeRepository
            .findByProjectProjectIdAndEmployeeId(projectId, employeeId)
            .orElseThrow(() -> new RuntimeException("Employee assignment not found"));
        
        return projectEmployee.getWorkingDays();
    }
    
    /**
     * Get employees available for assignment (not currently assigned to project)
     */
    public List<EmployeeDto> getAvailableEmployees(Long projectId, List<Long> skillIds) {
        logger.debug("Fetching available employees for project: {}", projectId);
        
        // Get employees with required skills
        List<EmployeeDto> skillMatchedEmployees = employeeServiceClient
            .searchEmployeesBySkills(skillIds, 3); // Minimum proficiency of 3
        
        // Filter out employees already assigned to this project
        List<Long> assignedEmployeeIds = projectEmployeeRepository
            .findByProjectProjectId(projectId).stream()
            .map(ProjectEmployee::getEmployeeId)
            .collect(Collectors.toList());
        
        return skillMatchedEmployees.stream()
            .filter(employee -> !assignedEmployeeIds.contains(employee.getEmployeeId()))
            .filter(employee -> employeeServiceClient.isEmployeeAvailable(employee.getEmployeeId()))
            .collect(Collectors.toList());
    }
    
    /**
     * Validate status transition
     */
    private void validateStatusTransition(ProjectEmployeeStatus currentStatus, ProjectEmployeeStatus newStatus) {
        if (currentStatus == newStatus) {
            return; // No change
        }
        
        switch (currentStatus) {
            case INTERVIEWING:
                if (newStatus != ProjectEmployeeStatus.SELECTED && newStatus != ProjectEmployeeStatus.TERMINATED) {
                    throw new RuntimeException("From INTERVIEWING can only move to SELECTED or TERMINATED");
                }
                break;
            case SELECTED:
                if (newStatus != ProjectEmployeeStatus.WORKING && newStatus != ProjectEmployeeStatus.TERMINATED) {
                    throw new RuntimeException("From SELECTED can only move to WORKING or TERMINATED");
                }
                break;
            case WORKING:
                if (newStatus != ProjectEmployeeStatus.TERMINATED) {
                    throw new RuntimeException("From WORKING can only move to TERMINATED");
                }
                break;
            case TERMINATED:
                throw new RuntimeException("Cannot change status of terminated assignment");
        }
    }
    
    /**
     * Convert ProjectEmployee entity to DTO
     */
    private ProjectEmployeeDto convertToDto(ProjectEmployee projectEmployee) {
        ProjectEmployeeDto dto = new ProjectEmployeeDto();
        dto.setId(projectEmployee.getId());
        dto.setProjectId(projectEmployee.getProject().getProjectId());
        dto.setEmployeeId(projectEmployee.getEmployeeId());
        dto.setStatus(projectEmployee.getStatus());
        dto.setWorkedStartDate(projectEmployee.getWorkedStartDate());
        dto.setWorkedEndDate(projectEmployee.getWorkedEndDate());
        dto.setWorkingDays(projectEmployee.getWorkingDays());
        
        // Optionally populate employee details
        try {
            EmployeeDto employeeDetails = employeeServiceClient.getEmployeeById(projectEmployee.getEmployeeId());
            dto.setEmployeeDetails(employeeDetails);
        } catch (Exception e) {
            logger.warn("Failed to fetch employee details for {}: {}", projectEmployee.getEmployeeId(), e.getMessage());
        }
        
        return dto;
    }
}