package com.freelance.project.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.freelance.project.client.CompanyServiceClient;
import com.freelance.project.client.EmployeeServiceClient;
import com.freelance.project.client.FinanceServiceClient;
import com.freelance.project.dto.CompanyDto;
import com.freelance.project.dto.EmployeeDto;
import com.freelance.project.dto.PaymentNotificationDto;
import com.freelance.project.entity.Project;
import com.freelance.project.entity.ProjectEmployee;
import com.freelance.project.entity.ProjectEmployeeStatus;
import com.freelance.project.repository.ProjectEmployeeRepository;
import com.freelance.project.repository.ProjectRepository;

@Service
public class PaymentNotificationService {
    
    private static final Logger logger = LoggerFactory.getLogger(PaymentNotificationService.class);
    
    @Autowired
    private ProjectRepository projectRepository;
    
    @Autowired
    private ProjectEmployeeRepository projectEmployeeRepository;
    
    @Autowired
    private EmployeeServiceClient employeeServiceClient;
    
    @Autowired
    private CompanyServiceClient companyServiceClient;
    
    @Autowired
    private FinanceServiceClient financeServiceClient;
    
    /**
     * Prepare payment data for a completed project - sends only raw data to finance service
     */
    public PaymentNotificationDto preparePaymentData(Long projectId) {
        logger.info("Preparing payment data for project: {}", projectId);
        
        // Get project details
        Project project = projectRepository.findById(projectId)
            .orElseThrow(() -> new RuntimeException("Project not found: " + projectId));
        
        // Get client company details
        CompanyDto clientCompany = companyServiceClient.getCompanyById(project.getClientCompanyId());
        
        // Get vendor company details with bank information
        CompanyDto vendorCompany = companyServiceClient.getCompanyById(project.getVendorCompanyId());
        
        // Get working employees
        List<ProjectEmployee> workingEmployees = projectEmployeeRepository
            .findByProjectProjectIdAndStatus(projectId, ProjectEmployeeStatus.WORKING);
        
        List<PaymentNotificationDto.EmployeePaymentDto> employeePayments = new ArrayList<>();
        
        for (ProjectEmployee projectEmployee : workingEmployees) {
            try {
                // Get employee details
                EmployeeDto employee = employeeServiceClient.getEmployeeById(projectEmployee.getEmployeeId());
                
                // Create employee payment data - raw data only
                PaymentNotificationDto.EmployeePaymentDto employeePayment = 
                    new PaymentNotificationDto.EmployeePaymentDto();
                
                employeePayment.setEmployeeId(employee.getEmployeeId());
                employeePayment.setEmployeeName(employee.getFullName());
                employeePayment.setEmployeeEmail(employee.getEmail());
                employeePayment.setSalary(employee.getSalary());
                employeePayment.setWorkingDays(projectEmployee.getWorkingDays());
                employeePayment.setWorkedStartDate(projectEmployee.getWorkedStartDate());
                employeePayment.setWorkedEndDate(projectEmployee.getWorkedEndDate());
                employeePayment.setBankName(employee.getBankName());
                employeePayment.setBankAccountNumber(employee.getBankAccountNumber());
                employeePayment.setIfscCode(employee.getIfscCode());
                employeePayment.setPanNumber(employee.getPanNumber());
                
                employeePayments.add(employeePayment);
                
            } catch (Exception e) {
                logger.error("Failed to get payment data for employee {}: {}", 
                    projectEmployee.getEmployeeId(), e.getMessage());
            }
        }
        
        // Create payment notification DTO
        PaymentNotificationDto paymentData = new PaymentNotificationDto();
        
        // Project information
        paymentData.setProjectId(project.getProjectId());
        paymentData.setProjectTitle(project.getProjectTitle());
        paymentData.setProjectBudget(project.getProjectBudget());
        paymentData.setProjectStartDate(project.getProjectStartDate());
        paymentData.setProjectEndDate(project.getProjectEndDate());
        paymentData.setCompletionDate(LocalDateTime.now());
        
        // Client company information with bank details
        paymentData.setClientCompanyId(clientCompany.getId());
        paymentData.setClientCompanyName(clientCompany.getName());
        paymentData.setClientBankName(clientCompany.getBankName());
        paymentData.setClientBankAccountNumber(clientCompany.getAccountNumber());
        paymentData.setClientIfsc(clientCompany.getIfsc());
        paymentData.setClientAccountHolder(clientCompany.getAccountHolder());
        
        // Vendor company information and bank details
        paymentData.setVendorCompanyId(vendorCompany.getId());
        paymentData.setVendorCompanyName(vendorCompany.getName());
        paymentData.setVendorCompanyPointOfContact(vendorCompany.getPointOfContact());
        paymentData.setVendorBankName(vendorCompany.getBankName());
        paymentData.setVendorBankAccountNumber(vendorCompany.getAccountNumber());
        paymentData.setVendorIfsc(vendorCompany.getIfsc());
        paymentData.setVendorAccountHolder(vendorCompany.getAccountHolder());
        
        // Employee payment details - raw data only
        paymentData.setEmployeePayments(employeePayments);
        
        logger.info("Payment data prepared for project {} with {} employees", 
            projectId, employeePayments.size());
        
        return paymentData;
    }
    
