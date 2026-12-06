import { CurrencyPipe } from '@angular/common';
import { Component, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MAT_DIALOG_DATA, MatDialog, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { MenuDrink } from '../../models/ops.models';
import { OperationsEngineService } from '../../services/operations-engine.service';
import { SessionService } from '../../services/session.service';
import { apiErrorMessage } from '../../utils/api-error';

@Component({
  selector: 'app-menu-form-dialog',
  imports: [ReactiveFormsModule, MatDialogModule, MatFormFieldModule, MatInputModule, MatSelectModule, MatButtonModule],
  template: `
    <h2 mat-dialog-title>{{ data ? 'Editar bebida' : 'Nueva bebida' }}</h2>
    <mat-dialog-content>
      <form [formGroup]="form" id="menu-form" (ngSubmit)="save()">
        <mat-form-field class="full-width" appearance="outline">
          <mat-label>Nombre</mat-label>
          <input matInput formControlName="name" />
        </mat-form-field>
        <mat-form-field class="full-width" appearance="outline">
          <mat-label>Preparación</mat-label>
          <mat-select formControlName="category">
            <mat-option value="ESPRESSO">Espresso</mat-option>
            <mat-option value="AMERICANO">Americano</mat-option>
            <mat-option value="CAPPUCCINO">Cappuccino</mat-option>
            <mat-option value="LATTE">Latte</mat-option>
            <mat-option value="OLLA">Café de olla</mat-option>
            <mat-option value="OTRO">Otras</mat-option>
          </mat-select>
        </mat-form-field>
        <mat-form-field class="full-width" appearance="outline">
          <mat-label>Descripción</mat-label>
          <textarea matInput rows="3" formControlName="description"></textarea>
        </mat-form-field>
        <mat-form-field class="full-width" appearance="outline">
          <mat-label>Precio</mat-label>
          <input matInput type="number" formControlName="price" />
        </mat-form-field>
        <mat-form-field class="full-width" appearance="outline">
          <mat-label>Disponible</mat-label>
          <mat-select formControlName="available">
            <mat-option [value]="true">Sí</mat-option>
            <mat-option [value]="false">No</mat-option>
          </mat-select>
        </mat-form-field>
      </form>
    </mat-dialog-content>
    <mat-dialog-actions align="end">
      <button mat-button type="button" (click)="ref.close()">Cancelar</button>
      <button mat-flat-button color="primary" type="submit" form="menu-form" [disabled]="form.invalid">Guardar</button>
    </mat-dialog-actions>
  `,
})
export class MenuFormDialogComponent {
  readonly ref = inject(MatDialogRef<MenuFormDialogComponent>);
  readonly data = inject<MenuDrink | null>(MAT_DIALOG_DATA);
  private readonly formBuilder = inject(FormBuilder);
  readonly form = this.formBuilder.nonNullable.group({
    name: [this.data?.name ?? '', Validators.required],
    category: [this.data?.category ?? 'ESPRESSO', Validators.required],
    description: [this.data?.description ?? '', Validators.required],
    price: [this.data?.price ?? 0, Validators.required],
    available: [this.data?.available ?? true],
  });

  save(): void {
    if (this.form.invalid) {
      return;
    }
    const value = this.form.getRawValue();
    this.ref.close({ ...value, price: Number(value.price) });
  }
}

@Component({
  selector: 'app-menu',
  imports: [MatCardModule, MatButtonModule, MatSnackBarModule, CurrencyPipe],
  template: `
    <div class="page-heading">
      <div>
        <h1>Menú de barra</h1>
        <p>Espresso, americano, cappuccino y el resto de las preparaciones.</p>
      </div>
      @if (canEdit) {
        <button mat-flat-button color="primary" type="button" (click)="open()">Nueva bebida</button>
      }
    </div>
    @if (error) {
      <p>{{ error }}</p>
    }
    <div class="catalog-grid">
      @for (drink of drinks; track drink.id) {
        <mat-card class="cardWithShadow">
          <mat-card-content>
            <p class="muted">{{ drink.categoryLabel }}</p>
            <h2 style="margin: 8px 0">{{ drink.name }}</h2>
            <p>{{ drink.description }}</p>
            <p class="price" style="margin-top: 12px">{{ drink.price | currency: 'MXN' }}</p>
            <p class="muted">{{ drink.available ? 'En carta' : 'Oculta' }}</p>
            @if (canEdit) {
              <button mat-button type="button" (click)="open(drink)">Editar</button>
            }
          </mat-card-content>
        </mat-card>
      }
    </div>
  `,
})
export class MenuComponent {
  private readonly operations = inject(OperationsEngineService);
  private readonly dialog = inject(MatDialog);
  private readonly snackBar = inject(MatSnackBar);
  private readonly session = inject(SessionService);
  drinks: MenuDrink[] = [];
  error = '';
  readonly canEdit = (this.session.current()?.editable ?? []).includes('CARTA');

  constructor() {
    this.reload();
  }

  open(drink?: MenuDrink): void {
    this.dialog
      .open(MenuFormDialogComponent, { width: '520px', data: drink ?? null })
      .afterClosed()
      .subscribe((body) => {
        if (!body) {
          return;
        }
        this.operations.saveMenu(body, drink?.id).subscribe({
          next: () => {
            this.snackBar.open('Bebida guardada', 'Cerrar', { duration: 2500 });
            this.reload();
          },
          error: (error: unknown) => this.snackBar.open(apiErrorMessage(error), 'Cerrar', { duration: 4000 }),
        });
      });
  }

  private reload(): void {
    this.operations.menu(false).subscribe({
      next: (drinks) => {
        this.drinks = drinks;
        this.error = '';
      },
      error: (error: unknown) => {
        this.error = apiErrorMessage(error);
      },
    });
  }
}
