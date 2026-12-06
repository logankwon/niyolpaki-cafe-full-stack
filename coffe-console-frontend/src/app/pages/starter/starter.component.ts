import { CurrencyPipe, DecimalPipe } from '@angular/common';
import { Component, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { NgIcon } from '@ng-icons/core';
import { navItems } from '../../data/sidebar-data';
import { FinanceIndicator } from '../../models/ops.models';
import { OperationsEngineService } from '../../services/operations-engine.service';
import { SessionService } from '../../services/session.service';
import { monthRange } from '../../utils/dates';

@Component({
  selector: 'app-starter',
  imports: [RouterLink, MatCardModule, NgIcon, CurrencyPipe, DecimalPipe],
  template: `
    <div class="page-heading">
      <div>
        <h1>Hola, {{ session.current()?.fullName }}</h1>
        <p>Turno de {{ session.current()?.role }}. Estas son las áreas de tu perfil.</p>
      </div>
    </div>
    @if (highlights.length) {
      <div class="indicator-grid" style="margin-bottom: 20px">
        @for (item of highlights; track item.code) {
          <mat-card class="cardWithShadow">
            <mat-card-content>
              <p class="muted">{{ item.label }}</p>
              <p class="metric">
                @if (item.unit === 'PERCENT') {
                  {{ item.value | number: '1.2-2' }}%
                } @else {
                  {{ item.value | currency: 'MXN' }}
                }
              </p>
            </mat-card-content>
          </mat-card>
        }
      </div>
    }
    <div class="module-grid">
      @for (item of modules; track item.route) {
        <a [routerLink]="item.route" style="text-decoration: none; color: inherit">
          <mat-card class="cardWithShadow">
            <mat-card-content>
              <ng-icon [name]="item.iconName" />
              <h2 style="margin: 10px 0 6px">{{ item.displayName }}</h2>
              <p class="muted">{{ item.description }}</p>
            </mat-card-content>
          </mat-card>
        </a>
      }
    </div>
  `,
})
export class StarterComponent {
  readonly session = inject(SessionService);
  private readonly operations = inject(OperationsEngineService);
  highlights: FinanceIndicator[] = [];
  readonly modules = navItems.filter((item) => {
    const granted = this.session.current()?.modules ?? [];
    return item.module !== null && granted.includes(item.module);
  });

  constructor() {
    const granted = this.session.current()?.modules ?? [];
    if (granted.includes('FINANZAS')) {
      const range = monthRange();
      this.operations.indicators(range.from, range.to).subscribe({
        next: (report) => {
          this.highlights = report.indicators.filter((item) =>
            ['SALES', 'GROSS_PROFIT', 'NET_PROFIT'].includes(item.code),
          );
        },
      });
    }
  }
}
