import { CurrencyPipe, DatePipe, DecimalPipe } from '@angular/common';
import { Component, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MAT_DIALOG_DATA, MatDialog, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { PreparationMaterial, SupplyPurchase } from '../../models/ops.models';
import { OperationsEngineService } from '../../services/operations-engine.service';
import { SessionService } from '../../services/session.service';
import { apiErrorMessage } from '../../utils/api-error';

@Component({
  selector: 'app-purchase-form-dialog',
  imports: [ReactiveFormsModule, MatDialogModule, MatFormFieldModule, MatInputModule, MatButtonModule],
  template: `
    <h2 mat-dialog-title>{{ data ? 'Editar compra' : 'Nueva compra' }}</h2>
    <mat-dialog-content>
      <form [formGroup]="form" id="purchase-form" (ngSubmit)="save()">
        <mat-form-field class="full-width" appearance="outline">
          <mat-label>Descripción</mat-label>
          <input matInput formControlName="description" />
        </mat-form-field>
        <mat-form-field class="full-width" appearance="outline">
          <mat-label>Categoría</mat-label>
          <input matInput formControlName="category" />
        </mat-form-field>
        <mat-form-field class="full-width" appearance="outline">
          <mat-label>Cantidad de paquetes</mat-label>
          <input matInput type="number" formControlName="packQuantity" />
        </mat-form-field>
        <mat-form-field class="full-width" appearance="outline">
          <mat-label>Costo unitario</mat-label>
          <input matInput type="number" formControlName="unitCost" />
        </mat-form-field>
        <mat-form-field class="full-width" appearance="outline">
          <mat-label>Importe</mat-label>
          <input matInput type="number" formControlName="amount" />
        </mat-form-field>
        <mat-form-field class="full-width" appearance="outline">
          <mat-label>Fecha</mat-label>
          <input matInput type="date" formControlName="purchasedOn" />
        </mat-form-field>
        <mat-form-field class="full-width" appearance="outline">
          <mat-label>Tienda</mat-label>
          <input matInput formControlName="storeName" />
        </mat-form-field>
        <mat-form-field class="full-width" appearance="outline">
          <mat-label>Nota</mat-label>
          <input matInput formControlName="discountNote" />
        </mat-form-field>
        <mat-form-field class="full-width" appearance="outline">
          <mat-label>Costo final</mat-label>
          <input matInput type="number" formControlName="finalCost" />
        </mat-form-field>
        <mat-form-field class="full-width" appearance="outline">
          <mat-label>Precio real</mat-label>
          <input matInput type="number" formControlName="realPrice" />
        </mat-form-field>
        <mat-form-field class="full-width" appearance="outline">
          <mat-label>Piezas</mat-label>
          <input matInput type="number" formControlName="pieces" />
        </mat-form-field>
        <mat-form-field class="full-width" appearance="outline">
          <mat-label>Precio por pieza</mat-label>
          <input matInput type="number" formControlName="pieceCost" />
        </mat-form-field>
      </form>
    </mat-dialog-content>
    <mat-dialog-actions align="end">
      <button mat-button type="button" (click)="ref.close()">Cancelar</button>
      <button mat-flat-button color="primary" type="submit" form="purchase-form" [disabled]="form.invalid">Guardar</button>
    </mat-dialog-actions>
  `,
})
export class PurchaseFormDialogComponent {
  readonly ref = inject(MatDialogRef<PurchaseFormDialogComponent>);
  readonly data = inject<SupplyPurchase | null>(MAT_DIALOG_DATA);
  private readonly formBuilder = inject(FormBuilder);
  readonly form = this.formBuilder.nonNullable.group({
    description: [this.data?.description ?? '', Validators.required],
    category: [this.data?.category ?? '', Validators.required],
    packQuantity: [this.data?.packQuantity ?? 1, Validators.required],
    unitCost: [this.data?.unitCost ?? 0, Validators.required],
    amount: [this.data?.amount ?? 0, Validators.required],
    purchasedOn: [this.data?.purchasedOn ?? '', Validators.required],
    storeName: [this.data?.storeName ?? '', Validators.required],
    discountNote: [this.data?.discountNote ?? ''],
    finalCost: [this.data?.finalCost ?? 0, Validators.required],
    realPrice: [this.data?.realPrice ?? 0, Validators.required],
    pieces: [this.data?.pieces ?? 1, Validators.required],
    pieceCost: [this.data?.pieceCost ?? 0, Validators.required],
  });

  save(): void {
    if (this.form.invalid) {
      return;
    }
    const value = this.form.getRawValue();
    this.ref.close({
      ...value,
      packQuantity: Number(value.packQuantity),
      unitCost: Number(value.unitCost),
      amount: Number(value.amount),
      finalCost: Number(value.finalCost),
      realPrice: Number(value.realPrice),
      pieces: Number(value.pieces),
      pieceCost: Number(value.pieceCost),
      discountNote: value.discountNote.trim() || null,
    });
  }
}

@Component({
  selector: 'app-material-form-dialog',
  imports: [ReactiveFormsModule, MatDialogModule, MatFormFieldModule, MatInputModule, MatButtonModule],
  template: `
    <h2 mat-dialog-title>{{ data ? 'Editar material' : 'Nuevo material' }}</h2>
    <mat-dialog-content>
      <form [formGroup]="form" id="material-form" (ngSubmit)="save()">
        <mat-form-field class="full-width" appearance="outline">
          <mat-label>Clave</mat-label>
          <input matInput formControlName="code" />
        </mat-form-field>
        <mat-form-field class="full-width" appearance="outline">
          <mat-label>Nombre</mat-label>
          <input matInput formControlName="name" />
        </mat-form-field>
        <mat-form-field class="full-width" appearance="outline">
          <mat-label>Categoría</mat-label>
          <input matInput formControlName="category" />
        </mat-form-field>
        <mat-form-field class="full-width" appearance="outline">
          <mat-label>Unidad de compra</mat-label>
          <input matInput formControlName="purchaseUnit" />
        </mat-form-field>
        <mat-form-field class="full-width" appearance="outline">
          <mat-label>Cantidad de compra</mat-label>
          <input matInput type="number" formControlName="purchaseAmount" />
        </mat-form-field>
        <mat-form-field class="full-width" appearance="outline">
          <mat-label>Precio de compra</mat-label>
          <input matInput type="number" formControlName="purchasePrice" />
        </mat-form-field>
        <mat-form-field class="full-width" appearance="outline">
          <mat-label>Costo por unidad de uso</mat-label>
          <input matInput type="number" formControlName="usageCost" />
        </mat-form-field>
        <mat-form-field class="full-width" appearance="outline">
          <mat-label>Unidad de uso</mat-label>
          <input matInput formControlName="usageUnit" />
        </mat-form-field>
      </form>
    </mat-dialog-content>
    <mat-dialog-actions align="end">
      <button mat-button type="button" (click)="ref.close()">Cancelar</button>
      <button mat-flat-button color="primary" type="submit" form="material-form" [disabled]="form.invalid">Guardar</button>
    </mat-dialog-actions>
  `,
})
export class MaterialFormDialogComponent {
  readonly ref = inject(MatDialogRef<MaterialFormDialogComponent>);
  readonly data = inject<PreparationMaterial | null>(MAT_DIALOG_DATA);
  private readonly formBuilder = inject(FormBuilder);
  readonly form = this.formBuilder.nonNullable.group({
    code: [this.data?.code ?? '', Validators.required],
    name: [this.data?.name ?? '', Validators.required],
    category: [this.data?.category ?? '', Validators.required],
    purchaseUnit: [this.data?.purchaseUnit ?? 'g', Validators.required],
    purchaseAmount: [this.data?.purchaseAmount ?? 1, Validators.required],
    purchasePrice: [this.data?.purchasePrice ?? 0, Validators.required],
    usageCost: [this.data?.usageCost ?? 0, Validators.required],
    usageUnit: [this.data?.usageUnit ?? 'g', Validators.required],
  });

  save(): void {
    if (this.form.invalid) {
      return;
    }
    const value = this.form.getRawValue();
    this.ref.close({
      ...value,
      purchaseAmount: Number(value.purchaseAmount),
      purchasePrice: Number(value.purchasePrice),
      usageCost: Number(value.usageCost),
    });
  }
}

@Component({
  selector: 'app-supplies',
  imports: [MatCardModule, MatButtonModule, MatSnackBarModule, CurrencyPipe, DecimalPipe, DatePipe],
  template: `
    <div class="page-heading">
      <div>
        <h1>Insumos</h1>
        <p>Compras de café y vasos, y materiales para preparar las bebidas.</p>
      </div>
    </div>
    @if (error) {
      <p>{{ error }}</p>
    }
    <section class="group-block">
      <div class="page-heading">
        <h2>Compras</h2>
        @if (canEdit) {
          <button mat-flat-button color="primary" type="button" (click)="openPurchase()">Nueva compra</button>
        }
      </div>
      <mat-card class="cardWithShadow">
        <mat-card-content>
          <table class="line-table">
            <thead>
              <tr>
                <th>Fecha</th>
                <th>Descripción</th>
                <th>Categoría</th>
                <th>Tienda</th>
                <th>Importe</th>
                <th></th>
              </tr>
            </thead>
            <tbody>
              @for (item of purchases; track item.id) {
                <tr>
                  <td>{{ item.purchasedOn | date: 'dd/MM/yyyy' }}</td>
                  <td>{{ item.description }}</td>
                  <td>{{ item.category }}</td>
                  <td>{{ item.storeName }}</td>
                  <td>{{ item.amount | currency: 'MXN' }}</td>
                  <td>
                    @if (canEdit) {
                      <button mat-button type="button" (click)="openPurchase(item)">Editar</button>
                      <button mat-button type="button" (click)="removePurchase(item)">Quitar</button>
                    }
                  </td>
                </tr>
              }
            </tbody>
          </table>
        </mat-card-content>
      </mat-card>
    </section>
    <section class="group-block">
      <div class="page-heading">
        <h2>Materiales de preparación</h2>
        @if (canEdit) {
          <button mat-flat-button color="primary" type="button" (click)="openMaterial()">Nuevo material</button>
        }
      </div>
      <mat-card class="cardWithShadow">
        <mat-card-content>
          <table class="line-table">
            <thead>
              <tr>
                <th>Clave</th>
                <th>Material</th>
                <th>Categoría</th>
                <th>Compra</th>
                <th>Costo de uso</th>
                <th></th>
              </tr>
            </thead>
            <tbody>
              @for (item of materials; track item.id) {
                <tr>
                  <td>{{ item.code }}</td>
                  <td>{{ item.name }}</td>
                  <td>{{ item.category }}</td>
                  <td>{{ item.purchaseAmount | number: '1.0-3' }} {{ item.purchaseUnit }}</td>
                  <td>{{ item.usageCost | number: '1.2-6' }} / {{ item.usageUnit }}</td>
                  <td>
                    @if (canEdit) {
                      <button mat-button type="button" (click)="openMaterial(item)">Editar</button>
                      <button mat-button type="button" (click)="removeMaterial(item)">Quitar</button>
                    }
                  </td>
                </tr>
              }
            </tbody>
          </table>
        </mat-card-content>
      </mat-card>
    </section>
  `,
})
export class SuppliesComponent {
  private readonly operations = inject(OperationsEngineService);
  private readonly dialog = inject(MatDialog);
  private readonly snackBar = inject(MatSnackBar);
  private readonly session = inject(SessionService);
  purchases: SupplyPurchase[] = [];
  materials: PreparationMaterial[] = [];
  error = '';
  readonly canEdit = (this.session.current()?.editable ?? []).includes('INSUMOS');

  constructor() {
    this.reload();
  }

  openPurchase(item?: SupplyPurchase): void {
    const ref = this.dialog.open(PurchaseFormDialogComponent, { width: '520px', data: item ?? null });
    ref.afterClosed().subscribe((body) => {
      if (!body) {
        return;
      }
      this.operations.savePurchase(body, item?.id).subscribe({
        next: () => {
          this.snackBar.open(item ? 'Compra actualizada' : 'Compra registrada', 'Cerrar', { duration: 2500 });
          this.reload();
        },
        error: (error: unknown) => this.snackBar.open(apiErrorMessage(error), 'Cerrar', { duration: 4000 }),
      });
    });
  }

  removePurchase(item: SupplyPurchase): void {
    this.operations.deletePurchase(item.id).subscribe({
      next: () => {
        this.snackBar.open('Compra eliminada', 'Cerrar', { duration: 2500 });
        this.reload();
      },
      error: (error: unknown) => this.snackBar.open(apiErrorMessage(error), 'Cerrar', { duration: 4000 }),
    });
  }

  openMaterial(item?: PreparationMaterial): void {
    const ref = this.dialog.open(MaterialFormDialogComponent, { width: '520px', data: item ?? null });
    ref.afterClosed().subscribe((body) => {
      if (!body) {
        return;
      }
      this.operations.saveMaterial(body, item?.id).subscribe({
        next: () => {
          this.snackBar.open(item ? 'Material actualizado' : 'Material registrado', 'Cerrar', { duration: 2500 });
          this.reload();
        },
        error: (error: unknown) => this.snackBar.open(apiErrorMessage(error), 'Cerrar', { duration: 4000 }),
      });
    });
  }

  removeMaterial(item: PreparationMaterial): void {
    this.operations.deleteMaterial(item.id).subscribe({
      next: () => {
        this.snackBar.open('Material eliminado', 'Cerrar', { duration: 2500 });
        this.reload();
      },
      error: (error: unknown) => this.snackBar.open(apiErrorMessage(error), 'Cerrar', { duration: 4000 }),
    });
  }

  private reload(): void {
    this.operations.purchases().subscribe({
      next: (items) => {
        this.purchases = items;
        this.error = '';
      },
      error: (error: unknown) => {
        this.error = apiErrorMessage(error);
      },
    });
    this.operations.materials().subscribe({
      next: (items) => {
        this.materials = items;
        this.error = '';
      },
      error: (error: unknown) => {
        this.error = apiErrorMessage(error);
      },
    });
  }
}
