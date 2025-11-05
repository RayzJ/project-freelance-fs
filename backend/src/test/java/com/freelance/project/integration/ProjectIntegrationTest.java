package com.freelance.project.integration;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureWebMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.freelance.project.client.CompanyServiceClient;
import com.freelance.project.dto.ProjectCreateRequest;
import com.freelance.project.entity.Project;
import com.freelance.project.entity.ProjectStatus;
import com.freelance.project.repository.ProjectRepository;

import static org.mockito.Mockito.*;

@SpringBootTest
@AutoConfigureWebMvc
@ActiveProfiles("test")
@Transactional
class ProjectIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CompanyServiceClient companyServiceClient;

    @Test
    void createProject_EndToEnd_Success() throws Exception {
        when(companyServiceClient.validateCompany(1L)).thenReturn(true);
        when(companyServiceClient.validateCompany(2L)).thenReturn(true);

        ProjectCreateRequest request = new ProjectCreateRequest();
        request.setClientCompanyId(1L);
        request.setVendorCompanyId(2L);
        request.setProjectTitle("Integration Test Project");
        request.setProjectDescription("Test project for integration testing");
        request.setProjectDomain(Arrays.asList(1L, 2L));
        request.setRequiredMembers(3);
        request.setProjectBudget(new BigDecimal("30000.00"));
        request.setProjectDuration(20);
        request.setProjectStartDate(LocalDate.now().plusDays(1));
        request.setProjectEndDate(LocalDate.now().plusDays(21));
        request.setAttachments("integration-test.pdf");

        mockMvc.perform(post("/api/projects")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.projectTitle").value("Integration Test Project"))
                .andExpect(jsonPath("$.projectStatus").value("YET_TO_START"));

        assertEquals(1, projectRepository.count());
        Project savedProject = projectRepository.findAll().get(0);
        assertEquals("Integration Test Project", savedProject.getProjectTitle());
        assertEquals(ProjectStatus.YET_TO_START, savedProject.getProjectStatus());
    }

    @Test
    void getProject_EndToEnd_Success() throws Exception {
        Project project = new Project(
            1L, 2L, "Test Project", "Description",
            Arrays.asList(1L), 2, new BigDecimal("15000.00"),
            10, LocalDate.now(), LocalDate.now().plusDays(10),
            "test.pdf"
        );
        Project saved = projectRepository.save(project);

        mockMvc.perform(get("/api/projects/" + saved.getProjectId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.projectTitle").value("Test Project"))
                .andExpect(jsonPath("$.clientCompanyId").value(1L));
    }
}