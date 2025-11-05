package com.freelance.project.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.freelance.project.entity.Project;
import com.freelance.project.entity.ProjectStatus;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {
    
    // Find projects by status
    List<Project> findByProjectStatus(ProjectStatus status);
    
    // Find projects by client company
    List<Project> findByClientCompanyId(Long clientCompanyId);
    
    // Find projects by vendor company
    List<Project> findByVendorCompanyId(Long vendorCompanyId);
    
    // Find projects by date range
    @Query("SELECT p FROM Project p WHERE p.projectStartDate >= :startDate AND p.projectEndDate <= :endDate")
    List<Project> findByDateRange(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
    
    // Find projects by skill requirements
    @Query("SELECT DISTINCT p FROM Project p JOIN p.projectDomain pd WHERE pd IN :skillIds")
    List<Project> findBySkillRequirements(@Param("skillIds") List<Long> skillIds);
    
    // Find projects by title containing text
    List<Project> findByProjectTitleContainingIgnoreCase(String title);
    
    // Find projects by description containing text
    List<Project> findByProjectDescriptionContainingIgnoreCase(String description);
    
    // Find projects by status and company
    List<Project> findByProjectStatusAndClientCompanyId(ProjectStatus status, Long clientCompanyId);
    
    // Find projects starting within date range
    @Query("SELECT p FROM Project p WHERE p.projectStartDate BETWEEN :startDate AND :endDate")
    List<Project> findProjectsStartingBetween(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
    
    // Find projects ending within date range
    @Query("SELECT p FROM Project p WHERE p.projectEndDate BETWEEN :startDate AND :endDate")
    List<Project> findProjectsEndingBetween(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
    
    // Count projects by status
    long countByProjectStatus(ProjectStatus status);
    
    // Find projects with specific skill and status
    @Query("SELECT DISTINCT p FROM Project p JOIN p.projectDomain pd WHERE pd = :skillId AND p.projectStatus = :status")
    List<Project> findBySkillAndStatus(@Param("skillId") Long skillId, @Param("status") ProjectStatus status);
}