import { Component, DestroyRef, OnInit, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { CurrencyPipe, DatePipe } from '@angular/common';
import { FormControl, FormGroup, ReactiveFormsModule } from '@angular/forms';
import { debounceTime } from 'rxjs';
import { MatButtonModule } from '@angular/material/button';
import { MatDialog, MatDialogModule } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatSelectModule } from '@angular/material/select';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { MatSortModule, Sort } from '@angular/material/sort';
import { MatTableModule } from '@angular/material/table';

import { ApiService } from '../core/api.service';
import { Employee, Metadata, PageResponse } from '../core/models';
import { EmployeeFormDialogComponent } from './employee-form-dialog.component';

@Component({
  selector: 'app-employee-list',
  standalone: true,
  imports: [
    ReactiveFormsModule, CurrencyPipe, DatePipe, MatTableModule, MatPaginatorModule, MatSortModule,
    MatFormFieldModule, MatInputModule, MatSelectModule, MatButtonModule, MatIconModule,
    MatDialogModule, MatSnackBarModule, MatProgressBarModule,
  ],
  template: `
    <div class="header">
      <h1>Employees</h1>
      <button mat-flat-button color="primary" (click)="openForm(null)">
        <mat-icon>add</mat-icon> Add employee
      </button>
    </div>

    <form [formGroup]="filters" class="filters">
      <mat-form-field appearance="outline" class="search">
        <mat-label>Search name or email</mat-label>
        <input matInput formControlName="search" />
      </mat-form-field>
      <mat-form-field appearance="outline">
        <mat-label>Country</mat-label>
        <mat-select formControlName="country">
          <mat-option value="">All countries</mat-option>
          @for (c of meta()?.countries ?? []; track c.code) { <mat-option [value]="c.code">{{ c.name }}</mat-option> }
        </mat-select>
      </mat-form-field>
      <mat-form-field appearance="outline">
        <mat-label>Department</mat-label>
        <mat-select formControlName="department">
          <mat-option value="">All departments</mat-option>
          @for (d of meta()?.departments ?? []; track d) { <mat-option [value]="d">{{ d }}</mat-option> }
        </mat-select>
      </mat-form-field>
      <mat-form-field appearance="outline">
        <mat-label>Job title</mat-label>
        <mat-select formControlName="jobTitle">
          <mat-option value="">All job titles</mat-option>
          @for (t of meta()?.jobTitles ?? []; track t) { <mat-option [value]="t">{{ t }}</mat-option> }
        </mat-select>
      </mat-form-field>
      <button mat-button type="button" (click)="clearFilters()">Clear filters</button>
    </form>

    @if (loading()) { <mat-progress-bar mode="indeterminate" /> }

    <div class="table-wrap">
      <table mat-table [dataSource]="rows()" matSort matSortActive="fullName" matSortDirection="asc"
             matSortDisableClear (matSortChange)="onSort($event)">
        <ng-container matColumnDef="fullName">
          <th mat-header-cell *matHeaderCellDef mat-sort-header>Name</th>
          <td mat-cell *matCellDef="let e">{{ e.fullName }}<div class="sub">{{ e.email }}</div></td>
        </ng-container>
        <ng-container matColumnDef="jobTitle">
          <th mat-header-cell *matHeaderCellDef mat-sort-header>Job title</th>
          <td mat-cell *matCellDef="let e">{{ e.jobTitle }}</td>
        </ng-container>
        <ng-container matColumnDef="department">
          <th mat-header-cell *matHeaderCellDef mat-sort-header>Department</th>
          <td mat-cell *matCellDef="let e">{{ e.department }}</td>
        </ng-container>
        <ng-container matColumnDef="country">
          <th mat-header-cell *matHeaderCellDef mat-sort-header>Country</th>
          <td mat-cell *matCellDef="let e">{{ e.country }}</td>
        </ng-container>
        <ng-container matColumnDef="salary">
          <th mat-header-cell *matHeaderCellDef mat-sort-header class="num">Salary (local)</th>
          <td mat-cell *matCellDef="let e" class="num">{{ e.salary | currency: e.currency : 'symbol' : '1.0-0' }}</td>
        </ng-container>
        <ng-container matColumnDef="salaryUsd">
          <th mat-header-cell *matHeaderCellDef class="num">In USD</th>
          <td mat-cell *matCellDef="let e" class="num">{{ e.salaryUsd | currency: 'USD' : 'symbol' : '1.0-0' }}</td>
        </ng-container>
        <ng-container matColumnDef="hireDate">
          <th mat-header-cell *matHeaderCellDef mat-sort-header>Hired</th>
          <td mat-cell *matCellDef="let e">{{ e.hireDate | date: 'mediumDate' }}</td>
        </ng-container>
        <ng-container matColumnDef="actions">
          <th mat-header-cell *matHeaderCellDef></th>
          <td mat-cell *matCellDef="let e" class="actions">
            <button mat-icon-button aria-label="Edit employee" (click)="openForm(e)"><mat-icon>edit</mat-icon></button>
            <button mat-icon-button aria-label="Delete employee" (click)="remove(e)"><mat-icon>delete</mat-icon></button>
          </td>
        </ng-container>

        <tr mat-header-row *matHeaderRowDef="columns; sticky: true"></tr>
        <tr mat-row *matRowDef="let row; columns: columns"></tr>
        <tr class="mat-row" *matNoDataRow>
          <td class="empty" [attr.colspan]="columns.length">
            {{ loading() ? 'Loading employees…' : 'No employees match these filters. Clear a filter or add an employee.' }}
          </td>
        </tr>
      </table>
    </div>

    <mat-paginator [length]="data()?.totalElements ?? 0" [pageIndex]="pageIndex" [pageSize]="pageSize"
                   [pageSizeOptions]="[10, 20, 50, 100]" showFirstLastButtons (page)="onPage($event)" />
  `,
  styles: [
    `
      .header { display: flex; align-items: center; justify-content: space-between; }
      .filters { display: flex; flex-wrap: wrap; gap: 12px; align-items: center; }
      .search { min-width: 260px; flex: 1; }
      .table-wrap { overflow: auto; max-height: 62vh; }
      table { width: 100%; }
      .num { text-align: right; }
      .sub { font-size: 12px; color: #5f6368; }
      .actions { white-space: nowrap; text-align: right; }
      .empty { padding: 32px; text-align: center; color: #5f6368; }
    `,
  ],
})
export class EmployeeListComponent implements OnInit {
  private readonly api = inject(ApiService);
  private readonly dialog = inject(MatDialog);
  private readonly snackBar = inject(MatSnackBar);
  private readonly destroyRef = inject(DestroyRef);

