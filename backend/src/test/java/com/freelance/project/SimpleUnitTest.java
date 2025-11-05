package com.freelance.project;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;

import org.junit.jupiter.api.Test;

import com.freelance.project.entity.Project;
import com.freelance.project.entity.ProjectStatus;

class SimpleUnitTest {

    @Test
    void testProjectCreation() {
        Project project = new Project(
            1L, 2L, "Test Project", "Test Description",
            Arrays.asList(1L, 2L), 5, new BigDecimal("50000.00"),
            30, LocalDate.now().plusDays(1), LocalDate.now().plusDays(31),
            "test-attachment.pdf"
        );

        assertNotNull(project);
        assertEquals("Test Project", project.getProjectTitle());
        assertEquals(1L, project.getClientCompanyId());
        assertEquals(2L, project.getVendorCompanyId());
        assertEquals(ProjectStatus.YET_TO_START, project.getProjectStatus());
        assertEquals(new BigDecimal("50000.00"), project.getProjectBudget());
    }

    @Test
    void testProjectStatusTransition() {
        Project project = new Project();
        project.setProjectStatus(ProjectStatus.YET_TO_START);
        
        assertEquals(ProjectStatus.YET_TO_START, project.getProjectStatus());
        
        project.setProjectStatus(ProjectStatus.IN_PROGRESS);
        assertEquals(ProjectStatus.IN_PROGRESS, project.getProjectStatus());
        
        project.setProjectStatus(ProjectStatus.COMPLETED);
        assertEquals(ProjectStatus.COMPLETED, project.getProjectStatus());
    }

    @Test
    void testProjectBudgetCalculation() {
        BigDecimal budget1 = new BigDecimal("10000.00");
        BigDecimal budget2 = new BigDecimal("20000.00");
        BigDecimal totalBudget = budget1.add(budget2);
        
        assertEquals(new BigDecimal("30000.00"), totalBudget);
    }

    @Test
    void testProjectDurationCalculation() {
        LocalDate startDate = LocalDate.of(2024, 1, 1);
        LocalDate endDate = LocalDate.of(2024, 1, 31);
        
        long duration = java.time.temporal.ChronoUnit.DAYS.between(startDate, endDate);
        assertEquals(30, duration);
    }

    @Test
    void testProjectValidation() {
        Project project = new Project();
        
        // Test required fields
        project.setProjectTitle("Valid Title");
        project.setProjectDescription("Valid Description");
        project.setRequiredMembers(5);
        project.setProjectBudget(new BigDecimal("1000.00"));
        project.setProjectDuration(30);
        project.setAttachments("valid-attachment.pdf");
        
        assertNotNull(project.getProjectTitle());
        assertNotNull(project.getProjectDescription());
        assertTrue(project.getRequiredMembers() > 0);
        assertTrue(project.getProjectBudget().compareTo(BigDecimal.ZERO) > 0);
        assertTrue(project.getProjectDuration() > 0);
        assertNotNull(project.getAttachments());
    }
}