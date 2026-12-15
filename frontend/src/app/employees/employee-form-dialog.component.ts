import { Component, inject, signal } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';

import { ApiService } from '../core/api.service';
import { Employee, EmployeeRequest, Metadata } from '../core/models';

export interface EmployeeDialogData {
  employee: Employee | null;
  metadata: Metadata;
}

@Component({
  selector: 'app-employee-form-dialog',
  standalone: true,
  imports: [ReactiveFormsModule, MatDialogModule, MatButtonModule, MatFormFieldModule, MatInputModule, MatSelectModule],
  template: `
    <h2 mat-dialog-title>{{ data.employee ? 'Edit employee' : 'Add employee' }}</h2>
    <mat-dialog-content>
      <form [formGroup]="form" class="form">
        <mat-form-field appearance="outline">
          <mat-label>Full name</mat-label>
          <input matInput formControlName="fullName" />
          @if (form.controls.fullName.hasError('required')) { <mat-error>Name is required</mat-error> }
        </mat-form-field>

        <mat-form-field appearance="outline">
          <mat-label>Email</mat-label>
          <input matInput type="email" formControlName="email" />
          @if (form.controls.email.invalid) { <mat-error>Enter a valid email</mat-error> }
        </mat-form-field>

        <mat-form-field appearance="outline">
          <mat-label>Job title</mat-label>
          <input matInput formControlName="jobTitle" list="job-titles" />
          <datalist id="job-titles">
            @for (t of data.metadata.jobTitles; track t) { <option [value]="t"></option> }
          </datalist>
          @if (form.controls.jobTitle.invalid) { <mat-error>Job title is required</mat-error> }
        </mat-form-field>

        <mat-form-field appearance="outline">
          <mat-label>Department</mat-label>
          <input matInput formControlName="department" list="departments" />
          <datalist id="departments">
            @for (d of data.metadata.departments; track d) { <option [value]="d"></option> }
          </datalist>
          @if (form.controls.department.invalid) { <mat-error>Department is required</mat-error> }
        </mat-form-field>

        <mat-form-field appearance="outline">
          <mat-label>Country</mat-label>
          <mat-select formControlName="country">
            @for (c of data.metadata.countries; track c.code) {
              <mat-option [value]="c.code">{{ c.name }} ({{ c.currency }})</mat-option>
            }
          </mat-select>
          @if (form.controls.country.invalid) { <mat-error>Select a country</mat-error> }
        </mat-form-field>

        <mat-form-field appearance="outline">
          <mat-label>Annual salary {{ currency() ? '(' + currency() + ')' : '' }}</mat-label>
          <input matInput type="number" min="1" formControlName="salary" />
          @if (form.controls.salary.invalid) { <mat-error>Salary must be greater than 0</mat-error> }
        </mat-form-field>

        <mat-form-field appearance="outline">
          <mat-label>Hire date</mat-label>
          <input matInput type="date" formControlName="hireDate" />
          @if (form.controls.hireDate.invalid) { <mat-error>Hire date is required</mat-error> }
        </mat-form-field>

        @if (serverError()) { <p class="error" role="alert">{{ serverError() }}</p> }
      </form>
    </mat-dialog-content>
    <mat-dialog-actions align="end">
      <button mat-button mat-dialog-close>Cancel</button>
      <button mat-flat-button color="primary" (click)="save()" [disabled]="form.invalid || saving()">
        {{ data.employee ? 'Save changes' : 'Add employee' }}
      </button>
    </mat-dialog-actions>
  `,
  styles: [
    `
      .form { display: grid; grid-template-columns: 1fr 1fr; gap: 0 16px; min-width: min(560px, 80vw); padding-top: 8px; }
      .error { grid-column: 1 / -1; color: #b3261e; margin: 0; }
      @media (max-width: 640px) { .form { grid-template-columns: 1fr; } }
    `,
  ],
})
export class EmployeeFormDialogComponent {
  protected readonly data = inject<EmployeeDialogData>(MAT_DIALOG_DATA);
  private readonly dialogRef = inject(MatDialogRef<EmployeeFormDialogComponent, boolean>);
  private readonly api = inject(ApiService);

  protected readonly saving = signal(false);
  protected readonly serverError = signal<string | null>(null);

  protected readonly form = new FormGroup({
    fullName: new FormControl('', { nonNullable: true, validators: [Validators.required, Validators.maxLength(120)] }),
    email: new FormControl('', { nonNullable: true, validators: [Validators.required, Validators.email] }),
    jobTitle: new FormControl('', { nonNullable: true, validators: [Validators.required, Validators.maxLength(80)] }),
    department: new FormControl('', { nonNullable: true, validators: [Validators.required, Validators.maxLength(60)] }),
    country: new FormControl('', { nonNullable: true, validators: [Validators.required] }),
    salary: new FormControl<number | null>(null, { validators: [Validators.required, Validators.min(0.01)] }),
    hireDate: new FormControl('', { nonNullable: true, validators: [Validators.required] }),
  });

  constructor() {
    const e = this.data.employee;
    if (e) {
      this.form.patchValue({ ...e });
    }
  }

  protected currency(): string {
    return this.data.metadata.countries.find((c) => c.code === this.form.controls.country.value)?.currency ?? '';
  }

  protected save(): void {
    if (this.form.invalid) {
      return;
    }
    this.saving.set(true);
    this.serverError.set(null);
    const request = this.form.getRawValue() as unknown as EmployeeRequest;
    const call = this.data.employee
      ? this.api.updateEmployee(this.data.employee.id, request)
      : this.api.createEmployee(request);

    call.subscribe({
      next: () => this.dialogRef.close(true),
      error: (err: HttpErrorResponse) => {
        this.saving.set(false);
        this.serverError.set(err.error?.detail ?? 'Could not save the employee. Please try again.');
      },
    });
  }
}
