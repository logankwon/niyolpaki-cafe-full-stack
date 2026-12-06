import { CurrencyPipe, DecimalPipe } from '@angular/common';
import { Component, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MAT_DIALOG_DATA, MatDialog, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { InventoryItem } from '../../models/ops.models';
import { OperationsEngineService } from '../../services/operations-engine.service';
import { SessionService } from '../../services/session.service';
import { apiErrorMessage } from '../../utils/api-error';

@Component({
  selector: 'app-inventory-form-dialog',
  imports: [ReactiveFormsModule, MatDialogModule, MatFormFieldModule, MatInputModule, MatSelectModule, MatButtonModule],
  template: `
    <h2 mat-dialog-title>{{ data ? 'Editar insumo' : 'Nuevo insumo' }}</h2>
    <mat-dialog-content>
      <form [formGroup]="form" id="inventory-form" (ngSubmit)="save()">
        <mat-form-field class="full-width" appearance="outline">
          <mat-label>SKU</mat-label>
          <input matInput formControlName="sku" />
        </mat-form-field>
        <mat-form-field class="full-width" appearance="outline">
          <mat-label>Nombre</mat-label>
          <input matInput formControlName="name" />
        </mat-form-field>
        <mat-form-field class="full-width" appearance="outline">
          <mat-label>Categoría</mat-label>
          <mat-select formControlName="category">
            <mat-option value="CAFE">Café</mat-option>
            <mat-option value="LECHE">Leche</mat-option>
            <mat-option value="DESECHABLE">Desechables</mat-option>
            <mat-option value="OTRO">Otros</mat-option>
          </mat-select>
        </mat-form-field>
        <mat-form-field class="full-width" appearance="outline">
          <mat-label>Unidad</mat-label>
          <input matInput formControlName="unit" />
        </mat-form-field>
        <mat-form-field class="full-width" appearance="outline">
          <mat-label>Existencia</mat-label>
          <input matInput type="number" formControlName="quantityOnHand" />
        </mat-form-field>
        <mat-form-field class="full-width" appearance="outline">
          <mat-label>Punto de reorden</mat-label>
          <input matInput type="number" formControlName="reorderPoint" />
        </mat-form-field>
        <mat-form-field class="full-width" appearance="outline">
          <mat-label>Costo unitario</mat-label>
          <input matInput type="number" formControlName="unitCost" />
        </mat-form-field>
        <mat-form-field class="full-width" appearance="outline">
          <mat-label>Activo</mat-label>
          <mat-select formControlName="active">
            <mat-option [value]="true">Sí</mat-option>
            <mat-option [value]="false">No</mat-option>
          </mat-select>
        </mat-form-field>
      </form>
    </mat-dialog-content>
    <mat-dialog-actions align="end">
      <button mat-button type="button" (click)="ref.close()">Cancelar</button>
      <button mat-flat-button color="primary" type="submit" form="inventory-form" [disabled]="form.invalid">Guardar</button>
    </mat-dialog-actions>
  `,
})
export class InventoryFormDialogComponent {
  readonly ref = inject(MatDialogRef<InventoryFormDialogComponent>);
  readonly data = inject<InventoryItem | null>(MAT_DIALOG_DATA);
  private readonly formBuilder = inject(FormBuilder);
  readonly form = this.formBuilder.nonNullable.group({
    sku: [this.data?.sku ?? '', Validators.required],
    name: [this.data?.name ?? '', Validators.required],
    category: [this.data?.category ?? 'CAFE', Validators.required],
    unit: [this.data?.unit ?? 'g', Validators.required],
    quantityOnHand: [this.data?.quantityOnHand ?? 0, Validators.required],
    reorderPoint: [this.data?.reorderPoint ?? 0, Validators.required],
    unitCost: [this.data?.unitCost ?? 0, Validators.required],
    active: [this.data?.active ?? true],
  });

  save(): void {
    if (this.form.invalid) {
      return;
    }
    const value = this.form.getRawValue();
    this.ref.close({
      ...value,
      quantityOnHand: Number(value.quantityOnHand),
      reorderPoint: Number(value.reorderPoint),
      unitCost: Number(value.unitCost),
    });
  }
}

@Component({
  selector: 'app-inventory',
  imports: [MatCardModule, MatButtonModule, MatFormFieldModule, MatInputModule, MatSelectModule, MatSnackBarModule, CurrencyPipe, DecimalPipe],
  template: `
    <div class="page-heading">
      <div>
        <h1>Inventario</h1>
        <p>Café, leche, desechables y el resto de la barra.</p>
      </div>
      @if (canEdit) {
        <button mat-flat-button color="primary" type="button" (click)="open()">Nuevo insumo</button>
      }
    </div>
    <mat-card class="cardWithShadow">
      <mat-card-content>
        <div class="toolbar-row">
          <mat-form-field appearance="outline">
            <mat-label>Buscar</mat-label>
            <input matInput [value]="query" (input)="query = $any($event.target).value" />
          </mat-form-field>
          <mat-form-field appearance="outline">
            <mat-label>Categoría</mat-label>
            <mat-select [value]="category" (selectionChange)="category = $event.value">
              <mat-option value="">Todas</mat-option>
              <mat-option value="CAFE">Café</mat-option>
              <mat-option value="LECHE">Leche</mat-option>
              <mat-option value="DESECHABLE">Desechables</mat-option>
              <mat-option value="OTRO">Otros</mat-option>
            </mat-select>
          </mat-form-field>
        </div>
        @if (error) {
          <p>{{ error }}</p>
        }
        <table class="line-table">
          <thead>
            <tr>
              <th>SKU</th>
              <th>Insumo</th>
              <th>Categoría</th>
              <th>Existencia</th>
              <th>Costo</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            @for (item of filtered(); track item.id) {
              <tr>
                <td>{{ item.sku }}</td>
                <td>{{ item.name }}</td>
                <td>{{ item.categoryLabel }}</td>
                <td>
                  {{ item.quantityOnHand | number: '1.0-3' }} {{ item.unit }}
                  @if (item.lowStock) {
                    <span class="low-stock">Reordenar</span>
                  }
                </td>
                <td>{{ item.unitCost | currency: 'MXN' }}</td>
                <td>
                  @if (canEdit) {
                    <button mat-button type="button" (click)="open(item)">Editar</button>
                  }
                </td>
              </tr>
            }
          </tbody>
        </table>
      </mat-card-content>
    </mat-card>
  `,
})
export class InventoryComponent {
  private readonly operations = inject(OperationsEngineService);
  private readonly dialog = inject(MatDialog);
  private readonly snackBar = inject(MatSnackBar);
  private readonly session = inject(SessionService);
  items: InventoryItem[] = [];
  query = '';
  category = '';
  error = '';
  readonly canEdit = (this.session.current()?.editable ?? []).includes('INVENTARIO');

  constructor() {
    this.reload();
  }

  filtered(): InventoryItem[] {
    const text = this.query.trim().toLowerCase();
    return this.items.filter((item) => {
      const matchesText = !text || item.name.toLowerCase().includes(text) || item.sku.toLowerCase().includes(text);
      const matchesCategory = !this.category || item.category === this.category;
      return matchesText && matchesCategory;
    });
  }

  open(item?: InventoryItem): void {
    const ref = this.dialog.open(InventoryFormDialogComponent, { width: '480px', data: item ?? null });
    ref.afterClosed().subscribe((body) => {
      if (!body) {
        return;
      }
      this.operations.saveInventory(body, item?.id).subscribe({
        next: () => {
          this.snackBar.open(item ? 'Insumo actualizado' : 'Insumo registrado', 'Cerrar', { duration: 2500 });
          this.reload();
        },
        error: (error: unknown) => this.snackBar.open(apiErrorMessage(error), 'Cerrar', { duration: 4000 }),
      });
    });
  }

  private reload(): void {
    this.operations.inventory().subscribe({
      next: (items) => {
        this.items = items;
        this.error = '';
      },
      error: (error: unknown) => {
        this.error = apiErrorMessage(error);
      },
    });
  }
}
