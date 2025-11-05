package com.freelance.project.client;

import com.freelance.project.dto.EmployeeDto;
import com.freelance.project.dto.SkillDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.ArrayList;
import java.util.List;

@Service
public class EmployeeServiceClient {
    
    private static final Logger logger = LoggerFactory.getLogger(EmployeeServiceClient.class);
    
    private final WebClient employeeWebClient;
    
    public EmployeeServiceClient(@Qualifier("employeeWebClient") WebClient employeeWebClient) {
        this.employeeWebClient = employeeWebClient;
    }
    
    /**
     * Get employee details by ID
     */
    public EmployeeDto getEmployeeById(Long employeeId) {
        if (employeeId == null) {
            throw new IllegalArgumentException("Employee ID cannot be null");
        }
        
        try {
            logger.debug("Fetching employee details for ID: {}", employeeId);
            
            return employeeWebClient
                    .get()
                    .uri("/api/employees/{id}", employeeId)
                    .retrieve()
                    .bodyToMono(EmployeeDto.class)
                    .block();
                    
        } catch (WebClientResponseException e) {
            logger.error("Error fetching employee {}: {} - {}", employeeId, e.getStatusCode(), e.getResponseBodyAsString());
            throw new RuntimeException("Failed to fetch employee details: " + e.getMessage(), e);
        } catch (Exception e) {
            logger.error("Unexpected error fetching employee {}: {}", employeeId, e.getMessage());
            throw new RuntimeException("Failed to fetch employee details", e);
        }
    }
    
    /**
     * Search employees by skills and proficiency
     */
    public List<EmployeeDto> searchEmployeesBySkills(List<Long> skillIds, Integer minProficiency) {
        if (skillIds == null || skillIds.isEmpty()) {
            logger.warn("No skill IDs provided for search");
            return new ArrayList<>();
        }
        
        try {
            logger.debug("Searching employees by skills: {} with min proficiency: {}", skillIds, minProficiency);
            
            List<EmployeeDto> result = employeeWebClient
                    .get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/employees/search")
                            .queryParam("skillIds", skillIds)
                            .queryParam("minProficiency", minProficiency != null ? minProficiency : 1)
                            .build())
                    .retrieve()
                    .bodyToFlux(EmployeeDto.class)
                    .collectList()
                    .block();
                    
            return result != null ? result : new ArrayList<>();
                    
        } catch (WebClientResponseException e) {
            logger.error("Error searching employees by skills: {} - {}", e.getStatusCode(), e.getResponseBodyAsString());
            throw new RuntimeException("Failed to search employees by skills: " + e.getMessage(), e);
        } catch (Exception e) {
            logger.error("Unexpected error searching employees by skills: {}", e.getMessage());
            throw new RuntimeException("Failed to search employees by skills", e);
        }
    }
    
    /**
     * Get employee skills by employee ID
     */
    public List<SkillDto> getEmployeeSkills(Long employeeId) {
        try {
            logger.debug("Fetching skills for employee ID: {}", employeeId);
            
            return employeeWebClient
                    .get()
                    .uri("/api/employees/{id}/skills", employeeId)
                    .retrieve()
                    .bodyToFlux(SkillDto.class)
                    .collectList()
                    .block();
                    
        } catch (WebClientResponseException e) {
            logger.error("Error fetching skills for employee {}: {} - {}", employeeId, e.getStatusCode(), e.getResponseBodyAsString());
            throw new RuntimeException("Failed to fetch employee skills: " + e.getMessage(), e);
        } catch (Exception e) {
            logger.error("Unexpected error fetching employee skills for {}: {}", employeeId, e.getMessage());
            throw new RuntimeException("Failed to fetch employee skills", e);
        }
    }
    
    /**
     * Get employee salary (monthly)
     */
    public java.math.BigDecimal getEmployeeSalary(Long employeeId) {
        try {
            logger.debug("Fetching salary for employee ID: {}", employeeId);
            
            EmployeeDto employee = getEmployeeById(employeeId);
            return employee.getSalary();
            
        } catch (Exception e) {
            logger.error("Error fetching salary for employee {}: {}", employeeId, e.getMessage());
            throw new RuntimeException("Failed to fetch employee salary", e);
        }
    }
    
    /**
     * Check if employee is available for assignment
     */
    public boolean isEmployeeAvailable(Long employeeId) {
        try {
            logger.debug("Checking availability for employee ID: {}", employeeId);
            
            return employeeWebClient
                    .get()
                    .uri("/api/employees/{id}/availability", employeeId)
                    .retrieve()
                    .bodyToMono(Boolean.class)
                    .block();
                    
        } catch (WebClientResponseException e) {
            logger.error("Error checking availability for employee {}: {} - {}", employeeId, e.getStatusCode(), e.getResponseBodyAsString());
            return false; // Assume not available if service is down
        } catch (Exception e) {
            logger.error("Unexpected error checking availability for employee {}: {}", employeeId, e.getMessage());
            return false; // Assume not available if service is down
        }
    }
    
    /**
     * Get employees by skill proficiency range
     */
    public List<EmployeeDto> getEmployeesBySkillProficiency(Long skillId, Integer minProficiency, Integer maxProficiency) {
        try {
            logger.debug("Fetching employees by skill {} with proficiency range: {}-{}", skillId, minProficiency, maxProficiency);
            
            return employeeWebClient
                    .get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/employees/by-skill-proficiency")
                            .queryParam("skillId", skillId)
                            .queryParam("minProficiency", minProficiency)
                            .queryParam("maxProficiency", maxProficiency)
                            .build())
                    .retrieve()
                    .bodyToFlux(EmployeeDto.class)
                    .collectList()
                    .block();
                    
        } catch (WebClientResponseException e) {
            logger.error("Error fetching employees by skill proficiency: {} - {}", e.getStatusCode(), e.getResponseBodyAsString());
            throw new RuntimeException("Failed to fetch employees by skill proficiency: " + e.getMessage(), e);
        } catch (Exception e) {
            logger.error("Unexpected error fetching employees by skill proficiency: {}", e.getMessage());
            throw new RuntimeException("Failed to fetch employees by skill proficiency", e);
        }
    }
}