package com.freelance.project.service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.freelance.project.client.EmployeeServiceClient;
import com.freelance.project.dto.EmployeeDto;
import com.freelance.project.dto.SkillDto;
import com.freelance.project.entity.Project;
import com.freelance.project.repository.ProjectRepository;

@Service
public class EmployeeMatchingService {
    
    private static final Logger logger = LoggerFactory.getLogger(EmployeeMatchingService.class);
    
    @Autowired
    private EmployeeServiceClient employeeServiceClient;
    
    @Autowired
    private ProjectRepository projectRepository;
    
    @Autowired
    private CompanyValidationService companyValidationService;
    
    /**
     * Find matching employees for a project based on skill requirements
     */
    @SuppressWarnings("unused")
    public List<EmployeeDto> findMatchingEmployees(Long projectId) {
        logger.info("Finding matching employees for project: {}", projectId);
        
        Project project = projectRepository.findById(projectId)
            .orElseThrow(() -> new RuntimeException("Project not found: " + projectId));
        
        List<Long> requiredSkills = project.getProjectDomain();
        
        // Search employees by required skills with minimum proficiency
        List<EmployeeDto> matchingEmployees = employeeServiceClient
            .searchEmployeesBySkills(requiredSkills, 5); // Minimum proficiency of 5
        
        // Filter employees by company affiliation (must belong to vendor company)
        List<EmployeeDto> companyFilteredEmployees = matchingEmployees.stream()
            .filter(employee -> companyValidationService.validateEmployeeCompanyMatch(employee.getEmployeeId(), project))
            .collect(Collectors.toList());
        
        // Rank employees based on skill match and proficiency
        List<EmployeeDto> rankedEmployees = rankEmployeesBySkillMatch(companyFilteredEmployees, requiredSkills);
        
        logger.info("Found {} matching employees for project {}", rankedEmployees.size(), projectId);
        return rankedEmployees;
    }
    
    /**
     * Find employees with specific skill criteria
     */
    public List<EmployeeDto> findEmployeesBySkillCriteria(List<Long> skillIds, Integer minProficiency) {
        logger.debug("Finding employees by skill criteria: skills={}, minProficiency={}", skillIds, minProficiency);
        
        return employeeServiceClient.searchEmployeesBySkills(skillIds, minProficiency);
    }
    
    /**
     * Rank employees based on skill proficiency and experience
     */
    public List<EmployeeDto> rankEmployeesBySkillMatch(List<EmployeeDto> employees, List<Long> requiredSkills) {
        logger.debug("Ranking {} employees by skill match", employees.size());
        
        return employees.stream()
            .map(employee -> {
                double score = calculateEmployeeScore(employee, requiredSkills);
                return new RankedEmployee(employee, score);
            })
            .sorted((a, b) -> Double.compare(b.score, a.score))
            .map(rankedEmployee -> rankedEmployee.employee)
            .collect(Collectors.toList());
    }
    
    /**
     * Calculate employee score based on skill match and experience
     */
    private double calculateEmployeeScore(EmployeeDto employee, List<Long> requiredSkills) {
        if (employee == null || employee.getSkills() == null || employee.getSkills().isEmpty() || requiredSkills.isEmpty()) {
            return 0.0;
        }
        
        double totalScore = 0.0;
        int matchedSkills = 0;
        
        Map<Long, SkillDto> employeeSkillMap = employee.getSkills().stream()
            .filter(skill -> skill != null && skill.getSkillId() != null)
            .collect(Collectors.toMap(SkillDto::getSkillId, skill -> skill));
        
        for (Long requiredSkillId : requiredSkills) {
            if (requiredSkillId == null) continue;
            
            SkillDto employeeSkill = employeeSkillMap.get(requiredSkillId);
            if (employeeSkill != null && employeeSkill.getProficiencyLevel() != null) {
                matchedSkills++;
                
                // Convert proficiency level to numeric score
                double proficiencyScore = getProficiencyScore(employeeSkill.getProficiencyLevel());
                double skillScore = proficiencyScore * 0.6;
                
                // Add experience bonus
                if (employeeSkill.getYearsOfExperience() != null) {
                    skillScore += Math.min(employeeSkill.getYearsOfExperience().doubleValue(), 10.0) * 0.3;
                }
                
                // Primary skill bonus
                if (Boolean.TRUE.equals(employeeSkill.getIsPrimarySkill())) {
                    skillScore += 1.0; // Bonus for primary skills
                }
                
                totalScore += skillScore;
            }
        }
        
        if (requiredSkills.isEmpty()) return 0.0;
        
        double matchPercentage = (double) matchedSkills / requiredSkills.size();
        double baseScore = (totalScore / requiredSkills.size()) * matchPercentage;
        
        if (employee.getHireDate() != null) {
            long yearsOfService = java.time.temporal.ChronoUnit.YEARS.between(employee.getHireDate(), java.time.LocalDate.now());
            double experienceBonus = Math.min(yearsOfService * 0.1, 2.0);
            baseScore += experienceBonus;
        }
        
        return baseScore;
    }
    
