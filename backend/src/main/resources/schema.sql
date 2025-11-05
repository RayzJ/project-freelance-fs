-- Project Microservice Database Schema
-- This script creates the database schema for the project management microservice

-- Create database (uncomment if needed)
-- CREATE DATABASE IF NOT EXISTS project_microservice_db;
-- USE project_microservice_db;

-- Drop tables if they exist (for clean setup)
DROP TABLE IF EXISTS project_skill_requirements;
DROP TABLE IF EXISTS project_employees;
DROP TABLE IF EXISTS projects;

-- Create projects table
CREATE TABLE projects (
    project_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    client_company_id BIGINT NOT NULL,
    vendor_company_id BIGINT NOT NULL,
    project_title VARCHAR(150) NOT NULL,
    project_description VARCHAR(1000) NOT NULL,
    required_members INT NOT NULL,
    project_budget DECIMAL(14,2) NOT NULL,
    project_duration INT NOT NULL,
    project_start_date DATE NOT NULL,
    project_end_date DATE NOT NULL,
    project_status ENUM('YET_TO_START', 'IN_PROGRESS', 'COMPLETED') NOT NULL DEFAULT 'YET_TO_START',
    project_created_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    project_updated_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    attachments VARCHAR(500) NOT NULL,
    
    -- Indexes for better performance
    INDEX idx_client_company (client_company_id),
    INDEX idx_vendor_company (vendor_company_id),
    INDEX idx_project_status (project_status),
    INDEX idx_project_dates (project_start_date, project_end_date),
    INDEX idx_created_date (project_created_date)
);

-- Create project_skill_requirements table (for many-to-many relationship)
CREATE TABLE project_skill_requirements (
    project_id BIGINT NOT NULL,
    skill_id BIGINT NOT NULL,
    
    PRIMARY KEY (project_id, skill_id),
    FOREIGN KEY (project_id) REFERENCES projects(project_id) ON DELETE CASCADE,
    
    -- Index for skill-based queries
    INDEX idx_skill_id (skill_id)
);

-- Create project_employees table
CREATE TABLE project_employees (
    project_employee_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    project_id BIGINT NOT NULL,
    employee_id BIGINT NOT NULL,
    status ENUM('INTERVIEWING', 'SELECTED', 'WORKING', 'TERMINATED') NOT NULL DEFAULT 'INTERVIEWING',
    worked_start_date DATE NULL,
    worked_end_date DATE NULL,
    working_days INT DEFAULT 0,
    
    -- Unique constraint to prevent duplicate assignments
    UNIQUE KEY uk_project_employee (project_id, employee_id),
    
    -- Foreign key constraints
    FOREIGN KEY (project_id) REFERENCES projects(project_id) ON DELETE CASCADE,
    
    -- Indexes for better performance
    INDEX idx_employee_id (employee_id),
    INDEX idx_project_status (project_id, status),
    INDEX idx_employee_status (employee_id, status),
    INDEX idx_working_dates (worked_start_date, worked_end_date)
);

-- Add comments to tables for documentation
ALTER TABLE projects COMMENT = 'Main projects table storing project information and metadata';
ALTER TABLE project_skill_requirements COMMENT = 'Junction table linking projects to required skills';
ALTER TABLE project_employees COMMENT = 'Junction table managing employee assignments to projects';

-- Add column comments for better documentation
ALTER TABLE projects 
    MODIFY COLUMN project_id BIGINT AUTO_INCREMENT COMMENT 'Unique project identifier',
    MODIFY COLUMN client_company_id BIGINT NOT NULL COMMENT 'ID of the client company (from Company microservice)',
    MODIFY COLUMN vendor_company_id BIGINT NOT NULL COMMENT 'ID of the vendor company (from Company microservice)',
    MODIFY COLUMN project_title VARCHAR(150) NOT NULL COMMENT 'Project title/name',
    MODIFY COLUMN project_description VARCHAR(1000) NOT NULL COMMENT 'Detailed project description',
    MODIFY COLUMN required_members INT NOT NULL COMMENT 'Number of team members required',
    MODIFY COLUMN project_budget DECIMAL(14,2) NOT NULL COMMENT 'Total project budget',
    MODIFY COLUMN project_duration INT NOT NULL COMMENT 'Project duration in days',
    MODIFY COLUMN project_start_date DATE NOT NULL COMMENT 'Planned project start date',
    MODIFY COLUMN project_end_date DATE NOT NULL COMMENT 'Planned project end date',
    MODIFY COLUMN project_status ENUM('YET_TO_START', 'IN_PROGRESS', 'COMPLETED') NOT NULL DEFAULT 'YET_TO_START' COMMENT 'Current project status',
    MODIFY COLUMN attachments VARCHAR(500) NOT NULL COMMENT 'Project attachments and documents';

ALTER TABLE project_employees
    MODIFY COLUMN project_employee_id BIGINT AUTO_INCREMENT COMMENT 'Unique assignment identifier',
    MODIFY COLUMN employee_id BIGINT NOT NULL COMMENT 'ID of the employee (from Employee microservice)',
    MODIFY COLUMN status ENUM('INTERVIEWING', 'SELECTED', 'WORKING', 'TERMINATED') NOT NULL DEFAULT 'INTERVIEWING' COMMENT 'Employee assignment status',
    MODIFY COLUMN worked_start_date DATE NULL COMMENT 'Date when employee started working',
    MODIFY COLUMN worked_end_date DATE NULL COMMENT 'Date when employee stopped working',
    MODIFY COLUMN working_days INT DEFAULT 0 COMMENT 'Total business days worked (calculated automatically)';