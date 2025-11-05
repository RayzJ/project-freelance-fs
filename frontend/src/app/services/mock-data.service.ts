import { Injectable } from '@angular/core';
import { Company } from '../models/company.model';
import { Project, ProjectStatus, Employee, Skill, ProjectEmployee, ProjectEmployeeStatus } from '../models/project.model';

@Injectable({
  providedIn: 'root'
})
export class MockDataService {

  private companies: Company[] = [
    {
      id: 1,
      name: 'TechCorp Solutions',
      ceoName: 'John Smith',
      pointOfContact: 'Sarah Johnson',
      aboutCompany: 'Leading technology solutions provider',
      isActive: true,
      budget: 5000000,
      monthlyBudget: 500000,
      momGrowthPercent: 15.5,
      currency: 'USD',
      panNumber: 'ABCTY1234D',
      bankName: 'Chase Bank',
      accountNumber: '1234567890',
      ifsc: 'CHAS0001234',
      accountHolder: 'TechCorp Solutions'
    },
    {
      id: 2,
      name: 'InnovateLabs',
      ceoName: 'Emily Davis',
      pointOfContact: 'Michael Brown',
      aboutCompany: 'Innovation-driven software development',
      isActive: true,
      budget: 3000000,
      monthlyBudget: 300000,
      momGrowthPercent: 12.3,
      currency: 'USD',
      panNumber: 'DEFGH5678E',
      bankName: 'Wells Fargo',
      accountNumber: '9876543210',
      ifsc: 'WELL0005678',
      accountHolder: 'InnovateLabs Inc'
    },
    {
      id: 3,
      name: 'DataDriven Inc',
      ceoName: 'Robert Wilson',
      pointOfContact: 'Lisa Anderson',
      aboutCompany: 'Data analytics and AI solutions',
      isActive: true,
      budget: 4500000,
      monthlyBudget: 450000,
      momGrowthPercent: 18.7,
      currency: 'USD',
      panNumber: 'IJKLM9012F',
      bankName: 'Bank of America',
      accountNumber: '5555666677',
      ifsc: 'BOFA0009012',
      accountHolder: 'DataDriven Inc'
    }
  ];

  private skills: Skill[] = [
    { id: 1, name: 'Angular', category: 'Frontend' },
    { id: 2, name: 'React', category: 'Frontend' },
    { id: 3, name: 'Java', category: 'Backend' },
    { id: 4, name: 'Spring Boot', category: 'Backend' },
    { id: 5, name: 'Python', category: 'Backend' },
    { id: 6, name: 'Machine Learning', category: 'AI/ML' },
    { id: 7, name: 'Docker', category: 'DevOps' },
    { id: 8, name: 'Kubernetes', category: 'DevOps' },
    { id: 9, name: 'AWS', category: 'Cloud' },
    { id: 10, name: 'Azure', category: 'Cloud' }
  ];

  private employees: Employee[] = [
    {
      employeeId: 1,
      firstName: 'Alice',
      lastName: 'Johnson',
      email: 'alice.johnson@techcorp.com',
      phoneNumber: '+1-555-0101',
      dateOfBirth: '1990-05-15',
      gender: 'Female',
      designationId: 1,
      hireDate: '2020-01-15',
      companyId: 1,
      salary: 85000,
      bankName: 'Chase Bank',
      bankAccountNumber: '1111222233',
      ifscCode: 'CHAS0001111',
      panNumber: 'ABCDE1111F',
      skills: [this.skills[0], this.skills[3], this.skills[8]],
      isAvailable: true,
      domain: 'Web Development'
    },
    {
      employeeId: 2,
      firstName: 'Bob',
      lastName: 'Smith',
      email: 'bob.smith@innovatelabs.com',
      phoneNumber: '+1-555-0102',
      dateOfBirth: '1988-08-22',
      gender: 'Male',
      designationId: 2,
      hireDate: '2019-03-10',
      companyId: 2,
      salary: 95000,
      bankName: 'Wells Fargo',
      bankAccountNumber: '2222333344',
      ifscCode: 'WELL0002222',
      panNumber: 'FGHIJ2222G',
      skills: [this.skills[1], this.skills[4], this.skills[6]],
      isAvailable: true,
      domain: 'AI/ML'
    },
    {
      employeeId: 3,
      firstName: 'Carol',
      lastName: 'Davis',
      email: 'carol.davis@datadriven.com',
      phoneNumber: '+1-555-0103',
      dateOfBirth: '1992-12-03',
      gender: 'Female',
      designationId: 3,
      hireDate: '2021-06-01',
      companyId: 3,
      salary: 90000,
      bankName: 'Bank of America',
      bankAccountNumber: '3333444455',
      ifscCode: 'BOFA0003333',
      panNumber: 'KLMNO3333H',
      skills: [this.skills[4], this.skills[5], this.skills[9]],
      isAvailable: false,
      domain: 'Data Science'
    }
  ];

