-- Project Microservice Sample Data
-- This script populates the database with sample data for testing and development

-- Insert sample projects
INSERT INTO projects (
    client_company_id, vendor_company_id, project_title, project_description, 
    required_members, project_budget, project_duration, 
    project_start_date, project_end_date, project_status, attachments
) VALUES 
-- Project 1: E-commerce Platform
(1, 2, 'E-commerce Platform Development', 
 'Build a modern, scalable e-commerce platform with React frontend, Spring Boot backend, and MySQL database. Features include user authentication, product catalog, shopping cart, payment integration, and admin dashboard.',
 5, 75000.00, 120, 
 '2024-02-01', '2024-06-01', 'IN_PROGRESS', 
 'requirements.pdf, wireframes.zip, api-spec.yaml'),

-- Project 2: Mobile Banking App
(3, 4, 'Mobile Banking Application', 
 'Develop a secure mobile banking application for iOS and Android platforms. Include features like account management, fund transfers, bill payments, transaction history, and biometric authentication.',
 8, 120000.00, 180, 
 '2024-03-15', '2024-09-15', 'YET_TO_START', 
 'banking-requirements.docx, security-guidelines.pdf, ui-mockups.fig'),

-- Project 3: Inventory Management System
(5, 2, 'Inventory Management System', 
 'Create a comprehensive inventory management system for retail businesses. Features include stock tracking, supplier management, automated reordering, reporting, and barcode scanning.',
 4, 45000.00, 90, 
 '2024-01-10', '2024-04-10', 'COMPLETED', 
 'inventory-specs.pdf, database-schema.sql'),

-- Project 4: Learning Management System
(6, 7, 'Online Learning Management System', 
 'Build an LMS platform for educational institutions with course management, student enrollment, assignment submission, grading system, and video conferencing integration.',
 6, 85000.00, 150, 
 '2024-04-01', '2024-09-01', 'YET_TO_START', 
 'lms-requirements.pdf, course-structure.xlsx'),

-- Project 5: Healthcare Portal
(8, 9, 'Patient Healthcare Portal', 
 'Develop a patient portal for healthcare providers with appointment scheduling, medical records access, prescription management, and telemedicine capabilities.',
 7, 95000.00, 135, 
 '2024-02-15', '2024-07-15', 'IN_PROGRESS', 
 'healthcare-requirements.pdf, hipaa-compliance.docx'),

-- Project 6: Real Estate Platform
(10, 2, 'Real Estate Marketplace', 
 'Create a real estate marketplace with property listings, search filters, virtual tours, mortgage calculator, and agent communication system.',
 5, 65000.00, 105, 
 '2024-05-01', '2024-08-15', 'YET_TO_START', 
 'property-requirements.pdf, market-analysis.xlsx'),

-- Project 7: Food Delivery App
(11, 12, 'Food Delivery Mobile App', 
 'Build a food delivery application with restaurant listings, menu management, order tracking, payment processing, and delivery management.',
 6, 70000.00, 120, 
 '2024-01-20', '2024-05-20', 'COMPLETED', 
 'food-app-specs.pdf, restaurant-onboarding.docx'),

-- Project 8: CRM System
(13, 4, 'Customer Relationship Management System', 
 'Develop a comprehensive CRM system with lead management, sales pipeline, customer communication, reporting, and integration capabilities.',
 4, 55000.00, 100, 
 '2024-03-01', '2024-06-10', 'IN_PROGRESS', 
 'crm-requirements.pdf, integration-specs.yaml');

-- Insert project skill requirements
-- Skill IDs represent different technologies/skills from the Skills microservice
-- 1=Java, 2=Spring Boot, 3=React, 4=MySQL, 5=JavaScript, 6=Node.js, 7=MongoDB, 8=Python, 9=Django, 10=PostgreSQL
-- 11=Swift, 12=Kotlin, 13=Flutter, 14=AWS, 15=Docker, 16=Kubernetes, 17=Redis, 18=Elasticsearch, 19=GraphQL, 20=TypeScript

INSERT INTO project_skill_requirements (project_id, skill_id) VALUES 
-- E-commerce Platform (Project 1) - Full Stack Web
(1, 1), (1, 2), (1, 3), (1, 4), (1, 5), (1, 14), (1, 15),

-- Mobile Banking App (Project 2) - Mobile Development
(2, 11), (2, 12), (2, 13), (2, 1), (2, 2), (2, 10), (2, 14), (2, 17),

-- Inventory Management (Project 3) - Backend Heavy
(3, 1), (3, 2), (3, 4), (3, 5), (3, 15),

-- Learning Management System (Project 4) - Full Stack + Media
(4, 1), (4, 2), (4, 3), (4, 4), (4, 20), (4, 14), (4, 18),

-- Healthcare Portal (Project 5) - Secure Web App
(5, 1), (5, 2), (5, 3), (5, 10), (5, 14), (5, 15), (5, 17),

-- Real Estate Platform (Project 6) - Web + Search
(6, 1), (6, 2), (6, 3), (6, 4), (6, 18), (6, 14),

