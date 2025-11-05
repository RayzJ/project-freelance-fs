import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { ButtonModule } from 'primeng/button';
import { CardModule } from 'primeng/card';
import { Company } from '../../models/company.model';
import { MockDataService } from '../../services/mock-data.service';

@Component({
  selector: 'app-companies',
  standalone: true,
  imports: [CommonModule, ButtonModule, CardModule],
  template: `
    <div class="p-6 bg-gray-50 min-h-screen">
      <div class="max-w-7xl mx-auto">
        <h1 class="text-3xl font-bold text-gray-900 mb-8">Companies</h1>
        
        <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
          <div *ngFor="let company of companies" 
               class="bg-white rounded-lg shadow-md hover:shadow-lg transition-shadow duration-300">
            <p-card>
              <ng-template pTemplate="header">
                <div class="p-4 border-b">
                  <h3 class="text-xl font-semibold text-gray-900">{{company.name}}</h3>
                  <p class="text-sm text-gray-600">CEO: {{company.ceoName}}</p>
                </div>
              </ng-template>
              
              <div class="space-y-3">
                <div>
                  <span class="text-sm font-medium text-gray-700">Contact:</span>
                  <span class="text-sm text-gray-600 ml-2">{{company.pointOfContact}}</span>
                </div>
                
                <div>
                  <span class="text-sm font-medium text-gray-700">Budget:</span>
                  <span class="text-sm text-gray-600 ml-2">{{company.currency}} {{company.budget | number}}</span>
                </div>
                
                <div>
                  <span class="text-sm font-medium text-gray-700">Monthly Budget:</span>
                  <span class="text-sm text-gray-600 ml-2">{{company.currency}} {{company.monthlyBudget | number}}</span>
                </div>
                
                <div>
                  <span class="text-sm font-medium text-gray-700">Growth:</span>
                  <span class="text-sm text-green-600 ml-2">+{{company.momGrowthPercent}}%</span>
                </div>
                
                <p class="text-sm text-gray-600">{{company.aboutCompany}}</p>
              </div>
              
              <ng-template pTemplate="footer">
                <div class="flex justify-between items-center pt-4">
                  <span class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium"
                        [class]="company.isActive ? 'bg-green-100 text-green-800' : 'bg-red-100 text-red-800'">
                    {{company.isActive ? 'Active' : 'Inactive'}}
                  </span>
                  <p-button 
                    label="View Projects" 
                    icon="pi pi-eye"
                    (onClick)="viewProjects(company.id)"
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
export class CompaniesComponent implements OnInit {
  companies: Company[] = [];

  constructor(
    private mockDataService: MockDataService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.companies = this.mockDataService.getCompanies();
  }

  viewProjects(companyId: number): void {
    this.router.navigate(['/projects', companyId]);
  }
}