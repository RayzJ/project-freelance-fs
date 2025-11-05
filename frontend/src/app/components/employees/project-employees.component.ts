import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { ButtonModule } from 'primeng/button';
import { CardModule } from 'primeng/card';
import { DropdownModule } from 'primeng/dropdown';
import { TagModule } from 'primeng/tag';
import { Project, ProjectEmployee, ProjectEmployeeStatus } from '../../models/project.model';
import { MockDataService } from '../../services/mock-data.service';

@Component({
  selector: 'app-project-employees',
  standalone: true,
  imports: [CommonModule, FormsModule, ButtonModule, CardModule, DropdownModule, TagModule],
  template: `
    <div class="p-6 bg-gray-50 min-h-screen">
      <div class="max-w-6xl mx-auto">
        <div class="mb-8">
          <h1 class="text-3xl font-bold text-gray-900">Project Employees</h1>
          <p class="text-gray-600 mt-2" *ngIf="project">{{project.projectTitle}}</p>
        </div>
        
        <div class="mb-6" *ngIf="project">
          <div class="bg-white rounded-lg shadow-md p-6">
            <h2 class="text-xl font-semibold text-gray-900 mb-4">Project Summary</h2>
            <div class="grid grid-cols-1 md:grid-cols-4 gap-4">
              <div class="text-center">
                <div class="text-2xl font-bold text-blue-600">{{project.requiredMembers}}</div>
                <div class="text-sm text-gray-600">Required</div>
              </div>
              <div class="text-center">
                <div class="text-2xl font-bold text-green-600">{{project.projectEmployees.length}}</div>
                <div class="text-sm text-gray-600">Assigned</div>
              </div>
              <div class="text-center">
                <div class="text-2xl font-bold text-yellow-600">{{getWorkingCount()}}</div>
                <div class="text-sm text-gray-600">Working</div>
              </div>
              <div class="text-center">
                <div class="text-2xl font-bold text-red-600">{{project.requiredMembers - project.projectEmployees.length}}</div>
                <div class="text-sm text-gray-600">Remaining</div>
              </div>
            </div>
          </div>
        </div>
        
        <div class="mb-6" *ngIf="project && project.projectEmployees.length > 0">
          <h2 class="text-xl font-semibold text-gray-900 mb-4">Assigned Employees</h2>
          <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
            <div *ngFor="let projectEmployee of project?.projectEmployees" 
                 class="bg-white rounded-lg shadow-md hover:shadow-lg transition-shadow duration-300">
              <p-card>
                <ng-template pTemplate="header">
                  <div class="p-4 border-b">
                    <h3 class="text-lg font-semibold text-gray-900">
                      {{projectEmployee.employeeDetails?.firstName}} {{projectEmployee.employeeDetails?.lastName}}
                    </h3>
                    <p class="text-sm text-gray-600">{{projectEmployee.employeeDetails?.email}}</p>
                  </div>
                </ng-template>
                
                <div class="space-y-3">
                  <div>
                    <span class="text-sm font-medium text-gray-700">Phone:</span>
                    <span class="text-sm text-gray-600 ml-2">{{projectEmployee.employeeDetails?.phoneNumber}}</span>
                  </div>
                  
                  <div>
                    <span class="text-sm font-medium text-gray-700">Domain:</span>
                    <span class="text-sm text-gray-600 ml-2">{{projectEmployee.employeeDetails?.domain}}</span>
                  </div>
                  
                  <div>
                    <span class="text-sm font-medium text-gray-700">Salary:</span>
                    <span class="text-sm text-gray-600 ml-2">\${{projectEmployee.employeeDetails?.salary | number}}</span>
                  </div>
                  
                  <div>
                    <span class="text-sm font-medium text-gray-700">Skills:</span>
                    <div class="flex flex-wrap gap-1 mt-1">
                      <span *ngFor="let skill of projectEmployee.employeeDetails?.skills" 
                            class="inline-flex items-center px-2 py-1 rounded-full text-xs font-medium bg-blue-100 text-blue-800">
                        {{skill.name}}
                      </span>
                    </div>
                  </div>
                  
                  <div>
                    <span class="text-sm font-medium text-gray-700">Status:</span>
                    <div class="flex items-center mt-1">
                      <p-tag [value]="projectEmployee.status" 
                             [severity]="getStatusSeverity(projectEmployee.status)"
                             class="mr-2">
                      </p-tag>
                      <p-dropdown [options]="statusOptions" 
                                 [(ngModel)]="projectEmployee.status"
                                 (onChange)="updateEmployeeStatus(projectEmployee.employeeId, $event.value)"
                                 optionLabel="label" 
                                 optionValue="value"
                                 styleClass="w-32">
                      </p-dropdown>
                    </div>
                  </div>
                  
                  <div *ngIf="projectEmployee.workedStartDate">
                    <span class="text-sm font-medium text-gray-700">Start Date:</span>
                    <span class="text-sm text-gray-600 ml-2">{{projectEmployee.workedStartDate | date}}</span>
                  </div>
                  
                  <div *ngIf="projectEmployee.workedEndDate">
                    <span class="text-sm font-medium text-gray-700">End Date:</span>
                    <span class="text-sm text-gray-600 ml-2">{{projectEmployee.workedEndDate | date}}</span>
                  </div>
                  
                  <div *ngIf="projectEmployee.workingDays">
                    <span class="text-sm font-medium text-gray-700">Working Days:</span>
                    <span class="text-sm text-gray-600 ml-2">{{projectEmployee.workingDays}} days</span>
                  </div>
                </div>
              </p-card>
            </div>
          </div>
        </div>
        
        <div class="bg-white rounded-lg shadow-md p-6" *ngIf="!project || !project.projectEmployees.length">
          <div class="text-center py-8">
            <div class="text-gray-400 text-6xl mb-4">
              <i class="pi pi-users"></i>
            </div>
            <h3 class="text-lg font-medium text-gray-900 mb-2">No employees assigned</h3>
            <p class="text-gray-600 mb-4">Start by adding employees to this project.</p>
            <p-button 
              label="Add Employee" 
              icon="pi pi-user-plus"
              (onClick)="addEmployee()"
              styleClass="p-button-success">
            </p-button>
          </div>
        </div>
        
        <div class="flex justify-between items-center mt-8">
          <p-button 
            label="Back to Projects" 
            icon="pi pi-arrow-left"
            (onClick)="goBack()"
            styleClass="p-button-outlined">
          </p-button>
          
          <p-button 
            label="Add More Employees" 
            icon="pi pi-user-plus"
            (onClick)="addEmployee()"
            styleClass="p-button-success"
            *ngIf="project && project.projectEmployees.length">
          </p-button>
        </div>
      </div>
    </div>
  `
})
export class ProjectEmployeesComponent implements OnInit {
  projectId: number = 0;
  project: Project | undefined;