  private projects: Project[] = [
    {
      projectId: 1,
      clientCompanyId: 1,
      vendorCompanyId: 2,
      projectTitle: 'E-commerce Platform Development',
      projectDescription: 'Build a modern e-commerce platform with microservices architecture',
      projectDomain: [1, 2],
      requiredMembers: 5,
      projectBudget: 250000,
      projectDuration: 6,
      projectStartDate: '2024-01-15',
      projectEndDate: '2024-07-15',
      projectStatus: ProjectStatus.ACTIVE,
      projectCreatedDate: '2024-01-01T10:00:00',
      projectUpdatedDate: '2024-01-15T14:30:00',
      projectEmployees: [],
      skills: [this.skills[0], this.skills[3], this.skills[8]]
    },
    {
      projectId: 2,
      clientCompanyId: 2,
      vendorCompanyId: 3,
      projectTitle: 'AI-Powered Analytics Dashboard',
      projectDescription: 'Develop an AI-powered analytics dashboard for business intelligence',
      projectDomain: [3, 4],
      requiredMembers: 4,
      projectBudget: 180000,
      projectDuration: 4,
      projectStartDate: '2024-02-01',
      projectEndDate: '2024-06-01',
      projectStatus: ProjectStatus.ACTIVE,
      projectCreatedDate: '2024-01-20T09:00:00',
      projectUpdatedDate: '2024-02-01T11:15:00',
      projectEmployees: [],
      skills: [this.skills[4], this.skills[5], this.skills[9]]
    },
    {
      projectId: 3,
      clientCompanyId: 3,
      vendorCompanyId: 1,
      projectTitle: 'Cloud Migration Project',
      projectDescription: 'Migrate legacy systems to cloud infrastructure',
      projectDomain: [5],
      requiredMembers: 3,
      projectBudget: 320000,
      projectDuration: 8,
      projectStartDate: '2024-03-01',
      projectEndDate: '2024-11-01',
      projectStatus: ProjectStatus.DRAFT,
      projectCreatedDate: '2024-02-15T16:00:00',
      projectUpdatedDate: '2024-02-20T10:45:00',
      projectEmployees: [],
      skills: [this.skills[6], this.skills[7], this.skills[8]]
    }
  ];

  getCompanies(): Company[] {
    return this.companies;
  }

  getCompanyById(id: number): Company | undefined {
    return this.companies.find(c => c.id === id);
  }

  getProjectsByCompanyId(companyId: number): Project[] {
    return this.projects.filter(p => p.clientCompanyId === companyId || p.vendorCompanyId === companyId);
  }

  getAllProjects(): Project[] {
    return this.projects;
  }

  getProjectById(id: number): Project | undefined {
    return this.projects.find(p => p.projectId === id);
  }

  getEmployees(): Employee[] {
    return this.employees;
  }

  getAvailableEmployees(): Employee[] {
    return this.employees.filter(e => e.isAvailable);
  }

  getSkills(): Skill[] {
    return this.skills;
  }

  createProject(project: Omit<Project, 'projectId' | 'projectCreatedDate' | 'projectUpdatedDate'>): Project {
    const newProject: Project = {
      ...project,
      projectId: Math.max(...this.projects.map(p => p.projectId)) + 1,
      projectCreatedDate: new Date().toISOString(),
      projectUpdatedDate: new Date().toISOString(),
      projectEmployees: []
    };
    this.projects.push(newProject);
    return newProject;
  }

  updateProjectStatus(projectId: number, status: ProjectStatus): void {
    const project = this.projects.find(p => p.projectId === projectId);
    if (project) {
      project.projectStatus = status;
      project.projectUpdatedDate = new Date().toISOString();
    }
  }

  assignEmployeeToProject(projectId: number, employeeId: number): void {
    const project = this.projects.find(p => p.projectId === projectId);
    const employee = this.employees.find(e => e.employeeId === employeeId);
    
    if (project && employee && employee.isAvailable) {
      const projectEmployee: ProjectEmployee = {
        id: Date.now(),
        projectId,
        employeeId,
        status: ProjectEmployeeStatus.SELECTED,
        employeeDetails: employee
      };
      project.projectEmployees.push(projectEmployee);
      employee.isAvailable = false;
    }
  }

  updateEmployeeStatus(projectId: number, employeeId: number, status: ProjectEmployeeStatus): void {
    const project = this.projects.find(p => p.projectId === projectId);
    if (project) {
      const projectEmployee = project.projectEmployees.find(pe => pe.employeeId === employeeId);
      if (projectEmployee) {
        projectEmployee.status = status;
        if (status === ProjectEmployeeStatus.TERMINATED) {
          const employee = this.employees.find(e => e.employeeId === employeeId);
          if (employee) {
            employee.isAvailable = true;
          }
        }
      }
    }
  }
}