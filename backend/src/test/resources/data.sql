-- Test Data for Project Microservice
-- This file contains minimal test data for unit and integration tests

-- Insert test projects
INSERT INTO projects (
    project_id, client_company_id, vendor_company_id, project_title, project_description, 
    required_members, project_budget, project_duration, 
    project_start_date, project_end_date, project_status, attachments
) VALUES 
-- Test Project 1
(1, 1, 2, 'Test E-commerce Platform', 
 'Test project for e-commerce platform development with modern technologies.',
 3, 50000.00, 90, 
 '2024-06-01', '2024-09-01', 'IN_PROGRESS', 
 'test-requirements.pdf'),

-- Test Project 2
(2, 3, 4, 'Test Mobile App', 
 'Test project for mobile application development.',
 2, 30000.00, 60, 
 '2024-07-01', '2024-09-01', 'YET_TO_START', 
 'test-mobile-specs.pdf'),

-- Test Project 3 (Completed)
(3, 5, 6, 'Test Completed Project', 
 'Test project that has been completed.',
 4, 40000.00, 75, 
 '2024-01-01', '2024-03-15', 'COMPLETED', 
 'test-completed-specs.pdf');

-- Insert test project skill requirements
INSERT INTO project_skill_requirements (project_id, skill_id) VALUES 
-- Test Project 1 skills
(1, 1), (1, 2), (1, 3), (1, 4), -- Java, Spring Boot, React, MySQL

-- Test Project 2 skills  
(2, 11), (2, 12), (2, 13), -- Swift, Kotlin, Flutter

-- Test Project 3 skills
(3, 1), (3, 2), (3, 4); -- Java, Spring Boot, MySQL

-- Insert test project employee assignments
INSERT INTO project_employees (
    project_employee_id, project_id, employee_id, status, 
    worked_start_date, worked_end_date, working_days
) VALUES 
-- Test Project 1 employees
(1, 1, 101, 'WORKING', '2024-06-01', NULL, 20),
(2, 1, 102, 'SELECTED', NULL, NULL, 0),
(3, 1, 103, 'INTERVIEWING', NULL, NULL, 0),

-- Test Project 2 employees
(4, 2, 201, 'SELECTED', NULL, NULL, 0),
(5, 2, 202, 'INTERVIEWING', NULL, NULL, 0),

-- Test Project 3 employees (completed)
(6, 3, 301, 'TERMINATED', '2024-01-01', '2024-03-15', 52),
(7, 3, 302, 'TERMINATED', '2024-01-05', '2024-03-15', 50),
(8, 3, 303, 'TERMINATED', '2024-01-10', '2024-03-10', 45);