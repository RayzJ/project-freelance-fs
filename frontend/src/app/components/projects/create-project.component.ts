import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { ButtonModule } from 'primeng/button';
import { InputTextModule } from 'primeng/inputtext';
import { TextareaModule  } from 'primeng/textarea';
import { InputNumberModule } from 'primeng/inputnumber';
import { DropdownModule } from 'primeng/dropdown';
import { MultiSelectModule } from 'primeng/multiselect';
import { CalendarModule } from 'primeng/calendar';
import { CardModule } from 'primeng/card';
import { Company } from '../../models/company.model';
import { Skill, ProjectStatus } from '../../models/project.model';
import { MockDataService } from '../../services/mock-data.service';

@Component({
  selector: 'app-create-project',
  standalone: true,
  imports: [
    CommonModule, ReactiveFormsModule, ButtonModule, InputTextModule, 
    TextareaModule , InputNumberModule, DropdownModule, MultiSelectModule, 
    CalendarModule, CardModule
  ],
  template: `
    <div class="p-6 bg-gray-50 min-h-screen">
      <div class="max-w-4xl mx-auto">
        <h1 class="text-3xl font-bold text-gray-900 mb-8">Create New Project</h1>
        
        <p-card>
          <form [formGroup]="projectForm" (ngSubmit)="onSubmit()" class="space-y-6">
            <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
              <div>
                <label class="block text-sm font-medium text-gray-700 mb-2">Project Title *</label>
                <input pInputText 
                       formControlName="projectTitle" 
                       placeholder="Enter project title"
                       class="w-full" />
              </div>
              
              <div>
                <label class="block text-sm font-medium text-gray-700 mb-2">Client Company *</label>
                <p-dropdown [options]="companies" 
                           formControlName="clientCompanyId"
                           optionLabel="name" 
                           optionValue="id"
                           placeholder="Select client company"
                           class="w-full">
                </p-dropdown>
              </div>
              
              <div>
                <label class="block text-sm font-medium text-gray-700 mb-2">Vendor Company *</label>
                <p-dropdown [options]="companies" 
                           formControlName="vendorCompanyId"
                           optionLabel="name" 
                           optionValue="id"
                           placeholder="Select vendor company"
                           class="w-full">
                </p-dropdown>
              </div>
              
              <div>
                <label class="block text-sm font-medium text-gray-700 mb-2">Project Budget *</label>
                <p-inputNumber formControlName="projectBudget" 
                              mode="currency" 
                              currency="USD"
                              placeholder="Enter budget"
                              class="w-full">
                </p-inputNumber>
              </div>
              
              <div>
                <label class="block text-sm font-medium text-gray-700 mb-2">Duration (months) *</label>
                <p-inputNumber formControlName="projectDuration" 
                              placeholder="Enter duration"
                              class="w-full">
                </p-inputNumber>
              </div>
              
              <div>
                <label class="block text-sm font-medium text-gray-700 mb-2">Required Members *</label>
                <p-inputNumber formControlName="requiredMembers" 
                              placeholder="Enter required members"
                              class="w-full">
                </p-inputNumber>
              </div>
              
              <div>
                <label class="block text-sm font-medium text-gray-700 mb-2">Start Date *</label>
                <p-calendar formControlName="projectStartDate" 
                           placeholder="Select start date"
                           class="w-full">
                </p-calendar>
              </div>
              
              <div>
                <label class="block text-sm font-medium text-gray-700 mb-2">End Date *</label>
                <p-calendar formControlName="projectEndDate" 
                           placeholder="Select end date"
                           class="w-full">
                </p-calendar>
              </div>
            </div>
            
            <div>
              <label class="block text-sm font-medium text-gray-700 mb-2">Project Description *</label>
              <textarea pInputTextarea 
                       formControlName="projectDescription" 
                       rows="4"
                       placeholder="Enter project description"
                       class="w-full">
              </textarea>
            </div>
            
            <div>
              <label class="block text-sm font-medium text-gray-700 mb-2">Required Skills *</label>
              <p-multiSelect [options]="skills" 
                            formControlName="skills"
                            optionLabel="name" 
                            optionValue="id"
                            placeholder="Select required skills"
                            class="w-full">
              </p-multiSelect>
            </div>
            
            <div class="flex justify-end space-x-4 pt-6">
              <p-button label="Cancel" 
                       (onClick)="cancel()" 
                       styleClass="p-button-outlined">
              </p-button>
              <p-button label="Create Project" 
                       type="submit"
                       [disabled]="projectForm.invalid"
                       styleClass="p-button-success">
              </p-button>
            </div>
          </form>
        </p-card>
      </div>
    </div>
  `
})
export class CreateProjectComponent implements OnInit {
  projectForm: FormGroup;
  companies: Company[] = [];
  skills: Skill[] = [];

  constructor(
    private fb: FormBuilder,
    private mockDataService: MockDataService,
    private router: Router
  ) {
    this.projectForm = this.fb.group({
      projectTitle: ['', Validators.required],
      projectDescription: ['', Validators.required],
      clientCompanyId: ['', Validators.required],
      vendorCompanyId: ['', Validators.required],
      projectBudget: ['', Validators.required],
      projectDuration: ['', Validators.required],
      requiredMembers: ['', Validators.required],
      projectStartDate: ['', Validators.required],
      projectEndDate: ['', Validators.required],
      skills: [[], Validators.required]
    });
  }

  ngOnInit(): void {
    this.companies = this.mockDataService.getCompanies();
    this.skills = this.mockDataService.getSkills();
  }

  onSubmit(): void {
    if (this.projectForm.valid) {
      const formValue = this.projectForm.value;
      const selectedSkills = this.skills.filter(skill => 
        formValue.skills.includes(skill.id)
      );
      
      const newProject = {
        ...formValue,
        projectDomain: [1], // Mock domain
        projectStatus: ProjectStatus.DRAFT,
        projectEmployees: [],
        skills: selectedSkills,
        projectStartDate: this.formatDate(formValue.projectStartDate),
        projectEndDate: this.formatDate(formValue.projectEndDate)
      };

      this.mockDataService.createProject(newProject);
      this.router.navigate(['/projects']);
    }
  }

  private formatDate(date: Date): string {
    return date.toISOString().split('T')[0];
  }

  cancel(): void {
    this.router.navigate(['/projects']);
  }
}