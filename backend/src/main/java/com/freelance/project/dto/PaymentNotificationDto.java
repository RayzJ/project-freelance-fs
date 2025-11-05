package com.freelance.project.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class PaymentNotificationDto {
    
    private Long projectId;
    private String projectTitle;
    private BigDecimal projectBudget;
    private LocalDate projectStartDate;
    private LocalDate projectEndDate;
    private LocalDateTime completionDate;
    
    // Client company details
    private Long clientCompanyId;
    private String clientCompanyName;
    private String clientBankName;
    private String clientBankAccountNumber;
    private String clientIfsc;
    private String clientAccountHolder;
    
    // Vendor company details and bank information
    private Long vendorCompanyId;
    private String vendorCompanyName;
    private String vendorCompanyPointOfContact;
    private String vendorBankName;
    private String vendorBankAccountNumber;
    private String vendorIfsc;
    private String vendorAccountHolder;
    
    // Employee payment details
    private List<EmployeePaymentDto> employeePayments;
    
    // Total calculations (raw data for finance team)
    private Integer totalWorkingDays;
    private BigDecimal totalEstimatedCost;
    
    // Constructors
    public PaymentNotificationDto() {}
    
    // Getters and Setters
    public Long getProjectId() { return projectId; }
    public void setProjectId(Long projectId) { this.projectId = projectId; }
    
    public String getProjectTitle() { return projectTitle; }
    public void setProjectTitle(String projectTitle) { this.projectTitle = projectTitle; }
    
    public BigDecimal getProjectBudget() { return projectBudget; }
    public void setProjectBudget(BigDecimal projectBudget) { this.projectBudget = projectBudget; }
    
    public LocalDate getProjectStartDate() { return projectStartDate; }
    public void setProjectStartDate(LocalDate projectStartDate) { this.projectStartDate = projectStartDate; }
    
    public LocalDate getProjectEndDate() { return projectEndDate; }
    public void setProjectEndDate(LocalDate projectEndDate) { this.projectEndDate = projectEndDate; }
    
    public LocalDateTime getCompletionDate() { return completionDate; }
    public void setCompletionDate(LocalDateTime completionDate) { this.completionDate = completionDate; }
    
    public Long getClientCompanyId() { return clientCompanyId; }
    public void setClientCompanyId(Long clientCompanyId) { this.clientCompanyId = clientCompanyId; }
    
    public String getClientCompanyName() { return clientCompanyName; }
    public void setClientCompanyName(String clientCompanyName) { this.clientCompanyName = clientCompanyName; }
    
    public String getClientBankName() { return clientBankName; }
    public void setClientBankName(String clientBankName) { this.clientBankName = clientBankName; }
    
    public String getClientBankAccountNumber() { return clientBankAccountNumber; }
    public void setClientBankAccountNumber(String clientBankAccountNumber) { this.clientBankAccountNumber = clientBankAccountNumber; }
    
    public String getClientIfsc() { return clientIfsc; }
    public void setClientIfsc(String clientIfsc) { this.clientIfsc = clientIfsc; }
    
    public String getClientAccountHolder() { return clientAccountHolder; }
    public void setClientAccountHolder(String clientAccountHolder) { this.clientAccountHolder = clientAccountHolder; }
    
    public Long getVendorCompanyId() { return vendorCompanyId; }
    public void setVendorCompanyId(Long vendorCompanyId) { this.vendorCompanyId = vendorCompanyId; }
    
    public String getVendorCompanyName() { return vendorCompanyName; }
    public void setVendorCompanyName(String vendorCompanyName) { this.vendorCompanyName = vendorCompanyName; }
    
    public String getVendorCompanyPointOfContact() { return vendorCompanyPointOfContact; }
    public void setVendorCompanyPointOfContact(String vendorCompanyPointOfContact) { this.vendorCompanyPointOfContact = vendorCompanyPointOfContact; }
    
    public String getVendorBankName() { return vendorBankName; }
    public void setVendorBankName(String vendorBankName) { this.vendorBankName = vendorBankName; }
    
    public String getVendorBankAccountNumber() { return vendorBankAccountNumber; }
    public void setVendorBankAccountNumber(String vendorBankAccountNumber) { this.vendorBankAccountNumber = vendorBankAccountNumber; }
    
    public String getVendorIfsc() { return vendorIfsc; }
    public void setVendorIfsc(String vendorIfsc) { this.vendorIfsc = vendorIfsc; }
    
    public String getVendorAccountHolder() { return vendorAccountHolder; }
    public void setVendorAccountHolder(String vendorAccountHolder) { this.vendorAccountHolder = vendorAccountHolder; }
    
    public List<EmployeePaymentDto> getEmployeePayments() { return employeePayments; }
    public void setEmployeePayments(List<EmployeePaymentDto> employeePayments) { this.employeePayments = employeePayments; }
    
    public Integer getTotalWorkingDays() { return totalWorkingDays; }
    public void setTotalWorkingDays(Integer totalWorkingDays) { this.totalWorkingDays = totalWorkingDays; }
    
    public BigDecimal getTotalEstimatedCost() { return totalEstimatedCost; }
    public void setTotalEstimatedCost(BigDecimal totalEstimatedCost) { this.totalEstimatedCost = totalEstimatedCost; }
    
    // Nested class for employee payment details
    public static class EmployeePaymentDto {
        private Long employeeId;
        private String employeeName;
        private String employeeEmail;
        private BigDecimal salary;
        private Integer workingDays;
        private LocalDate workedStartDate;
        private LocalDate workedEndDate;
        private String bankName;
        private String bankAccountNumber;
        private String ifscCode;
        private String panNumber;
        
        // Constructors
        public EmployeePaymentDto() {}
        
        // Getters and Setters
        public Long getEmployeeId() { return employeeId; }
        public void setEmployeeId(Long employeeId) { this.employeeId = employeeId; }
        
        public String getEmployeeName() { return employeeName; }
        public void setEmployeeName(String employeeName) { this.employeeName = employeeName; }
        
        public String getEmployeeEmail() { return employeeEmail; }
        public void setEmployeeEmail(String employeeEmail) { this.employeeEmail = employeeEmail; }
        
        public BigDecimal getSalary() { return salary; }
        public void setSalary(BigDecimal salary) { this.salary = salary; }
        
        public Integer getWorkingDays() { return workingDays; }
        public void setWorkingDays(Integer workingDays) { this.workingDays = workingDays; }
        
        public LocalDate getWorkedStartDate() { return workedStartDate; }
        public void setWorkedStartDate(LocalDate workedStartDate) { this.workedStartDate = workedStartDate; }
        
        public LocalDate getWorkedEndDate() { return workedEndDate; }
        public void setWorkedEndDate(LocalDate workedEndDate) { this.workedEndDate = workedEndDate; }
        
        public String getBankName() { return bankName; }
        public void setBankName(String bankName) { this.bankName = bankName; }
        
        public String getBankAccountNumber() { return bankAccountNumber; }
        public void setBankAccountNumber(String bankAccountNumber) { this.bankAccountNumber = bankAccountNumber; }
        
        public String getIfscCode() { return ifscCode; }
        public void setIfscCode(String ifscCode) { this.ifscCode = ifscCode; }
        
        public String getPanNumber() { return panNumber; }
        public void setPanNumber(String panNumber) { this.panNumber = panNumber; }
    }
}