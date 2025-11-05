package com.freelance.project.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.freelance.project.client.CompanyServiceClient;
import com.freelance.project.dto.ProjectCreateRequest;
import com.freelance.project.dto.ProjectDto;
import com.freelance.project.entity.Project;
import com.freelance.project.entity.ProjectStatus;
import com.freelance.project.repository.ProjectRepository;

@ExtendWith(MockitoExtension.class)
class ProjectServiceTest {

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private CompanyServiceClient companyServiceClient;

    @InjectMocks
    private ProjectService projectService;

    private Project testProject;
    private ProjectCreateRequest testRequest;

    @BeforeEach
    void setUp() {
        testProject = new Project(
            1L, 2L, "Test Project", "Test Description",
            Arrays.asList(1L, 2L), 5, new BigDecimal("50000.00"),
            30, LocalDate.now().plusDays(1), LocalDate.now().plusDays(31),
            "test-attachment.pdf"
        );
        testProject.setProjectId(1L);

        testRequest = new ProjectCreateRequest();
        testRequest.setClientCompanyId(1L);
        testRequest.setVendorCompanyId(2L);
        testRequest.setProjectTitle("Test Project");
        testRequest.setProjectDescription("Test Description");
        testRequest.setProjectDomain(Arrays.asList(1L, 2L));
        testRequest.setRequiredMembers(5);
        testRequest.setProjectBudget(new BigDecimal("50000.00"));
        testRequest.setProjectDuration(30);
        testRequest.setProjectStartDate(LocalDate.now().plusDays(1));
        testRequest.setProjectEndDate(LocalDate.now().plusDays(31));
        testRequest.setAttachments("test-attachment.pdf");
    }

    @Test
    void createProject_Success() {
        when(companyServiceClient.validateCompany(1L)).thenReturn(true);
        when(companyServiceClient.validateCompany(2L)).thenReturn(true);
        when(projectRepository.save(any(Project.class))).thenReturn(testProject);

        ProjectDto result = projectService.createProject(testRequest);

        assertNotNull(result);
        assertEquals("Test Project", result.getProjectTitle());
        assertEquals(1L, result.getClientCompanyId());
        assertEquals(2L, result.getVendorCompanyId());
        verify(companyServiceClient).validateCompany(1L);
        verify(companyServiceClient).validateCompany(2L);
        verify(projectRepository).save(any(Project.class));
    }

    @Test
    void createProject_InvalidClientCompany_ThrowsException() {
        when(companyServiceClient.validateCompany(1L)).thenReturn(false);

        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> projectService.createProject(testRequest));
        assertEquals("Invalid client company ID: 1", exception.getMessage());
        verify(companyServiceClient).validateCompany(1L);
        verify(projectRepository, never()).save(any());
    }

    @Test
    void updateProjectStatus_Success() {
        when(projectRepository.findById(1L)).thenReturn(Optional.of(testProject));
        when(projectRepository.save(any(Project.class))).thenReturn(testProject);

        ProjectDto result = projectService.updateProjectStatus(1L, ProjectStatus.IN_PROGRESS);

        assertNotNull(result);
        assertEquals(ProjectStatus.IN_PROGRESS, testProject.getProjectStatus());
        verify(projectRepository).findById(1L);
        verify(projectRepository).save(testProject);
    }

    @Test
    void updateProjectStatus_ProjectNotFound_ThrowsException() {
        when(projectRepository.findById(1L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> projectService.updateProjectStatus(1L, ProjectStatus.IN_PROGRESS));
        assertEquals("Project not found: 1", exception.getMessage());
        verify(projectRepository).findById(1L);
        verify(projectRepository, never()).save(any());
    }

    @Test
    void getProjectDetails_Success() {
        when(projectRepository.findById(1L)).thenReturn(Optional.of(testProject));

        ProjectDto result = projectService.getProjectDetails(1L);

        assertNotNull(result);
        assertEquals(1L, result.getProjectId());
        assertEquals("Test Project", result.getProjectTitle());
        verify(projectRepository).findById(1L);
    }

    @Test
    void getAllProjects_Success() {
        List<Project> projects = Arrays.asList(testProject);
        when(projectRepository.findAll()).thenReturn(projects);

        List<ProjectDto> result = projectService.getAllProjects();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Test Project", result.get(0).getProjectTitle());
        verify(projectRepository).findAll();
    }

    @Test
    void deleteProject_Success() {
        when(projectRepository.findById(1L)).thenReturn(Optional.of(testProject));

        assertDoesNotThrow(() -> projectService.deleteProject(1L));

        verify(projectRepository).findById(1L);
        verify(projectRepository).delete(testProject);
    }

    @Test
    void deleteProject_InProgress_ThrowsException() {
        testProject.setProjectStatus(ProjectStatus.IN_PROGRESS);
        when(projectRepository.findById(1L)).thenReturn(Optional.of(testProject));

        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> projectService.deleteProject(1L));
        assertEquals("Cannot delete project in progress", exception.getMessage());
        verify(projectRepository).findById(1L);
        verify(projectRepository, never()).delete(any());
    }
}