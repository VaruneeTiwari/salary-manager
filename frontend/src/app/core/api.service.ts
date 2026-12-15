import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import {
  Employee,
  EmployeeQuery,
  EmployeeRequest,
  GroupBy,
  Metadata,
  OrgSummary,
  PageResponse,
  PayInsight,
} from './models';

@Injectable({ providedIn: 'root' })
export class ApiService {
  private readonly http = inject(HttpClient);

  listEmployees(query: EmployeeQuery): Observable<PageResponse<Employee>> {
    let params = new HttpParams();
    for (const [key, value] of Object.entries(query)) {
      if (value !== undefined && value !== null && value !== '') {
        params = params.set(key, String(value));   // empty filters are omitted from the query string
      }
    }
    return this.http.get<PageResponse<Employee>>('/api/employees', { params });
  }

  createEmployee(request: EmployeeRequest): Observable<Employee> {
    return this.http.post<Employee>('/api/employees', request);
  }

  updateEmployee(id: number, request: EmployeeRequest): Observable<Employee> {
    return this.http.put<Employee>(`/api/employees/${id}`, request);
  }

  deleteEmployee(id: number): Observable<void> {
    return this.http.delete<void>(`/api/employees/${id}`);
  }

  metadata(): Observable<Metadata> {
    return this.http.get<Metadata>('/api/metadata');
  }

  summary(): Observable<OrgSummary> {
    return this.http.get<OrgSummary>('/api/insights/summary');
  }

  payInsights(groupBy: GroupBy, country?: string): Observable<PayInsight> {
    let params = new HttpParams().set('groupBy', groupBy);
    if (country) {
      params = params.set('country', country);
    }
    return this.http.get<PayInsight>('/api/insights/pay', { params });
  }
}
