package com.freelance.project.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.freelance.project.entity.ProjectEmployee;
import com.freelance.project.entity.ProjectEmployeeStatus;

@Repository
public interface ProjectEmployeeRepository extends JpaRepository<ProjectEmployee, Long> {
    
    // Find by project ID
    List<ProjectEmployee> findByProjectProjectId(Long projectId);
    
    // Find by employee ID
    List<ProjectEmployee> findByEmployeeId(Long employeeId);
    
    // Find by project and employee
    Optional<ProjectEmployee> findByProjectProjectIdAndEmployeeId(Long projectId, Long employeeId);
    
    // Find by status
    List<ProjectEmployee> findByStatus(ProjectEmployeeStatus status);
    
    // Find by project and status
    List<ProjectEmployee> findByProjectProjectIdAndStatus(Long projectId, ProjectEmployeeStatus status);
    
    // Find working employees in a project
    @Query("SELECT pe FROM ProjectEmployee pe WHERE pe.project.projectId = :projectId AND pe.status = 'WORKING'")
    List<ProjectEmployee> findWorkingEmployeesByProject(@Param("projectId") Long projectId);
    
    // Find employees by status in project
    @Query("SELECT pe FROM ProjectEmployee pe WHERE pe.project.projectId = :projectId AND pe.status IN :statuses")
    List<ProjectEmployee> findByProjectAndStatuses(@Param("projectId") Long projectId, @Param("statuses") List<ProjectEmployeeStatus> statuses);
    
    // Check if employee is already assigned to project
    boolean existsByProjectProjectIdAndEmployeeId(Long projectId, Long employeeId);
    
    // Find employees with working days calculation
    @Query("SELECT pe FROM ProjectEmployee pe WHERE pe.workingDays > :minDays")
    List<ProjectEmployee> findByWorkingDaysGreaterThan(@Param("minDays") Integer minDays);
    
    // Find employees who worked in date range
    @Query("SELECT pe FROM ProjectEmployee pe WHERE pe.workedStartDate >= :startDate AND (pe.workedEndDate IS NULL OR pe.workedEndDate <= :endDate)")
    List<ProjectEmployee> findByWorkDateRange(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
    
    // Count employees by status in project
    @Query("SELECT COUNT(pe) FROM ProjectEmployee pe WHERE pe.project.projectId = :projectId AND pe.status = :status")
    long countByProjectAndStatus(@Param("projectId") Long projectId, @Param("status") ProjectEmployeeStatus status);
    
    // Find all employees currently working (across all projects)
    @Query("SELECT pe FROM ProjectEmployee pe WHERE pe.status = 'WORKING'")
    List<ProjectEmployee> findAllWorkingEmployees();
    
    // Find employees by project status and employee status
    @Query("SELECT pe FROM ProjectEmployee pe WHERE pe.project.projectStatus = com.freelance.project.entity.ProjectStatus.IN_PROGRESS AND pe.status = :employeeStatus")
    List<ProjectEmployee> findByActiveProjectsAndEmployeeStatus(@Param("employeeStatus") ProjectEmployeeStatus employeeStatus);
    
    // Delete by project and employee
    void deleteByProjectProjectIdAndEmployeeId(Long projectId, Long employeeId);
}