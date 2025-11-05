package com.freelance.project.controller;

import java.time.LocalDate;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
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

import com.freelance.project.dto.ProjectCreateRequest;
import com.freelance.project.dto.ProjectDto;
import com.freelance.project.entity.ProjectStatus;
import com.freelance.project.service.ProjectService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/projects")
@CrossOrigin(origins = "*")
public class ProjectController {
    
    private static final Logger logger = LoggerFactory.getLogger(ProjectController.class);
    
    @Autowired
    private ProjectService projectService;
    
    /**
     * Create new project with skill requirements
     */
    @PostMapping
    public ResponseEntity<ProjectDto> createProject(@Valid @RequestBody ProjectCreateRequest request) {
        logger.info("Creating new project: {}", request.getProjectTitle());
        
        try {
            ProjectDto project = projectService.createProject(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(project);
        } catch (Exception e) {
            logger.error("Error creating project: {}", e.getMessage());
            throw e;
        }
    }
    
    /**
     * Get project details with skills and employees
     */
    @GetMapping("/{id}")
    public ResponseEntity<ProjectDto> getProject(@PathVariable Long id) {
        logger.debug("Fetching project details for ID: {}", id);
        
        try {
            ProjectDto project = projectService.getProjectDetails(id);
            return ResponseEntity.ok(project);
        } catch (Exception e) {
            logger.error("Error fetching project {}: {}", id, e.getMessage());
            throw e;
        }
    }
    
    /**
     * Update project details
     */
    @PutMapping("/{id}")
    public ResponseEntity<ProjectDto> updateProject(@PathVariable Long id, 
                                                   @Valid @RequestBody ProjectCreateRequest request) {
        logger.info("Updating project: {}", id);
        
        try {
            ProjectDto project = projectService.updateProject(id, request);
            return ResponseEntity.ok(project);
        } catch (Exception e) {
            logger.error("Error updating project {}: {}", id, e.getMessage());
            throw e;
        }
    }
    
    /**
     * Delete project (if allowed)
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProject(@PathVariable Long id) {
        logger.info("Deleting project: {}", id);
        
        try {
            projectService.deleteProject(id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            logger.error("Error deleting project {}: {}", id, e.getMessage());
            throw e;
        }
    }
    
    /**
     * Update project status (YET_TO_START → IN_PROGRESS → COMPLETED)
     */
    @PutMapping("/{id}/status")
    public ResponseEntity<ProjectDto> updateProjectStatus(@PathVariable Long id, 
                                                         @RequestParam ProjectStatus status) {
        logger.info("Updating project {} status to {}", id, status);
        
        try {
            ProjectDto project = projectService.updateProjectStatus(id, status);
            return ResponseEntity.ok(project);
        } catch (Exception e) {
            logger.error("Error updating project {} status: {}", id, e.getMessage());
            throw e;
        }
    }
    
    /**
     * List projects with filtering (status, company, date range)
     */
    @GetMapping
    public ResponseEntity<List<ProjectDto>> getProjects(
            @RequestParam(required = false) ProjectStatus status,
            @RequestParam(required = false) Long clientCompanyId,
            @RequestParam(required = false) Long vendorCompanyId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        
        logger.debug("Fetching projects with filters - status: {}, clientCompany: {}, vendorCompany: {}, dateRange: {} to {}", 
                    status, clientCompanyId, vendorCompanyId, startDate, endDate);
        
        try {
            List<ProjectDto> projects;
            
            if (status != null) {
                projects = projectService.getProjectsByStatus(status);
            } else if (clientCompanyId != null) {
                projects = projectService.getProjectsByCompany(clientCompanyId, true);
            } else if (vendorCompanyId != null) {
                projects = projectService.getProjectsByCompany(vendorCompanyId, false);
            } else if (startDate != null && endDate != null) {
                projects = projectService.getProjectsByDateRange(startDate, endDate);
            } else {
                projects = projectService.getAllProjects();
            }
            
            return ResponseEntity.ok(projects);
        } catch (Exception e) {
            logger.error("Error fetching projects: {}", e.getMessage());
            throw e;
        }
    }
    
    /**
     * Search projects by title, domain, or skills
     */
    @GetMapping("/search")
    public ResponseEntity<List<ProjectDto>> searchProjects(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) List<Long> skillIds) {
        
        logger.debug("Searching projects - title: {}, skills: {}", title, skillIds);
        
        try {
            List<ProjectDto> projects;
            
            if (title != null && !title.trim().isEmpty()) {
                projects = projectService.searchProjectsByTitle(title);
            } else if (skillIds != null && !skillIds.isEmpty()) {
                projects = projectService.getProjectsBySkills(skillIds);
            } else {
                projects = projectService.getAllProjects();
            }
            
            return ResponseEntity.ok(projects);
        } catch (Exception e) {
            logger.error("Error searching projects: {}", e.getMessage());
            throw e;
        }
    }
}