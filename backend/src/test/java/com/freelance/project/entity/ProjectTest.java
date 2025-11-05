package com.freelance.project.entity;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

class ProjectTest {

    private Validator validator;
    private Project validProject;

    @BeforeEach
    void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();

        validProject = new Project(
            1L, 2L, "Test Project", "Test project description",
            Arrays.asList(1L, 2L), 5, new BigDecimal("50000.00"),
            30, LocalDate.now().plusDays(1), LocalDate.now().plusDays(31),
            "test-attachment.pdf"
        );
    }

    @Test
    void createProject_ValidData_Success() {
        Set<ConstraintViolation<Project>> violations = validator.validate(validProject);
        assertTrue(violations.isEmpty());
    }

    @Test
    void createProject_NullClientCompanyId_ValidationFails() {
        validProject.setClientCompanyId(null);
        
        Set<ConstraintViolation<Project>> violations = validator.validate(validProject);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().contains("Client company ID is required")));
    }

    @Test
    void createProject_BlankTitle_ValidationFails() {
        validProject.setProjectTitle("");
        
        Set<ConstraintViolation<Project>> violations = validator.validate(validProject);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().contains("Project title is required")));
    }

    @Test
    void createProject_ZeroRequiredMembers_ValidationFails() {
        validProject.setRequiredMembers(0);
        
        Set<ConstraintViolation<Project>> violations = validator.validate(validProject);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().contains("At least 1 member is required")));
    }

    @Test
    void defaultConstructor_Success() {
        Project project = new Project();
        assertNull(project.getProjectId());
        assertNull(project.getProjectTitle());
        assertEquals(ProjectStatus.YET_TO_START, project.getProjectStatus());
    }

    @Test
    void constructorWithParameters_Success() {
        Project project = new Project(
            1L, 2L, "Test Project", "Description",
            Arrays.asList(1L), 3, new BigDecimal("10000.00"),
            15, LocalDate.now(), LocalDate.now().plusDays(15),
            "attachment.pdf"
        );

        assertEquals(1L, project.getClientCompanyId());
        assertEquals(2L, project.getVendorCompanyId());
        assertEquals("Test Project", project.getProjectTitle());
        assertEquals(ProjectStatus.YET_TO_START, project.getProjectStatus());
    }

    @Test
    void settersAndGetters_Success() {
        Project project = new Project();
        
        project.setProjectId(100L);
        project.setClientCompanyId(1L);
        project.setProjectTitle("New Title");
        project.setProjectStatus(ProjectStatus.IN_PROGRESS);
        
        LocalDateTime now = LocalDateTime.now();
        project.setProjectCreatedDate(now);

        assertEquals(100L, project.getProjectId());
        assertEquals(1L, project.getClientCompanyId());
        assertEquals("New Title", project.getProjectTitle());
        assertEquals(ProjectStatus.IN_PROGRESS, project.getProjectStatus());
        assertEquals(now, project.getProjectCreatedDate());
    }
}