  statusOptions = [
    { label: 'Interviewing', value: ProjectEmployeeStatus.INTERVIEWING },
    { label: 'Selected', value: ProjectEmployeeStatus.SELECTED },
    { label: 'Working', value: ProjectEmployeeStatus.WORKING },
    { label: 'Terminated', value: ProjectEmployeeStatus.TERMINATED }
  ];

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private mockDataService: MockDataService
  ) {}

  ngOnInit(): void {
    this.route.params.subscribe(params => {
      this.projectId = +params['projectId'];
      this.loadProject();
    });
  }

  loadProject(): void {
    this.project = this.mockDataService.getProjectById(this.projectId);
  }

  getWorkingCount(): number {
    if (!this.project) return 0;
    return this.project.projectEmployees.filter(pe => 
      pe.status === ProjectEmployeeStatus.WORKING
    ).length;
  }

  getStatusSeverity(status: ProjectEmployeeStatus): string {
    switch (status) {
      case ProjectEmployeeStatus.WORKING: return 'success';
      case ProjectEmployeeStatus.SELECTED: return 'info';
      case ProjectEmployeeStatus.INTERVIEWING: return 'warning';
      case ProjectEmployeeStatus.TERMINATED: return 'danger';
      default: return 'secondary';
    }
  }

  updateEmployeeStatus(employeeId: number, status: ProjectEmployeeStatus): void {
    this.mockDataService.updateEmployeeStatus(this.projectId, employeeId, status);
    this.loadProject();
  }

  addEmployee(): void {
    this.router.navigate(['/add-employee', this.projectId]);
  }

  goBack(): void {
    this.router.navigate(['/projects']);
  }
}