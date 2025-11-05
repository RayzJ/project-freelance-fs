package com.freelance.project.dto;

import java.io.Serializable;
import java.math.BigDecimal;

public class CompanyDto implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    // Company table fields
    private Long id;
    private String name;
    private String ceoName;
    private String pointOfContact;
    private String aboutCompany;
    private Boolean isActive;
    private BigDecimal budget;
    private BigDecimal monthlyBudget;
    private BigDecimal momGrowthPercent;
    private String currency;
    private String panNumber;
    
    // Bank details (from bank_details table)
    private String bankName;
    private String accountNumber;
    private String ifsc;
    private String accountHolder;
    
    // Constructors
    public CompanyDto() {}
    
    public CompanyDto(Long id, String name, String pointOfContact) {
        this.id = id;
        this.name = name;
        this.pointOfContact = pointOfContact;
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getCeoName() { return ceoName; }
    public void setCeoName(String ceoName) { this.ceoName = ceoName; }
    
    public String getPointOfContact() { return pointOfContact; }
    public void setPointOfContact(String pointOfContact) { this.pointOfContact = pointOfContact; }
    
    public String getAboutCompany() { return aboutCompany; }
    public void setAboutCompany(String aboutCompany) { this.aboutCompany = aboutCompany; }
    
    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }
    
    public BigDecimal getBudget() { return budget; }
    public void setBudget(BigDecimal budget) { this.budget = budget; }
    
    public BigDecimal getMonthlyBudget() { return monthlyBudget; }
    public void setMonthlyBudget(BigDecimal monthlyBudget) { this.monthlyBudget = monthlyBudget; }
    
    public BigDecimal getMomGrowthPercent() { return momGrowthPercent; }
    public void setMomGrowthPercent(BigDecimal momGrowthPercent) { this.momGrowthPercent = momGrowthPercent; }
    
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
    
    public String getPanNumber() { return panNumber; }
    public void setPanNumber(String panNumber) { this.panNumber = panNumber; }
    
    public String getBankName() { return bankName; }
    public void setBankName(String bankName) { this.bankName = bankName; }
    
    public String getAccountNumber() { return accountNumber; }
    public void setAccountNumber(String accountNumber) { this.accountNumber = accountNumber; }
    
    public String getIfsc() { return ifsc; }
    public void setIfsc(String ifsc) { this.ifsc = ifsc; }
    
    public String getAccountHolder() { return accountHolder; }
    public void setAccountHolder(String accountHolder) { this.accountHolder = accountHolder; }
}