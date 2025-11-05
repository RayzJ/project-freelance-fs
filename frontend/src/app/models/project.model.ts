export enum ProjectStatus {
  DRAFT = 'DRAFT',
  ACTIVE = 'ACTIVE',
  ON_HOLD = 'ON_HOLD',
  COMPLETED = 'COMPLETED',
  CANCELLED = 'CANCELLED'
}

export enum ProjectEmployeeStatus {
  INTERVIEWING = 'INTERVIEWING',
  SELECTED = 'SELECTED',
  WORKING = 'WORKING',
  TERMINATED = 'TERMINATED'
}

export interface Skill {
  id: number;
  name: string;
  category: string;
}

export interface ProjectEmployee {
  id: number;
  projectId: number;
  employeeId: number;
  status: ProjectEmployeeStatus;
  workedStartDate?: string;
  workedEndDate?: string;
  workingDays?: number;
  employeeDetails?: Employee;
}

export interface Employee {
  employeeId: number;
  firstName: string;
  lastName: string;
  email: string;
  phoneNumber: string;
  dateOfBirth: string;
  gender: string;
  designationId: number;
  hireDate: string;
  managerId?: number;
  companyId: number;
  salary: number;
  bankName: string;
  bankAccountNumber: string;
  ifscCode: string;
  panNumber: string;
  skills: Skill[];
  isAvailable: boolean;
  domain: string;
}

export interface Project {
  projectId: number;
  clientCompanyId: number;
  vendorCompanyId: number;
  projectTitle: string;
  projectDescription: string;
  projectDomain: number[];
  requiredMembers: number;
  projectBudget: number;
  projectDuration: number;
  projectStartDate: string;
  projectEndDate: string;
  projectStatus: ProjectStatus;
  projectCreatedDate: string;
  projectUpdatedDate: string;
  attachments?: string;
  projectEmployees: ProjectEmployee[];
  skills: Skill[];
}