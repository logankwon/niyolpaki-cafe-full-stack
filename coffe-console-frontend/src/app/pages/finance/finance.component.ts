import { CurrencyPipe, DecimalPipe } from '@angular/common';
import { Component, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatDialog, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { FinanceIndicator, FixedExpense } from '../../models/ops.models';
import { OperationsEngineService } from '../../services/operations-engine.service';
import { apiErrorMessage } from '../../utils/api-error';
import { isoDate, monthRange } from '../../utils/dates';

@Component({
  selector: 'app-expense-dialog',
  imports: [ReactiveFormsModule, MatDialogModule, MatFormFieldModule, MatInputModule, MatButtonModule],
  template: `
    <h2 mat-dialog-title>Gasto fijo</h2>
    <mat-dialog-content>
      <form [formGroup]="form" id="expense-form" (ngSubmit)="save()">
        <mat-form-field class="full-width" appearance="outline">
          <mat-label>Concepto</mat-label>
          <input matInput formControlName="name" />
        </mat-form-field>
        <mat-form-field class="full-width" appearance="outline">
          <mat-label>Importe</mat-label>
          <input matInput type="number" formControlName="amount" />
        </mat-form-field>
        <mat-form-field class="full-width" appearance="outline">
          <mat-label>Fecha</mat-label>
          <input matInput type="date" formControlName="incurredOn" />
        </mat-form-field>
      </form>
    </mat-dialog-content>
    <mat-dialog-actions align="end">
      <button mat-button type="button" (click)="ref.close()">Cancelar</button>
      <button mat-flat-button color="primary" type="submit" form="expense-form" [disabled]="form.invalid">Registrar</button>
    </mat-dialog-actions>
  `,
})
export class ExpenseDialogComponent {
  readonly ref = inject(MatDialogRef<ExpenseDialogComponent>);
  private readonly formBuilder = inject(FormBuilder);
  readonly form = this.formBuilder.nonNullable.group({
    name: ['', Validators.required],
    amount: [0, Validators.required],
    incurredOn: [isoDate(new Date()), Validators.required],
  });

  save(): void {
    if (this.form.invalid) {
      return;
    }
    const value = this.form.getRawValue();
    this.ref.close({ ...value, amount: Number(value.amount) });
  }
}

@Component({
  selector: 'app-finance',
  imports: [MatCardModule, MatButtonModule, MatFormFieldModule, MatInputModule, MatSnackBarModule, CurrencyPipe, DecimalPipe],
  template: `
    <div class="page-heading">
      <div>
        <h1>Indicadores financieros</h1>
        <p>Los gastos operativos de este periodo son la suma de gastos fijos.</p>
      </div>
      <button mat-flat-button color="primary" type="button" (click)="addExpense()">Registrar gasto fijo</button>
    </div>
    <div class="toolbar-row">
      <mat-form-field appearance="outline">
        <mat-label>Desde</mat-label>
        <input matInput type="date" [value]="from" (change)="from = $any($event.target).value; load()" />
      </mat-form-field>
      <mat-form-field appearance="outline">
        <mat-label>Hasta</mat-label>
        <input matInput type="date" [value]="to" (change)="to = $any($event.target).value; load()" />
      </mat-form-field>
    </div>
    @if (error) {
      <p>{{ error }}</p>
    }
    <div class="indicator-grid">
      @for (item of indicators; track item.code) {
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
            <span class="formula">{{ item.formula }}</span>
          </mat-card-content>
        </mat-card>
      }
    </div>
    <mat-card class="cardWithShadow" style="margin-top: 20px">
      <mat-card-content>
        <h2 style="margin-bottom: 12px">Gastos fijos del periodo</h2>
        <table class="line-table">
          <thead>
            <tr>
              <th>Concepto</th>
              <th>Fecha</th>
              <th>Importe</th>
            </tr>
          </thead>
          <tbody>
            @for (expense of expenses; track expense.id) {
              <tr>
                <td>{{ expense.name }}</td>
                <td>{{ expense.incurredOn }}</td>
                <td>{{ expense.amount | currency: 'MXN' }}</td>
              </tr>
            }
          </tbody>
        </table>
      </mat-card-content>
    </mat-card>
  `,
})
export class FinanceComponent {
  private readonly operations = inject(OperationsEngineService);
  private readonly dialog = inject(MatDialog);
  private readonly snackBar = inject(MatSnackBar);
  indicators: FinanceIndicator[] = [];
  expenses: FixedExpense[] = [];
  from = monthRange().from;
  to = monthRange().to;
  error = '';

  constructor() {
    this.load();
  }

  load(): void {
    this.operations.indicators(this.from, this.to).subscribe({
      next: (report) => {
        this.indicators = report.indicators;
        this.error = '';
      },
      error: (error: unknown) => {
        this.error = apiErrorMessage(error);
      },
    });
    this.operations.expenses(this.from, this.to).subscribe({
      next: (expenses) => {
        this.expenses = expenses;
      },
    });
  }

  addExpense(): void {
    this.dialog
      .open(ExpenseDialogComponent, { width: '420px' })
      .afterClosed()
      .subscribe((body) => {
        if (!body) {
          return;
        }
        this.operations.addExpense(body).subscribe({
          next: () => {
            this.snackBar.open('Gasto registrado', 'Cerrar', { duration: 2500 });
            this.load();
          },
          error: (error: unknown) => this.snackBar.open(apiErrorMessage(error), 'Cerrar', { duration: 4000 }),
        });
      });
  }
}
