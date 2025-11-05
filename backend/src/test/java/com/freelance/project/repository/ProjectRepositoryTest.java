package com.freelance.project.repository;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import com.freelance.project.entity.Project;
import com.freelance.project.entity.ProjectStatus;

@DataJpaTest
@ActiveProfiles("test")
class ProjectRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private ProjectRepository projectRepository;

    private Project testProject1;
    private Project testProject2;

    @BeforeEach
    void setUp() {
        testProject1 = new Project(
            1L, 2L, "Web Development Project", "E-commerce website development",
            Arrays.asList(1L, 2L), 5, new BigDecimal("50000.00"),
            30, LocalDate.now().plusDays(1), LocalDate.now().plusDays(31),
            "requirements.pdf"
        );
        testProject1.setProjectStatus(ProjectStatus.YET_TO_START);

        testProject2 = new Project(
            3L, 4L, "Mobile App Project", "iOS and Android app development",
            Arrays.asList(3L, 4L), 3, new BigDecimal("75000.00"),
            45, LocalDate.now().plusDays(10), LocalDate.now().plusDays(55),
            "mockups.pdf"
        );
        testProject2.setProjectStatus(ProjectStatus.IN_PROGRESS);

        entityManager.persistAndFlush(testProject1);
        entityManager.persistAndFlush(testProject2);
    }

    @Test
    void findById_Success() {
        Optional<Project> found = projectRepository.findById(testProject1.getProjectId());

        assertTrue(found.isPresent());
        assertEquals("Web Development Project", found.get().getProjectTitle());
        assertEquals(1L, found.get().getClientCompanyId());
    }

    @Test
    void findById_NotFound() {
        Optional<Project> found = projectRepository.findById(999L);

        assertFalse(found.isPresent());
    }

    @Test
    void findAll_Success() {
        List<Project> projects = projectRepository.findAll();

        assertEquals(2, projects.size());
        assertTrue(projects.stream().anyMatch(p -> p.getProjectTitle().equals("Web Development Project")));
        assertTrue(projects.stream().anyMatch(p -> p.getProjectTitle().equals("Mobile App Project")));
    }

    @Test
    void findByProjectStatus_Success() {
        List<Project> yetToStartProjects = projectRepository.findByProjectStatus(ProjectStatus.YET_TO_START);
        List<Project> inProgressProjects = projectRepository.findByProjectStatus(ProjectStatus.IN_PROGRESS);

        assertEquals(1, yetToStartProjects.size());
        assertEquals("Web Development Project", yetToStartProjects.get(0).getProjectTitle());

        assertEquals(1, inProgressProjects.size());
        assertEquals("Mobile App Project", inProgressProjects.get(0).getProjectTitle());
    }

    @Test
    void findByClientCompanyId_Success() {
        List<Project> clientProjects = projectRepository.findByClientCompanyId(1L);

        assertEquals(1, clientProjects.size());
        assertEquals("Web Development Project", clientProjects.get(0).getProjectTitle());
        assertEquals(1L, clientProjects.get(0).getClientCompanyId());
    }

    @Test
    void findByVendorCompanyId_Success() {
        List<Project> vendorProjects = projectRepository.findByVendorCompanyId(2L);

        assertEquals(1, vendorProjects.size());
        assertEquals("Web Development Project", vendorProjects.get(0).getProjectTitle());
        assertEquals(2L, vendorProjects.get(0).getVendorCompanyId());
    }

    @Test
    void findByProjectTitleContainingIgnoreCase_Success() {
        List<Project> webProjects = projectRepository.findByProjectTitleContainingIgnoreCase("web");
        List<Project> appProjects = projectRepository.findByProjectTitleContainingIgnoreCase("APP");

        assertEquals(1, webProjects.size());
        assertEquals("Web Development Project", webProjects.get(0).getProjectTitle());

        assertEquals(1, appProjects.size());
        assertEquals("Mobile App Project", appProjects.get(0).getProjectTitle());
    }

    @Test
    void findByDateRange_Success() {
        LocalDate startDate = LocalDate.now();
        LocalDate endDate = LocalDate.now().plusDays(40);

        List<Project> projectsInRange = projectRepository.findByDateRange(startDate, endDate);

        assertEquals(2, projectsInRange.size());
    }

    @Test
    void save_Success() {
        Project newProject = new Project(
            5L, 6L, "New Test Project", "Test project description",
            Arrays.asList(5L, 6L), 2, new BigDecimal("25000.00"),
            15, LocalDate.now().plusDays(5), LocalDate.now().plusDays(20),
            "test.pdf"
        );

        Project saved = projectRepository.save(newProject);

        assertNotNull(saved.getProjectId());
        assertEquals("New Test Project", saved.getProjectTitle());
        assertEquals(ProjectStatus.YET_TO_START, saved.getProjectStatus());
        assertNotNull(saved.getProjectCreatedDate());
    }

    @Test
    void update_Success() {
        Project project = projectRepository.findById(testProject1.getProjectId()).orElseThrow();
        project.setProjectTitle("Updated Project Title");
        project.setProjectStatus(ProjectStatus.IN_PROGRESS);

        Project updated = projectRepository.save(project);

        assertEquals("Updated Project Title", updated.getProjectTitle());
        assertEquals(ProjectStatus.IN_PROGRESS, updated.getProjectStatus());
        assertNotNull(updated.getProjectUpdatedDate());
    }

    @Test
    void delete_Success() {
        Long projectId = testProject1.getProjectId();
        
        projectRepository.deleteById(projectId);
        
        Optional<Project> deleted = projectRepository.findById(projectId);
        assertFalse(deleted.isPresent());
    }

    @Test
    void count_Success() {
        long count = projectRepository.count();
        assertEquals(2, count);
    }

    @Test
    void existsById_Success() {
        boolean exists = projectRepository.existsById(testProject1.getProjectId());
        boolean notExists = projectRepository.existsById(999L);

        assertTrue(exists);
        assertFalse(notExists);
    }
}