import { Routes } from '@angular/router';
import { CompaniesComponent } from './components/companies/companies.component';
import { ProjectsComponent } from './components/projects/projects.component';
import { CreateProjectComponent } from './components/projects/create-project.component';
import { AddEmployeeComponent } from './components/employees/add-employee.component';
import { ProjectEmployeesComponent } from './components/employees/project-employees.component';

export const routes: Routes = [
  { path: '', redirectTo: '/companies', pathMatch: 'full' },
  { path: 'companies', component: CompaniesComponent },
  { path: 'projects', component: ProjectsComponent },
  { path: 'projects/:companyId', component: ProjectsComponent },
  { path: 'create-project', component: CreateProjectComponent },
  { path: 'add-employee/:projectId', component: AddEmployeeComponent },
  { path: 'project-employees/:projectId', component: ProjectEmployeesComponent }
];
