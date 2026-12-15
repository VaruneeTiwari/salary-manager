import { Routes } from '@angular/router';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'employees' },
  {
    path: 'employees',
    loadComponent: () => import('./employees/employee-list.component').then((m) => m.EmployeeListComponent),
  },
  {
    path: 'insights',
    loadComponent: () => import('./insights/insights.component').then((m) => m.InsightsComponent),
  },
];