  protected readonly columns = ['fullName', 'jobTitle', 'department', 'country', 'salary', 'salaryUsd', 'hireDate', 'actions'];
  protected readonly filters = new FormGroup({
    search: new FormControl('', { nonNullable: true }),
    country: new FormControl('', { nonNullable: true }),
    department: new FormControl('', { nonNullable: true }),
    jobTitle: new FormControl('', { nonNullable: true }),
  });

  protected readonly data = signal<PageResponse<Employee> | null>(null);
  protected readonly meta = signal<Metadata | null>(null);
  protected readonly loading = signal(false);

  protected pageIndex = 0;
  protected pageSize = 20;
  private sort: Sort = { active: 'fullName', direction: 'asc' };

  protected rows(): Employee[] {
    return this.data()?.content ?? [];
  }

  ngOnInit(): void {
    this.loadMetadata();
    this.filters.valueChanges
      .pipe(debounceTime(300), takeUntilDestroyed(this.destroyRef))
      .subscribe(() => {
        this.pageIndex = 0;
        this.load();
      });
    this.load();
  }

  protected onSort(sort: Sort): void {
    this.sort = sort;
    this.pageIndex = 0;
    this.load();
  }

  protected onPage(event: PageEvent): void {
    this.pageIndex = event.pageIndex;
    this.pageSize = event.pageSize;
    this.load();
  }

  protected clearFilters(): void {
    this.filters.reset({ search: '', country: '', department: '', jobTitle: '' });
  }

  protected openForm(employee: Employee | null): void {
    const metadata = this.meta();
    if (!metadata) {
      return;
    }
    this.dialog
      .open(EmployeeFormDialogComponent, { data: { employee, metadata }, autoFocus: 'first-tabbable' })
      .afterClosed()
      .subscribe((saved) => {
        if (saved) {
          this.snackBar.open(employee ? 'Changes saved' : 'Employee added', 'Dismiss', { duration: 3000 });
          this.loadMetadata();
          this.load();
        }
      });
  }

  protected remove(employee: Employee): void {
    if (!window.confirm(`Delete ${employee.fullName}? This cannot be undone.`)) {
      return;
    }
    this.api.deleteEmployee(employee.id).subscribe({
      next: () => {
        this.snackBar.open('Employee deleted', 'Dismiss', { duration: 3000 });
        this.load();
      },
      error: () => this.snackBar.open('Could not delete the employee', 'Dismiss', { duration: 4000 }),
    });
  }

  private loadMetadata(): void {
    this.api.metadata().subscribe((m) => this.meta.set(m));
  }

  private load(): void {
    this.loading.set(true);
    const f = this.filters.getRawValue();
    this.api
      .listEmployees({
        ...f,
        page: this.pageIndex,
        size: this.pageSize,
        sort: `${this.sort.active},${this.sort.direction || 'asc'}`,
      })
      .subscribe({
        next: (page) => {
          this.data.set(page);
          this.loading.set(false);
        },
        error: () => {
          this.loading.set(false);
          this.snackBar.open('Could not load employees. Check your connection and retry.', 'Dismiss', { duration: 5000 });
        },
      });
  }
}
