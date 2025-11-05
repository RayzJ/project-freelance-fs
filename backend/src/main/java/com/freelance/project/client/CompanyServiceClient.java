package com.freelance.project.client;

import com.freelance.project.dto.CompanyDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

@Service
public class CompanyServiceClient {
    
    private static final Logger logger = LoggerFactory.getLogger(CompanyServiceClient.class);
    
    private final WebClient companyWebClient;
    
    public CompanyServiceClient(@Qualifier("companyWebClient") WebClient companyWebClient) {
        this.companyWebClient = companyWebClient;
    }
    
    /**
     * Get company details by ID
     */
    public CompanyDto getCompanyById(Long companyId) {
        try {
            logger.debug("Fetching company details for ID: {}", companyId);
            
            return companyWebClient
                    .get()
                    .uri("/api/companies/{id}", companyId)
                    .retrieve()
                    .bodyToMono(CompanyDto.class)
                    .block();
                    
        } catch (WebClientResponseException e) {
            logger.error("Error fetching company {}: {} - {}", companyId, e.getStatusCode(), e.getResponseBodyAsString());
            throw new RuntimeException("Failed to fetch company details: " + e.getMessage(), e);
        } catch (Exception e) {
            logger.error("Unexpected error fetching company {}: {}", companyId, e.getMessage());
            throw new RuntimeException("Failed to fetch company details", e);
        }
    }
    
    /**
     * Get company bank details by company ID
     */
    public CompanyDto getCompanyBankDetails(Long companyId) {
        try {
            logger.debug("Fetching bank details for company ID: {}", companyId);
            
            return companyWebClient
                    .get()
                    .uri("/api/companies/{id}/bank-details", companyId)
                    .retrieve()
                    .bodyToMono(CompanyDto.class)
                    .block();
                    
        } catch (WebClientResponseException e) {
            logger.error("Error fetching bank details for company {}: {} - {}", companyId, e.getStatusCode(), e.getResponseBodyAsString());
            throw new RuntimeException("Failed to fetch company bank details: " + e.getMessage(), e);
        } catch (Exception e) {
            logger.error("Unexpected error fetching bank details for company {}: {}", companyId, e.getMessage());
            throw new RuntimeException("Failed to fetch company bank details", e);
        }
    }
    
    /**
     * Validate if company exists and is active
     */
    public boolean validateCompany(Long companyId) {
        try {
            logger.debug("Validating company ID: {}", companyId);
            
            return companyWebClient
                    .get()
                    .uri("/api/companies/{id}/validate", companyId)
                    .retrieve()
                    .bodyToMono(Boolean.class)
                    .block();
                    
        } catch (WebClientResponseException e) {
            logger.error("Error validating company {}: {} - {}", companyId, e.getStatusCode(), e.getResponseBodyAsString());
            return false; // Assume invalid if service is down
        } catch (Exception e) {
            logger.error("Unexpected error validating company {}: {}", companyId, e.getMessage());
            return false; // Assume invalid if service is down
        }
    }
    
    /**
     * Get company profile with basic information
     */
    public CompanyDto getCompanyProfile(Long companyId) {
        try {
            logger.debug("Fetching company profile for ID: {}", companyId);
            
            return companyWebClient
                    .get()
                    .uri("/api/companies/{id}/profile", companyId)
                    .retrieve()
                    .bodyToMono(CompanyDto.class)
                    .block();
                    
        } catch (WebClientResponseException e) {
            logger.error("Error fetching company profile {}: {} - {}", companyId, e.getStatusCode(), e.getResponseBodyAsString());
            throw new RuntimeException("Failed to fetch company profile: " + e.getMessage(), e);
        } catch (Exception e) {
            logger.error("Unexpected error fetching company profile {}: {}", companyId, e.getMessage());
            throw new RuntimeException("Failed to fetch company profile", e);
        }
    }
}