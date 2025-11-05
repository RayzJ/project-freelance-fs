package com.freelance.project.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.freelance.project.dto.ProjectDto;
import com.freelance.project.dto.ProjectEmployeeDto;
import com.freelance.project.entity.ProjectStatus;
import com.freelance.project.service.ProjectEmployeeService;
import com.freelance.project.service.ProjectService;

@RestController
@RequestMapping("/api/reports")
@CrossOrigin(origins = "*")
public class ReportsController {
    
    private static final Logger logger = LoggerFactory.getLogger(ReportsController.class);
    
    @Autowired
    private ProjectService projectService;
    
    @Autowired
    private ProjectEmployeeService projectEmployeeService;
    
    /**
     * Project statistics (total, by status, by company)
     */
    @GetMapping("/projects/summary")
    public ResponseEntity<Map<String, Object>> getProjectSummary() {
        logger.debug("Generating project summary report");
        
        try {
            List<ProjectDto> allProjects = projectService.getAllProjects();
            
            Map<String, Object> summary = new HashMap<>();
            summary.put("totalProjects", allProjects.size());
            
            // Count by status
            Map<ProjectStatus, Long> statusCounts = allProjects.stream()
                .collect(Collectors.groupingBy(ProjectDto::getProjectStatus, Collectors.counting()));
            summary.put("projectsByStatus", statusCounts);
            
            // Count by client company
            Map<Long, Long> clientCompanyCounts = allProjects.stream()
                .collect(Collectors.groupingBy(ProjectDto::getClientCompanyId, Collectors.counting()));
            summary.put("projectsByClientCompany", clientCompanyCounts);
            
            // Count by vendor company
            Map<Long, Long> vendorCompanyCounts = allProjects.stream()
                .collect(Collectors.groupingBy(ProjectDto::getVendorCompanyId, Collectors.counting()));
            summary.put("projectsByVendorCompany", vendorCompanyCounts);
            
            return ResponseEntity.ok(summary);
        } catch (Exception e) {
            logger.error("Error generating project summary: {}", e.getMessage());
            throw e;
        }
    }
    
    /**
     * Employee utilization across projects
     */
    @GetMapping("/employees/utilization")
    public ResponseEntity<Map<String, Object>> getEmployeeUtilization() {
        logger.debug("Generating employee utilization report");
        
        try {
            List<ProjectDto> allProjects = projectService.getAllProjects();
            Map<Long, List<ProjectEmployeeDto>> employeeAssignments = new HashMap<>();
            
            // Collect all employee assignments
            for (ProjectDto project : allProjects) {
                List<ProjectEmployeeDto> projectEmployees = projectEmployeeService.getProjectEmployees(project.getProjectId());
                for (ProjectEmployeeDto pe : projectEmployees) {
                    employeeAssignments.computeIfAbsent(pe.getEmployeeId(), k -> new ArrayList<>()).add(pe);
                }
            }
            
            Map<String, Object> utilization = new HashMap<>();
            utilization.put("totalUniqueEmployees", employeeAssignments.size());
            
            // Calculate utilization metrics
            Map<Long, Integer> employeeProjectCounts = employeeAssignments.entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey, e -> e.getValue().size()));
            utilization.put("employeeProjectCounts", employeeProjectCounts);
            
            // Calculate working days per employee
            Map<Long, Integer> employeeWorkingDays = new HashMap<>();
            for (Map.Entry<Long, List<ProjectEmployeeDto>> entry : employeeAssignments.entrySet()) {
                int totalWorkingDays = entry.getValue().stream()
                    .mapToInt(pe -> pe.getWorkingDays() != null ? pe.getWorkingDays() : 0)
                    .sum();
                employeeWorkingDays.put(entry.getKey(), totalWorkingDays);
            }
            utilization.put("employeeWorkingDays", employeeWorkingDays);
            
