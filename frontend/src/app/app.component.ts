import { Component } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { MatToolbarModule } from '@angular/material/toolbar';
import { MatButtonModule } from '@angular/material/button';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet, RouterLink, RouterLinkActive, MatToolbarModule, MatButtonModule],
  template: `
    <mat-toolbar color="primary">
      <span class="brand">ACME Salary Manager</span>
      <a mat-button routerLink="/employees" routerLinkActive="active">Employees</a>
      <a mat-button routerLink="/insights" routerLinkActive="active">Pay insights</a>
    </mat-toolbar>
    <main><router-outlet /></main>
  `,
  styles: [
    `
      .brand { margin-right: 24px; font-weight: 500; }
      .active { background: rgba(255, 255, 255, 0.16); }
      main { padding: 24px; max-width: 1280px; margin: 0 auto; }
    `,
  ],
})
export class AppComponent {}