-- Food Delivery App (Project 7) - Mobile + Backend
(7, 11), (7, 12), (7, 6), (7, 7), (7, 5), (7, 14), (7, 17),

-- CRM System (Project 8) - Enterprise Web
(8, 1), (8, 2), (8, 3), (8, 4), (8, 19), (8, 14), (8, 16);

-- Insert sample project employee assignments
INSERT INTO project_employees (
    project_id, employee_id, status, worked_start_date, worked_end_date, working_days
) VALUES 
-- E-commerce Platform assignments (Project 1 - IN_PROGRESS)
(1, 101, 'WORKING', '2024-02-01', NULL, 45),
(1, 102, 'WORKING', '2024-02-05', NULL, 42),
(1, 103, 'WORKING', '2024-02-10', NULL, 38),
(1, 104, 'SELECTED', NULL, NULL, 0),
(1, 105, 'INTERVIEWING', NULL, NULL, 0),

-- Mobile Banking App assignments (Project 2 - YET_TO_START)
(2, 201, 'SELECTED', NULL, NULL, 0),
(2, 202, 'SELECTED', NULL, NULL, 0),
(2, 203, 'INTERVIEWING', NULL, NULL, 0),
(2, 204, 'INTERVIEWING', NULL, NULL, 0),

-- Inventory Management assignments (Project 3 - COMPLETED)
(3, 301, 'TERMINATED', '2024-01-10', '2024-04-10', 65),
(3, 302, 'TERMINATED', '2024-01-10', '2024-04-10', 65),
(3, 303, 'TERMINATED', '2024-01-15', '2024-04-10', 62),
(3, 304, 'TERMINATED', '2024-01-20', '2024-04-05', 55),

-- Healthcare Portal assignments (Project 5 - IN_PROGRESS)
(5, 501, 'WORKING', '2024-02-15', NULL, 35),
(5, 502, 'WORKING', '2024-02-20', NULL, 32),
(5, 503, 'WORKING', '2024-03-01', NULL, 25),
(5, 504, 'SELECTED', NULL, NULL, 0),
(5, 505, 'INTERVIEWING', NULL, NULL, 0),

-- Food Delivery App assignments (Project 7 - COMPLETED)
(7, 701, 'TERMINATED', '2024-01-20', '2024-05-20', 85),
(7, 702, 'TERMINATED', '2024-01-25', '2024-05-20', 82),
(7, 703, 'TERMINATED', '2024-02-01', '2024-05-15', 75),
(7, 704, 'TERMINATED', '2024-02-10', '2024-05-10', 68),

-- CRM System assignments (Project 8 - IN_PROGRESS)
(8, 801, 'WORKING', '2024-03-01', NULL, 28),
(8, 802, 'WORKING', '2024-03-05', NULL, 25),
(8, 803, 'SELECTED', NULL, NULL, 0),
(8, 804, 'INTERVIEWING', NULL, NULL, 0);

-- Add some additional sample data for testing edge cases

-- Project with no employees assigned yet
INSERT INTO projects (
    client_company_id, vendor_company_id, project_title, project_description, 
    required_members, project_budget, project_duration, 
    project_start_date, project_end_date, project_status, attachments
) VALUES 
(14, 15, 'AI Chatbot Development', 
 'Develop an intelligent chatbot using natural language processing for customer support automation.',
 3, 35000.00, 75, 
 '2024-06-01', '2024-08-15', 'YET_TO_START', 
 'ai-requirements.pdf, nlp-models.zip');

-- Add skills for the AI project
INSERT INTO project_skill_requirements (project_id, skill_id) VALUES 
(9, 8), (9, 6), (9, 7), (9, 14); -- Python, Node.js, MongoDB, AWS

-- Project with mixed employee statuses for testing
INSERT INTO projects (
    client_company_id, vendor_company_id, project_title, project_description, 
    required_members, project_budget, project_duration, 
    project_start_date, project_end_date, project_status, attachments
) VALUES 
(16, 17, 'Data Analytics Dashboard', 
 'Create a comprehensive data analytics dashboard with real-time reporting and visualization capabilities.',
 4, 48000.00, 90, 
 '2024-04-15', '2024-07-15', 'IN_PROGRESS', 
 'analytics-requirements.pdf, data-sources.xlsx');

-- Add skills for analytics project
INSERT INTO project_skill_requirements (project_id, skill_id) VALUES 
(10, 8), (10, 3), (10, 10), (10, 18), (10, 14); -- Python, React, PostgreSQL, Elasticsearch, AWS

-- Add employees with various statuses
INSERT INTO project_employees (
    project_id, employee_id, status, worked_start_date, worked_end_date, working_days
) VALUES 
(10, 1001, 'WORKING', '2024-04-15', NULL, 15),
(10, 1002, 'TERMINATED', '2024-04-15', '2024-05-01', 12),
(10, 1003, 'SELECTED', NULL, NULL, 0),
(10, 1004, 'INTERVIEWING', NULL, NULL, 0);