    /**
     * Find employees suitable for a specific employee (reverse matching)
     */
    public List<EmployeeDto> findSuitableProjects(Long employeeId) {
        logger.debug("Finding suitable projects for employee: {}", employeeId);
        
        if (employeeId == null) {
            return new ArrayList<>();
        }
        
        try {
            List<SkillDto> employeeSkills = employeeServiceClient.getEmployeeSkills(employeeId);
            
            if (employeeSkills == null || employeeSkills.isEmpty()) {
                return new ArrayList<>();
            }
            
            // This would return projects, but since we're in EmployeeMatchingService,
            // we'll return empty list for now. This method might belong in ProjectService.
            return new ArrayList<>();
        } catch (Exception e) {
            logger.error("Error finding suitable projects for employee {}: {}", employeeId, e.getMessage());
            return new ArrayList<>();
        }
    }
    
    /**
     * Get skill gaps for a project (skills needed but not covered by current employees)
     */
    public List<Long> getSkillGapsForProject(Long projectId, List<Long> currentEmployeeIds) {
        logger.debug("Analyzing skill gaps for project: {}", projectId);
        
        if (projectId == null) {
            return new ArrayList<>();
        }
        
        Project project = projectRepository.findById(projectId)
            .orElseThrow(() -> new RuntimeException("Project not found: " + projectId));
        
        List<Long> requiredSkills = project.getProjectDomain();
        if (requiredSkills == null || requiredSkills.isEmpty()) {
            return new ArrayList<>();
        }
        
        Set<Long> coveredSkills = new HashSet<>();
        
        if (currentEmployeeIds != null && !currentEmployeeIds.isEmpty()) {
            for (Long employeeId : currentEmployeeIds) {
                if (employeeId == null) continue;
                
                try {
                    List<SkillDto> employeeSkills = employeeServiceClient.getEmployeeSkills(employeeId);
                    if (employeeSkills != null) {
                        employeeSkills.stream()
                            .filter(skill -> skill != null && skill.getSkillId() != null)
                            .map(SkillDto::getSkillId)
                            .forEach(coveredSkills::add);
                    }
                } catch (Exception e) {
                    logger.warn("Failed to get skills for employee {}: {}", employeeId, e.getMessage());
                }
            }
        }
        
        return requiredSkills.stream()
            .filter(skillId -> skillId != null && !coveredSkills.contains(skillId))
            .collect(Collectors.toList());
    }
    
    /**
     * Check if employee is available for assignment
     */
    public boolean isEmployeeAvailableForProject(Long employeeId) {
        logger.debug("Checking availability for employee: {}", employeeId);
        
        return employeeServiceClient.isEmployeeAvailable(employeeId);
    }
    
    /**
     * Convert proficiency level to numeric score
     */
    private double getProficiencyScore(String proficiencyLevel) {
        if (proficiencyLevel == null) return 0.0;
        
        switch (proficiencyLevel.toLowerCase()) {
            case "expert": return 10.0;
            case "advanced": return 7.5;
            case "intermediate": return 5.0;
            case "beginner": return 2.5;
            default: return 0.0;
        }
    }
    
    /**
     * Helper class for ranking employees
     */
    private static class RankedEmployee {
        final EmployeeDto employee;
        final double score;
        
        RankedEmployee(EmployeeDto employee, double score) {
            this.employee = employee;
            this.score = score;
        }
    }
}