            return ResponseEntity.ok(utilization);
        } catch (Exception e) {
            logger.error("Error generating employee utilization report: {}", e.getMessage());
            throw e;
        }
    }
    
    /**
     * Most requested skills across projects
     */
    @GetMapping("/skills/demand")
    public ResponseEntity<Map<String, Object>> getSkillDemand() {
        logger.debug("Generating skill demand report");
        
        try {
            List<ProjectDto> allProjects = projectService.getAllProjects();
            
            // Count skill occurrences across all projects
            Map<Long, Long> skillCounts = allProjects.stream()
                .flatMap(project -> project.getProjectDomain().stream())
                .collect(Collectors.groupingBy(skillId -> skillId, Collectors.counting()));
            
            // Sort by demand (descending)
            List<Map.Entry<Long, Long>> sortedSkills = skillCounts.entrySet().stream()
                .sorted(Map.Entry.<Long, Long>comparingByValue().reversed())
                .collect(Collectors.toList());
            
            Map<String, Object> skillDemand = new HashMap<>();
            skillDemand.put("totalUniqueSkills", skillCounts.size());
            skillDemand.put("skillDemandCounts", skillCounts);
            skillDemand.put("topRequestedSkills", sortedSkills.stream()
                .limit(10)
                .collect(Collectors.toMap(
                    entry -> entry.getKey().toString(),
                    Map.Entry::getValue,
                    (e1, e2) -> e1,
                    LinkedHashMap::new
                )));
            
            return ResponseEntity.ok(skillDemand);
        } catch (Exception e) {
            logger.error("Error generating skill demand report: {}", e.getMessage());
            throw e;
        }
    }
    
    /**
     * Project timeline and employee work history
     */
    @GetMapping("/projects/{projectId}/timeline")
    public ResponseEntity<Map<String, Object>> getProjectTimeline(@PathVariable Long projectId) {
        logger.debug("Generating timeline report for project: {}", projectId);
        
        try {
            ProjectDto project = projectService.getProjectDetails(projectId);
            List<ProjectEmployeeDto> employees = projectEmployeeService.getProjectEmployees(projectId);
            
            Map<String, Object> timeline = new HashMap<>();
            timeline.put("project", project);
            timeline.put("employees", employees);
            
            // Calculate project metrics
            int totalWorkingDays = employees.stream()
                .mapToInt(pe -> pe.getWorkingDays() != null ? pe.getWorkingDays() : 0)
                .sum();
            timeline.put("totalWorkingDays", totalWorkingDays);
            
            long workingEmployees = employees.stream()
                .filter(pe -> pe.getStatus().name().equals("WORKING"))
                .count();
            timeline.put("currentWorkingEmployees", workingEmployees);
            
            return ResponseEntity.ok(timeline);
        } catch (Exception e) {
            logger.error("Error generating timeline for project {}: {}", projectId, e.getMessage());
            throw e;
        }
    }
    
    /**
     * All projects for specific company
     */
    @GetMapping("/companies/{companyId}/projects")
    public ResponseEntity<Map<String, Object>> getCompanyProjects(@PathVariable Long companyId,
                                                                @RequestParam(defaultValue = "client") String role) {
        logger.debug("Generating project report for company {} as {}", companyId, role);
        
        try {
            boolean isClient = "client".equalsIgnoreCase(role);
            List<ProjectDto> projects = projectService.getProjectsByCompany(companyId, isClient);
            
            Map<String, Object> report = new HashMap<>();
            report.put("companyId", companyId);
            report.put("role", role);
            report.put("totalProjects", projects.size());
            report.put("projects", projects);
            
            // Calculate status distribution
            Map<ProjectStatus, Long> statusCounts = projects.stream()
                .collect(Collectors.groupingBy(ProjectDto::getProjectStatus, Collectors.counting()));
            report.put("projectsByStatus", statusCounts);
            
            // Calculate total budget
            double totalBudget = projects.stream()
                .mapToDouble(p -> p.getProjectBudget().doubleValue())
                .sum();
            report.put("totalBudget", totalBudget);
            
            return ResponseEntity.ok(report);
        } catch (Exception e) {
            logger.error("Error generating company projects report for company {}: {}", companyId, e.getMessage());
            throw e;
        }
    }
}