    /**
     * Send payment notification to finance team
     */
    public boolean sendToFinanceTeam(Long projectId) {
        logger.info("Sending payment notification to finance team for project: {}", projectId);
        
        try {
            PaymentNotificationDto paymentData = preparePaymentData(projectId);
            boolean success = financeServiceClient.sendPaymentNotification(paymentData);
            
            if (success) {
                logger.info("Payment notification sent successfully for project: {}", projectId);
            } else {
                logger.error("Failed to send payment notification for project: {}", projectId);
            }
            
            return success;
            
        } catch (Exception e) {
            logger.error("Error sending payment notification for project {}: {}", projectId, e.getMessage());
            throw new RuntimeException("Failed to send payment notification: " + e.getMessage(), e);
        }
    }
    
    /**
     * Send bulk payment notifications for multiple projects
     */
    public boolean sendBulkPaymentNotifications(List<Long> projectIds) {
        logger.info("Sending bulk payment notifications for {} projects", projectIds.size());
        
        try {
            List<PaymentNotificationDto> paymentDataList = new ArrayList<>();
            
            for (Long projectId : projectIds) {
                try {
                    PaymentNotificationDto paymentData = preparePaymentData(projectId);
                    paymentDataList.add(paymentData);
                } catch (Exception e) {
                    logger.error("Failed to prepare payment data for project {}: {}", projectId, e.getMessage());
                    // Continue with other projects
                }
            }
            
            if (paymentDataList.isEmpty()) {
                logger.warn("No valid payment data to send");
                return false;
            }
            
            boolean success = financeServiceClient.sendBulkPaymentNotifications(paymentDataList);
            
            if (success) {
                logger.info("Bulk payment notifications sent successfully for {} projects", paymentDataList.size());
            } else {
                logger.error("Failed to send bulk payment notifications");
            }
            
            return success;
            
        } catch (Exception e) {
            logger.error("Error sending bulk payment notifications: {}", e.getMessage());
            throw new RuntimeException("Failed to send bulk payment notifications: " + e.getMessage(), e);
        }
    }
    
    /**
     * Check if finance service is available
     */
    public boolean isFinanceServiceAvailable() {
        return financeServiceClient.isFinanceServiceAvailable();
    }
    
    /**
     * Get payment data without sending (for preview/validation)
     */
    public PaymentNotificationDto getPaymentDataPreview(Long projectId) {
        logger.debug("Getting payment data preview for project: {}", projectId);
        
        return preparePaymentData(projectId);
    }
}