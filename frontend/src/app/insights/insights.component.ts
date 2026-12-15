import { Component, OnInit, inject, signal } from '@angular/core';
import { CurrencyPipe, DecimalPipe } from '@angular/common';
import { MatButtonToggleModule } from '@angular/material/button-toggle';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatSelectModule } from '@angular/material/select';
import { MatTableModule } from '@angular/material/table';

import { ApiService } from '../core/api.service';
import { CountryInfo, GroupBy, GroupStats, OrgSummary, PayInsight } from '../core/models';

@Component({
  selector: 'app-insights',
  standalone: true,
  imports: [
    CurrencyPipe, DecimalPipe, MatCardModule, MatTableModule, MatButtonToggleModule,
    MatFormFieldModule, MatSelectModule, MatProgressBarModule,
  ],
  template: `
    <h1>Pay insights</h1>

    @if (summary(); as s) {
      <section class="cards" aria-label="Organisation summary">
        <mat-card appearance="outlined"><mat-card-content>
          <div class="value">{{ s.headcount | number }}</div><div class="label">Employees in {{ s.countries }} countries</div>
        </mat-card-content></mat-card>
        <mat-card appearance="outlined"><mat-card-content>
          <div class="value">{{ s.totalPayrollUsd | currency: 'USD' : 'symbol' : '1.0-0' }}</div><div class="label">Total annual payroll (USD)</div>
        </mat-card-content></mat-card>
        <mat-card appearance="outlined"><mat-card-content>
          <div class="value">{{ s.averageSalaryUsd | currency: 'USD' : 'symbol' : '1.0-0' }}</div><div class="label">Average salary (USD)</div>
        </mat-card-content></mat-card>
        <mat-card appearance="outlined"><mat-card-content>
          <div class="value">{{ s.medianSalaryUsd | currency: 'USD' : 'symbol' : '1.0-0' }}</div><div class="label">Median salary (USD)</div>
        </mat-card-content></mat-card>
      </section>
    }

    <div class="controls">
      <mat-button-toggle-group [value]="groupBy()" (change)="setGroupBy($event.value)" aria-label="Group by">
        <mat-button-toggle value="COUNTRY">By country</mat-button-toggle>
        <mat-button-toggle value="DEPARTMENT">By department</mat-button-toggle>
        <mat-button-toggle value="JOB_TITLE">By job title</mat-button-toggle>
      </mat-button-toggle-group>

      <mat-form-field appearance="outline">
        <mat-label>Scope</mat-label>
        <mat-select [value]="country()" (selectionChange)="setCountry($event.value)">
          <mat-option value="">All countries (compared in USD)</mat-option>
          @for (c of countries(); track c.code) { <mat-option [value]="c.code">{{ c.name }} (in {{ c.currency }})</mat-option> }
        </mat-select>
      </mat-form-field>
    </div>

    @if (loading()) { <mat-progress-bar mode="indeterminate" /> }

    @if (insight(); as i) {
      <p class="note">All amounts in {{ i.currency }}. Sorted by average salary, highest first.</p>
      <div class="table-wrap">
        <table mat-table [dataSource]="i.groups">
          <ng-container matColumnDef="key">
            <th mat-header-cell *matHeaderCellDef>{{ groupLabel() }}</th>
            <td mat-cell *matCellDef="let g">{{ g.key }}</td>
          </ng-container>
          <ng-container matColumnDef="headcount">
            <th mat-header-cell *matHeaderCellDef class="num">Employees</th>
            <td mat-cell *matCellDef="let g" class="num">{{ g.headcount | number }}</td>
          </ng-container>
          <ng-container matColumnDef="min">
            <th mat-header-cell *matHeaderCellDef class="num">Min</th>
            <td mat-cell *matCellDef="let g" class="num">{{ g.min | currency: i.currency : 'symbol' : '1.0-0' }}</td>
          </ng-container>
          <ng-container matColumnDef="median">
            <th mat-header-cell *matHeaderCellDef class="num">Median</th>
            <td mat-cell *matCellDef="let g" class="num">{{ g.median | currency: i.currency : 'symbol' : '1.0-0' }}</td>
          </ng-container>
          <ng-container matColumnDef="average">
            <th mat-header-cell *matHeaderCellDef>Average</th>
            <td mat-cell *matCellDef="let g" class="avg">
              <div class="bar" [style.width.%]="barWidth(g)"></div>
              <span>{{ g.average | currency: i.currency : 'symbol' : '1.0-0' }}</span>
            </td>
          </ng-container>
          <ng-container matColumnDef="max">
            <th mat-header-cell *matHeaderCellDef class="num">Max</th>
            <td mat-cell *matCellDef="let g" class="num">{{ g.max | currency: i.currency : 'symbol' : '1.0-0' }}</td>
          </ng-container>
          <tr mat-header-row *matHeaderRowDef="columns"></tr>
          <tr mat-row *matRowDef="let row; columns: columns"></tr>
        </table>
      </div>
    }
  `,
  styles: [
    `
      .cards { display: grid; grid-template-columns: repeat(auto-fit, minmax(210px, 1fr)); gap: 16px; margin-bottom: 24px; }
      .value { font-size: 28px; font-weight: 500; }
      .label { color: #5f6368; font-size: 13px; margin-top: 4px; }
      .controls { display: flex; flex-wrap: wrap; gap: 16px; align-items: center; margin-bottom: 8px; }
      .note { color: #5f6368; margin: 8px 0; }
      .table-wrap { overflow: auto; }
      table { width: 100%; }
      .num { text-align: right; }
      .avg { position: relative; min-width: 220px; }
      .avg span { position: relative; padding-left: 8px; }
      .bar { position: absolute; left: 0; top: 10px; bottom: 10px; background: rgba(25, 118, 210, 0.18); border-radius: 2px; }
    `,
  ],
})
export class InsightsComponent implements OnInit {
  private readonly api = inject(ApiService);

  protected readonly columns = ['key', 'headcount', 'min', 'median', 'average', 'max'];
  protected readonly summary = signal<OrgSummary | null>(null);
  protected readonly insight = signal<PayInsight | null>(null);
  protected readonly countries = signal<CountryInfo[]>([]);
  protected readonly groupBy = signal<GroupBy>('COUNTRY');
  protected readonly country = signal('');
  protected readonly loading = signal(false);

  ngOnInit(): void {
    this.api.summary().subscribe((s) => this.summary.set(s));
    this.api.metadata().subscribe((m) => this.countries.set(m.countries));
    this.load();
  }

  protected groupLabel(): string {
    return { COUNTRY: 'Country', DEPARTMENT: 'Department', JOB_TITLE: 'Job title' }[this.groupBy()];
  }

  protected setGroupBy(value: GroupBy): void {
    this.groupBy.set(value);
    this.load();
  }

  protected setCountry(code: string): void {
    this.country.set(code);
    this.load();
  }

  protected barWidth(group: GroupStats): number {
    const max = Math.max(...(this.insight()?.groups.map((g) => g.average) ?? [0]), 1);
    return (group.average / max) * 100;
  }

  private load(): void {
    this.loading.set(true);
    this.api.payInsights(this.groupBy(), this.country() || undefined).subscribe({
      next: (insight) => {
        this.insight.set(insight);
        this.loading.set(false);
      },
      error: () => this.loading.set(false),
    });
  }
}
