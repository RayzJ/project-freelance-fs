import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router } from '@angular/router';
import { ButtonModule } from 'primeng/button';
import { CardModule } from 'primeng/card';
import { TagModule } from 'primeng/tag';
import { Employee, Project } from '../../models/project.model';
import { MockDataService } from '../../services/mock-data.service';

@Component({
  selector: 'app-add-employee',
  standalone: true,
  imports: [CommonModule, ButtonModule, CardModule, TagModule],
  template: `
    <div class="p-6 bg-gray-50 min-h-screen">
      <div class="max-w-6xl mx-auto">
        <div class="mb-8">
          <h1 class="text-3xl font-bold text-gray-900">Add Employee to Project</h1>
          <p class="text-gray-600 mt-2" *ngIf="project">{{project.projectTitle}}</p>
        </div>
        
        <div class="mb-6">
          <h2 class="text-xl font-semibold text-gray-900 mb-4">Available Employees</h2>
          <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
            <div *ngFor="let employee of availableEmployees" 
                 class="bg-white rounded-lg shadow-md hover:shadow-lg transition-shadow duration-300">
              <p-card>
                <ng-template pTemplate="header">
                  <div class="p-4 border-b">
                    <h3 class="text-lg font-semibold text-gray-900">
                      {{employee.firstName}} {{employee.lastName}}
                    </h3>
                    <p class="text-sm text-gray-600">{{employee.email}}</p>
                  </div>
                </ng-template>
                
                <div class="space-y-3">
                  <div>
                    <span class="text-sm font-medium text-gray-700">Phone:</span>
                    <span class="text-sm text-gray-600 ml-2">{{employee.phoneNumber}}</span>
                  </div>
                  
                  <div>
                    <span class="text-sm font-medium text-gray-700">Domain:</span>
                    <span class="text-sm text-gray-600 ml-2">{{employee.domain}}</span>
                  </div>
                  
                  <div>
                    <span class="text-sm font-medium text-gray-700">Salary:</span>
                    <span class="text-sm text-gray-600 ml-2">\${{employee.salary | number}}</span>
                  </div>
                  
                  <div>
                    <span class="text-sm font-medium text-gray-700">Skills:</span>
                    <div class="flex flex-wrap gap-1 mt-1">
                      <span *ngFor="let skill of employee.skills" 
                            class="inline-flex items-center px-2 py-1 rounded-full text-xs font-medium"
                            [class]="getSkillMatchClass(skill.name)">
                        {{skill.name}}
                      </span>
                    </div>
                  </div>
                  
                  <div class="flex items-center">
                    <span class="text-sm font-medium text-gray-700">Status:</span>
                    <p-tag [value]="employee.isAvailable ? 'Available' : 'Busy'" 
                           [severity]="employee.isAvailable ? 'success' : 'danger'"
                           class="ml-2">
                    </p-tag>
                  </div>
                  
                  <div class="bg-gray-50 p-3 rounded-md">
                    <div class="text-sm">
                      <span class="font-medium text-gray-700">Skill Match:</span>
                      <span class="ml-2" [class]="getMatchScoreClass(getSkillMatchScore(employee))">
                        {{getSkillMatchScore(employee)}}% match
                      </span>
                    </div>
                  </div>
                </div>
                
                <ng-template pTemplate="footer">
                  <div class="pt-4">
                    <p-button 
                      label="Assign to Project" 
                      icon="pi pi-user-plus"
                      (onClick)="assignEmployee(employee.employeeId)"
                      [disabled]="!employee.isAvailable"
                      styleClass="w-full p-button-sm">
                    </p-button>
                  </div>
                </ng-template>
              </p-card>
            </div>
          </div>
        </div>
        
        <div class="flex justify-start">
          <p-button 
            label="Back to Project" 
            icon="pi pi-arrow-left"
            (onClick)="goBack()"
            styleClass="p-button-outlined">
          </p-button>
        </div>
      </div>
    </div>
  `
})
export class AddEmployeeComponent implements OnInit {
  projectId: number = 0;
  project: Project | undefined;
  availableEmployees: Employee[] = [];

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private mockDataService: MockDataService
  ) {}

  ngOnInit(): void {
    this.route.params.subscribe(params => {
      this.projectId = +params['projectId'];
      this.project = this.mockDataService.getProjectById(this.projectId);
      this.availableEmployees = this.mockDataService.getAvailableEmployees();
    });
  }

  getSkillMatchScore(employee: Employee): number {
    if (!this.project || !this.project.skills.length || !employee.skills.length) {
      return 0;
    }
    
    const projectSkills = this.project.skills.map(s => s.name.toLowerCase());
    const employeeSkills = employee.skills.map(s => s.name.toLowerCase());
    
    const matchingSkills = employeeSkills.filter(skill => 
      projectSkills.includes(skill)
    );
    
    return Math.round((matchingSkills.length / projectSkills.length) * 100);
  }

  getSkillMatchClass(skillName: string): string {
    if (!this.project) return 'bg-gray-100 text-gray-800';
    
    const projectSkillNames = this.project.skills.map(s => s.name.toLowerCase());
    const isMatch = projectSkillNames.includes(skillName.toLowerCase());
    
    return isMatch ? 'bg-green-100 text-green-800' : 'bg-gray-100 text-gray-800';
  }

  getMatchScoreClass(score: number): string {
    if (score >= 80) return 'text-green-600 font-semibold';
    if (score >= 60) return 'text-yellow-600 font-semibold';
    if (score >= 40) return 'text-orange-600 font-semibold';
    return 'text-red-600 font-semibold';
  }

  assignEmployee(employeeId: number): void {
    this.mockDataService.assignEmployeeToProject(this.projectId, employeeId);
    this.availableEmployees = this.mockDataService.getAvailableEmployees();
  }

  goBack(): void {
    this.router.navigate(['/projects']);
  }
}