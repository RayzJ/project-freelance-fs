package com.freelance.project.service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.freelance.project.client.CompanyServiceClient;
import com.freelance.project.dto.ProjectCreateRequest;
import com.freelance.project.dto.ProjectDto;
import com.freelance.project.entity.Project;
import com.freelance.project.entity.ProjectStatus;
import com.freelance.project.repository.ProjectRepository;

@Service
@Transactional
public class ProjectService {
    
    private static final Logger logger = LoggerFactory.getLogger(ProjectService.class);
    
    @Autowired
    private ProjectRepository projectRepository;
    
    @Autowired
    private CompanyServiceClient companyServiceClient;
    
    @Autowired
    private CompanyValidationService companyValidationService;
    
    /**
     * Create a new project with company validation
     */
    public ProjectDto createProject(ProjectCreateRequest request) {
        logger.info("Creating new project: {}", request.getProjectTitle());
        
        // Validate companies exist
        if (!companyServiceClient.validateCompany(request.getClientCompanyId())) {
            throw new RuntimeException("Invalid client company ID: " + request.getClientCompanyId());
        }
        
        if (!companyServiceClient.validateCompany(request.getVendorCompanyId())) {
            throw new RuntimeException("Invalid vendor company ID: " + request.getVendorCompanyId());
        }
        
        // Validate client and vendor are different companies
        if (!companyValidationService.validateDifferentCompanies(request.getClientCompanyId(), request.getVendorCompanyId())) {
            throw new RuntimeException("Client and vendor companies must be different");
        }
        
        // Create project entity
        Project project = new Project(
            request.getClientCompanyId(),
            request.getVendorCompanyId(),
            request.getProjectTitle(),
            request.getProjectDescription(),
            request.getProjectDomain(),
            request.getRequiredMembers(),
            request.getProjectBudget(),
            request.getProjectDuration(),
            request.getProjectStartDate(),
            request.getProjectEndDate(),
            request.getAttachments()
        );
        
        Project savedProject = projectRepository.save(project);
        logger.info("Project created successfully with ID: {}", savedProject.getProjectId());
        
        return convertToDto(savedProject);
    }
    
    /**
     * Update project status
     */
    public ProjectDto updateProjectStatus(Long projectId, ProjectStatus newStatus) {
        logger.info("Updating project {} status to {}", projectId, newStatus);
        
        Project project = projectRepository.findById(projectId)
            .orElseThrow(() -> new RuntimeException("Project not found: " + projectId));
        
        // Validate status transition
        validateStatusTransition(project.getProjectStatus(), newStatus);
        
        project.setProjectStatus(newStatus);
        Project updatedProject = projectRepository.save(project);
        
        logger.info("Project {} status updated to {}", projectId, newStatus);
        return convertToDto(updatedProject);
    }
    
    /**
     * Get project details with skill information
     */
    public ProjectDto getProjectDetails(Long projectId) {
        logger.debug("Fetching project details for ID: {}", projectId);
        
        Project project = projectRepository.findById(projectId)
            .orElseThrow(() -> new RuntimeException("Project not found: " + projectId));
        
        return convertToDto(project);
    }
    
    /**
     * Get all projects
     */
    public List<ProjectDto> getAllProjects() {
        logger.debug("Fetching all projects");
        
        return projectRepository.findAll().stream()
            .map(this::convertToDto)
            .collect(Collectors.toList());
    }
    
    /**
     * Get projects by status
     */
    public List<ProjectDto> getProjectsByStatus(ProjectStatus status) {
        logger.debug("Fetching projects by status: {}", status);
        
        return projectRepository.findByProjectStatus(status).stream()
            .map(this::convertToDto)
            .collect(Collectors.toList());
    }
    
    /**
     * Get projects by company
     */
    public List<ProjectDto> getProjectsByCompany(Long companyId, boolean isClient) {
        logger.debug("Fetching projects for company: {} (client: {})", companyId, isClient);
        
        List<Project> projects = isClient 
            ? projectRepository.findByClientCompanyId(companyId)
            : projectRepository.findByVendorCompanyId(companyId);
            
        return projects.stream()
            .map(this::convertToDto)
            .collect(Collectors.toList());
    }
    
