package com.freelance.project.controller;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.freelance.project.dto.ProjectCreateRequest;
import com.freelance.project.dto.ProjectDto;
import com.freelance.project.entity.ProjectStatus;
import com.freelance.project.service.ProjectService;

@WebMvcTest(ProjectController.class)
@ActiveProfiles("test")
class ProjectControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProjectService projectService;

    @Autowired
    private ObjectMapper objectMapper;

    private ProjectDto testProjectDto;
    private ProjectCreateRequest testRequest;

    @BeforeEach
    void setUp() {
        testProjectDto = new ProjectDto();
        testProjectDto.setProjectId(1L);
        testProjectDto.setClientCompanyId(1L);
        testProjectDto.setVendorCompanyId(2L);
        testProjectDto.setProjectTitle("Test Project");
        testProjectDto.setProjectDescription("Test Description");
        testProjectDto.setProjectDomain(Arrays.asList(1L, 2L));
        testProjectDto.setRequiredMembers(5);
        testProjectDto.setProjectBudget(new BigDecimal("50000.00"));
        testProjectDto.setProjectDuration(30);
        testProjectDto.setProjectStartDate(LocalDate.now().plusDays(1));
        testProjectDto.setProjectEndDate(LocalDate.now().plusDays(31));
        testProjectDto.setProjectStatus(ProjectStatus.YET_TO_START);
        testProjectDto.setAttachments("test-attachment.pdf");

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
    void createProject_Success() throws Exception {
        when(projectService.createProject(any(ProjectCreateRequest.class))).thenReturn(testProjectDto);

        mockMvc.perform(post("/api/projects")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.projectId").value(1L))
                .andExpect(jsonPath("$.projectTitle").value("Test Project"))
                .andExpect(jsonPath("$.clientCompanyId").value(1L))
                .andExpect(jsonPath("$.vendorCompanyId").value(2L));

        verify(projectService).createProject(any(ProjectCreateRequest.class));
    }

    @Test
    void createProject_InvalidRequest_BadRequest() throws Exception {
        testRequest.setProjectTitle(""); // Invalid empty title

        mockMvc.perform(post("/api/projects")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testRequest)))
                .andExpect(status().isBadRequest());

        verify(projectService, never()).createProject(any());
    }

    @Test
    void getProjectById_Success() throws Exception {
        when(projectService.getProjectDetails(1L)).thenReturn(testProjectDto);

        mockMvc.perform(get("/api/projects/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.projectId").value(1L))
                .andExpect(jsonPath("$.projectTitle").value("Test Project"));

        verify(projectService).getProjectDetails(1L);
    }

    @Test
    void getProjectById_NotFound() throws Exception {
        when(projectService.getProjectDetails(1L)).thenThrow(new RuntimeException("Project not found: 1"));

        mockMvc.perform(get("/api/projects/1"))
                .andExpect(status().isNotFound());

        verify(projectService).getProjectDetails(1L);
    }

    @Test
    void getAllProjects_Success() throws Exception {
        List<ProjectDto> projects = Arrays.asList(testProjectDto);
        when(projectService.getAllProjects()).thenReturn(projects);

        mockMvc.perform(get("/api/projects"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].projectId").value(1L))
                .andExpect(jsonPath("$[0].projectTitle").value("Test Project"));

        verify(projectService).getAllProjects();
    }

    @Test
    void updateProjectStatus_Success() throws Exception {
        testProjectDto.setProjectStatus(ProjectStatus.IN_PROGRESS);
        when(projectService.updateProjectStatus(1L, ProjectStatus.IN_PROGRESS)).thenReturn(testProjectDto);

        mockMvc.perform(put("/api/projects/1/status")
                .param("status", "IN_PROGRESS"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.projectStatus").value("IN_PROGRESS"));

        verify(projectService).updateProjectStatus(1L, ProjectStatus.IN_PROGRESS);
    }

    @Test
    void updateProject_Success() throws Exception {
        when(projectService.updateProject(eq(1L), any(ProjectCreateRequest.class))).thenReturn(testProjectDto);

        mockMvc.perform(put("/api/projects/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.projectId").value(1L))
                .andExpect(jsonPath("$.projectTitle").value("Test Project"));

        verify(projectService).updateProject(eq(1L), any(ProjectCreateRequest.class));
    }

    @Test
    void deleteProject_Success() throws Exception {
        doNothing().when(projectService).deleteProject(1L);

        mockMvc.perform(delete("/api/projects/1"))
                .andExpect(status().isNoContent());

        verify(projectService).deleteProject(1L);
    }

    @Test
    void getProjectsByStatus_Success() throws Exception {
        List<ProjectDto> projects = Arrays.asList(testProjectDto);
        when(projectService.getProjectsByStatus(ProjectStatus.YET_TO_START)).thenReturn(projects);

        mockMvc.perform(get("/api/projects/status/YET_TO_START"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].projectStatus").value("YET_TO_START"));

        verify(projectService).getProjectsByStatus(ProjectStatus.YET_TO_START);
    }

    @Test
    void getProjectsByCompany_Success() throws Exception {
        List<ProjectDto> projects = Arrays.asList(testProjectDto);
        when(projectService.getProjectsByCompany(1L, true)).thenReturn(projects);

        mockMvc.perform(get("/api/projects/company/1")
                .param("isClient", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].clientCompanyId").value(1L));

        verify(projectService).getProjectsByCompany(1L, true);
    }

    @Test
    void searchProjectsByTitle_Success() throws Exception {
        List<ProjectDto> projects = Arrays.asList(testProjectDto);
        when(projectService.searchProjectsByTitle("Test")).thenReturn(projects);

        mockMvc.perform(get("/api/projects/search")
                .param("title", "Test"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].projectTitle").value("Test Project"));

        verify(projectService).searchProjectsByTitle("Test");
    }
}