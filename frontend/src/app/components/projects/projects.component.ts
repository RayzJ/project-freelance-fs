import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { ButtonModule } from 'primeng/button';
import { CardModule } from 'primeng/card';
import { DropdownModule } from 'primeng/dropdown';
import { TagModule } from 'primeng/tag';
import { Project, ProjectStatus } from '../../models/project.model';
import { Company } from '../../models/company.model';
import { MockDataService } from '../../services/mock-data.service';

@Component({
  selector: 'app-projects',
  standalone: true,
  imports: [CommonModule, FormsModule, ButtonModule, CardModule, DropdownModule, TagModule],
  template: `
    <div class="p-6 bg-gray-50 min-h-screen">
      <div class="max-w-7xl mx-auto">
        <div class="flex justify-between items-center mb-8">
          <div>
            <h1 class="text-3xl font-bold text-gray-900">Projects</h1>
            <p class="text-gray-600 mt-2" *ngIf="company">{{company.name}} Projects</p>
          </div>
          <p-button 
            label="Create Project" 
            icon="pi pi-plus"
            (onClick)="createProject()"
            styleClass="p-button-success">
          </p-button>
        </div>
        
        <div class="grid grid-cols-1 lg:grid-cols-2 xl:grid-cols-3 gap-6">
          <div *ngFor="let project of projects" 
               class="bg-white rounded-lg shadow-md hover:shadow-lg transition-shadow duration-300">
            <p-card>
              <ng-template pTemplate="header">
                <div class="p-4 border-b">
                  <h3 class="text-xl font-semibold text-gray-900 mb-2">{{project.projectTitle}}</h3>
                  <div class="flex justify-between items-center">
                    <p-tag 
                      [value]="project.projectStatus" 
                      [severity]="getStatusSeverity(project.projectStatus)">
                    </p-tag>
                    <p-dropdown 
                      [options]="statusOptions" 
                      [(ngModel)]="project.projectStatus"
                      (onChange)="updateStatus(project.projectId, $event.value)"
                      optionLabel="label" 
                      optionValue="value"
                      styleClass="w-32">
                    </p-dropdown>
                  </div>
                </div>
              </ng-template>
              
              <div class="space-y-3">
                <p class="text-sm text-gray-600">{{project.projectDescription}}</p>
                
                <div class="grid grid-cols-2 gap-4 text-sm">
                  <div>
                    <span class="font-medium text-gray-700">Budget:</span>
                    <span class="text-gray-600 ml-1">\${{project.projectBudget | number}}</span>
                  </div>
                  <div>
                    <span class="font-medium text-gray-700">Duration:</span>
                    <span class="text-gray-600 ml-1">{{project.projectDuration}} months</span>
                  </div>
                  <div>
                    <span class="font-medium text-gray-700">Required:</span>
                    <span class="text-gray-600 ml-1">{{project.requiredMembers}} members</span>
                  </div>
                  <div>
                    <span class="font-medium text-gray-700">Assigned:</span>
                    <span class="text-gray-600 ml-1">{{project.projectEmployees.length}} members</span>
                  </div>
                </div>
                
                <div>
                  <span class="text-sm font-medium text-gray-700">Start Date:</span>
                  <span class="text-sm text-gray-600 ml-2">{{project.projectStartDate | date}}</span>
                </div>
                
                <div>
                  <span class="text-sm font-medium text-gray-700">End Date:</span>
                  <span class="text-sm text-gray-600 ml-2">{{project.projectEndDate | date}}</span>
                </div>
                
                <div>
                  <span class="text-sm font-medium text-gray-700">Skills Required:</span>
                  <div class="flex flex-wrap gap-1 mt-1">
                    <span *ngFor="let skill of project.skills" 
                          class="inline-flex items-center px-2 py-1 rounded-full text-xs font-medium bg-blue-100 text-blue-800">
                      {{skill.name}}
                    </span>
                  </div>
                </div>
              </div>
              
              <ng-template pTemplate="footer">
                <div class="flex justify-between items-center pt-4 space-x-2">
                  <p-button 
                    label="Add Employee" 
                    icon="pi pi-user-plus"
                    (onClick)="addEmployee(project.projectId)"
                    styleClass="p-button-sm p-button-outlined">
                  </p-button>
                  <p-button 
                    label="View Employees" 
                    icon="pi pi-users"
                    (onClick)="viewEmployees(project.projectId)"
                    styleClass="p-button-sm">
                  </p-button>
                </div>
              </ng-template>
            </p-card>
          </div>
        </div>
      </div>
    </div>
  `
})
export class ProjectsComponent implements OnInit {
  projects: Project[] = [];
  company: Company | undefined;
  companyId: number | null = null;

  statusOptions = [
    { label: 'Draft', value: ProjectStatus.DRAFT },
    { label: 'Active', value: ProjectStatus.ACTIVE },
    { label: 'On Hold', value: ProjectStatus.ON_HOLD },
    { label: 'Completed', value: ProjectStatus.COMPLETED },
    { label: 'Cancelled', value: ProjectStatus.CANCELLED }
  ];

  constructor(
    private mockDataService: MockDataService,
    private route: ActivatedRoute,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.route.params.subscribe(params => {
      this.companyId = params['companyId'] ? +params['companyId'] : null;
      this.loadProjects();
      if (this.companyId) {
        this.company = this.mockDataService.getCompanyById(this.companyId);
      }
    });
  }

  loadProjects(): void {
    if (this.companyId) {
      this.projects = this.mockDataService.getProjectsByCompanyId(this.companyId);
    } else {
      this.projects = this.mockDataService.getAllProjects();
    }
  }

  getStatusSeverity(status: ProjectStatus): string {
    switch (status) {
      case ProjectStatus.ACTIVE: return 'success';
      case ProjectStatus.COMPLETED: return 'info';
      case ProjectStatus.ON_HOLD: return 'warning';
      case ProjectStatus.CANCELLED: return 'danger';
      default: return 'secondary';
    }
  }

  updateStatus(projectId: number, status: ProjectStatus): void {
    this.mockDataService.updateProjectStatus(projectId, status);
  }

  createProject(): void {
    this.router.navigate(['/create-project']);
  }

  addEmployee(projectId: number): void {
    this.router.navigate(['/add-employee', projectId]);
  }

  viewEmployees(projectId: number): void {
    this.router.navigate(['/project-employees', projectId]);
  }
}