    /**
     * Get projects by date range
     */
    public List<ProjectDto> getProjectsByDateRange(LocalDate startDate, LocalDate endDate) {
        logger.debug("Fetching projects by date range: {} to {}", startDate, endDate);
        
        return projectRepository.findByDateRange(startDate, endDate).stream()
            .map(this::convertToDto)
            .collect(Collectors.toList());
    }
    
    /**
     * Search projects by skill requirements
     */
    public List<ProjectDto> getProjectsBySkills(List<Long> skillIds) {
        logger.debug("Fetching projects by skills: {}", skillIds);
        
        return projectRepository.findBySkillRequirements(skillIds).stream()
            .map(this::convertToDto)
            .collect(Collectors.toList());
    }
    
    /**
     * Search projects by title
     */
    public List<ProjectDto> searchProjectsByTitle(String title) {
        logger.debug("Searching projects by title: {}", title);
        
        return projectRepository.findByProjectTitleContainingIgnoreCase(title).stream()
            .map(this::convertToDto)
            .collect(Collectors.toList());
    }
    
    /**
     * Update project details
     */
    public ProjectDto updateProject(Long projectId, ProjectCreateRequest request) {
        logger.info("Updating project: {}", projectId);
        
        Project project = projectRepository.findById(projectId)
            .orElseThrow(() -> new RuntimeException("Project not found: " + projectId));
        
        // Update fields
        project.setProjectTitle(request.getProjectTitle());
        project.setProjectDescription(request.getProjectDescription());
        project.setProjectDomain(request.getProjectDomain());
        project.setRequiredMembers(request.getRequiredMembers());
        project.setProjectBudget(request.getProjectBudget());
        project.setProjectDuration(request.getProjectDuration());
        project.setProjectStartDate(request.getProjectStartDate());
        project.setProjectEndDate(request.getProjectEndDate());
        project.setAttachments(request.getAttachments());
        
        Project updatedProject = projectRepository.save(project);
        logger.info("Project {} updated successfully", projectId);
        
        return convertToDto(updatedProject);
    }
    
    /**
     * Delete project
     */
    public void deleteProject(Long projectId) {
        logger.info("Deleting project: {}", projectId);
        
        Project project = projectRepository.findById(projectId)
            .orElseThrow(() -> new RuntimeException("Project not found: " + projectId));
        
        // Check if project can be deleted (business rules)
        if (project.getProjectStatus() == ProjectStatus.IN_PROGRESS) {
            throw new RuntimeException("Cannot delete project in progress");
        }
        
        projectRepository.delete(project);
        logger.info("Project {} deleted successfully", projectId);
    }
    
    /**
     * Validate status transition
     */
    private void validateStatusTransition(ProjectStatus currentStatus, ProjectStatus newStatus) {
        if (currentStatus == newStatus) {
            return; // No change
        }
        
        switch (currentStatus) {
            case YET_TO_START:
                if (newStatus != ProjectStatus.IN_PROGRESS) {
                    throw new RuntimeException("Can only move from YET_TO_START to IN_PROGRESS");
                }
                break;
            case IN_PROGRESS:
                if (newStatus != ProjectStatus.COMPLETED) {
                    throw new RuntimeException("Can only move from IN_PROGRESS to COMPLETED");
                }
                break;
            case COMPLETED:
                throw new RuntimeException("Cannot change status of completed project");
        }
    }
    
    /**
     * Convert Project entity to DTO
     */
    private ProjectDto convertToDto(Project project) {
        ProjectDto dto = new ProjectDto();
        dto.setProjectId(project.getProjectId());
        dto.setClientCompanyId(project.getClientCompanyId());
        dto.setVendorCompanyId(project.getVendorCompanyId());
        dto.setProjectTitle(project.getProjectTitle());
        dto.setProjectDescription(project.getProjectDescription());
        dto.setProjectDomain(project.getProjectDomain());
        dto.setRequiredMembers(project.getRequiredMembers());
        dto.setProjectBudget(project.getProjectBudget());
        dto.setProjectDuration(project.getProjectDuration());
        dto.setProjectStartDate(project.getProjectStartDate());
        dto.setProjectEndDate(project.getProjectEndDate());
        dto.setProjectStatus(project.getProjectStatus());
        dto.setProjectCreatedDate(project.getProjectCreatedDate());
        dto.setProjectUpdatedDate(project.getProjectUpdatedDate());
        dto.setAttachments(project.getAttachments());
        
        return dto;
    }
}