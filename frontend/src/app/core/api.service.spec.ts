import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';

import { ApiService } from './api.service';

describe('ApiService', () => {
  let api: ApiService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
    api = TestBed.inject(ApiService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('omits empty filters from the employee query string', () => {
    api.listEmployees({ search: '', country: 'IN', page: 0, size: 20, sort: 'fullName,asc' }).subscribe();

    const req = http.expectOne((r) => r.url === '/api/employees');
    expect(req.request.params.has('search')).toBeFalse();
    expect(req.request.params.get('country')).toBe('IN');
    expect(req.request.params.get('sort')).toBe('fullName,asc');
    req.flush({ content: [], page: 0, size: 20, totalElements: 0, totalPages: 0 });
  });

  it('requests pay insights grouped and scoped to a country', () => {
    api.payInsights('DEPARTMENT', 'IN').subscribe();

    const req = http.expectOne((r) => r.url === '/api/insights/pay');
    expect(req.request.params.get('groupBy')).toBe('DEPARTMENT');
    expect(req.request.params.get('country')).toBe('IN');
    req.flush({ currency: 'INR', groupBy: 'DEPARTMENT', groups: [] });
  });

  it('does not send a country parameter when none is selected', () => {
    api.payInsights('COUNTRY').subscribe();

    const req = http.expectOne((r) => r.url === '/api/insights/pay');
    expect(req.request.params.has('country')).toBeFalse();
    req.flush({ currency: 'USD', groupBy: 'COUNTRY', groups: [] });
  });

  it('posts a new employee', () => {
    const body = {
      fullName: 'Asha Rao', email: 'asha@acme.com', jobTitle: 'Software Engineer',
      department: 'Engineering', country: 'IN', salary: 1200000, hireDate: '2022-01-15',
    };
    api.createEmployee(body).subscribe();

    const req = http.expectOne('/api/employees');
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual(body);
    req.flush({});
  });
});
