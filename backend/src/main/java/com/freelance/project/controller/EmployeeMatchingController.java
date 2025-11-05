package com.freelance.project.controller;

import java.util.List;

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

import com.freelance.project.dto.EmployeeDto;
import com.freelance.project.service.EmployeeMatchingService;
import com.freelance.project.service.ProjectEmployeeService;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class EmployeeMatchingController {
    
    private static final Logger logger = LoggerFactory.getLogger(EmployeeMatchingController.class);
    
    @Autowired
    private EmployeeMatchingService employeeMatchingService;
    
    @Autowired
    private ProjectEmployeeService projectEmployeeService;
    
    /**
     * Find employees matching project skill requirements
     */
    @GetMapping("/projects/{projectId}/matching-employees")
    public ResponseEntity<List<EmployeeDto>> getMatchingEmployees(@PathVariable Long projectId) {
        logger.debug("Finding matching employees for project: {}", projectId);
        
        try {
            List<EmployeeDto> matchingEmployees = employeeMatchingService.findMatchingEmployees(projectId);
            return ResponseEntity.ok(matchingEmployees);
        } catch (Exception e) {
            logger.error("Error finding matching employees for project {}: {}", projectId, e.getMessage());
            throw e;
        }
    }
    
    /**
     * Advanced employee search with custom criteria
     */
    @GetMapping("/projects/{projectId}/search-employees")
    public ResponseEntity<List<EmployeeDto>> searchEmployees(@PathVariable Long projectId,
                                                           @RequestParam List<Long> skillIds,
                                                           @RequestParam(defaultValue = "5") Integer minProficiency) {
        logger.debug("Searching employees for project {} with skills {} and min proficiency {}", 
                    projectId, skillIds, minProficiency);
        
        try {
            List<EmployeeDto> employees = employeeMatchingService.findEmployeesBySkillCriteria(skillIds, minProficiency);
            return ResponseEntity.ok(employees);
        } catch (Exception e) {
            logger.error("Error searching employees for project {}: {}", projectId, e.getMessage());
            throw e;
        }
    }
    
    /**
     * Identify missing skills for project completion
     */
    @GetMapping("/projects/{projectId}/skill-gaps")
    public ResponseEntity<List<Long>> getSkillGaps(@PathVariable Long projectId,
                                                  @RequestParam(required = false) List<Long> currentEmployeeIds) {
        logger.debug("Analyzing skill gaps for project: {}", projectId);
        
        try {
            if (currentEmployeeIds == null) {
                // Get current working employees if not provided
                currentEmployeeIds = projectEmployeeService.getWorkingEmployees(projectId)
                    .stream()
                    .map(pe -> pe.getEmployeeId())
                    .toList();
            }
            
            List<Long> skillGaps = employeeMatchingService.getSkillGapsForProject(projectId, currentEmployeeIds);
            return ResponseEntity.ok(skillGaps);
        } catch (Exception e) {
            logger.error("Error analyzing skill gaps for project {}: {}", projectId, e.getMessage());
            throw e;
        }
    }
    
    /**
     * Find projects suitable for specific employee
     */
    @GetMapping("/employees/{employeeId}/suitable-projects")
    public ResponseEntity<List<EmployeeDto>> getSuitableProjects(@PathVariable Long employeeId) {
        logger.debug("Finding suitable projects for employee: {}", employeeId);
        
        try {
            // This would typically return projects, but our service returns employees
            // This is a placeholder implementation
            List<EmployeeDto> result = employeeMatchingService.findSuitableProjects(employeeId);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            logger.error("Error finding suitable projects for employee {}: {}", employeeId, e.getMessage());
            throw e;
        }
    }
    
    /**
     * Check if employee is available for assignment
     */
    @GetMapping("/employees/{employeeId}/availability")
    public ResponseEntity<Boolean> checkEmployeeAvailability(@PathVariable Long employeeId) {
        logger.debug("Checking availability for employee: {}", employeeId);
        
        try {
            boolean isAvailable = employeeMatchingService.isEmployeeAvailableForProject(employeeId);
            return ResponseEntity.ok(isAvailable);
        } catch (Exception e) {
            logger.error("Error checking availability for employee {}: {}", employeeId, e.getMessage());
            throw e;
        }
    }
    
    /**
     * Get ranked employees for project based on skill match
     */
    @GetMapping("/projects/{projectId}/ranked-employees")
    public ResponseEntity<List<EmployeeDto>> getRankedEmployees(@PathVariable Long projectId,
                                                              @RequestParam List<Long> candidateEmployeeIds) {
        logger.debug("Ranking employees for project: {}", projectId);
        
        try {
            // First get the matching employees
            List<EmployeeDto> matchingEmployees = employeeMatchingService.findMatchingEmployees(projectId);
            
            // Filter to only requested candidates if provided
            if (candidateEmployeeIds != null && !candidateEmployeeIds.isEmpty()) {
                matchingEmployees = matchingEmployees.stream()
                    .filter(emp -> candidateEmployeeIds.contains(emp.getEmployeeId()))
                    .toList();
            }
            
            return ResponseEntity.ok(matchingEmployees);
        } catch (Exception e) {
            logger.error("Error ranking employees for project {}: {}", projectId, e.getMessage());
            throw e;
        }
    }
}