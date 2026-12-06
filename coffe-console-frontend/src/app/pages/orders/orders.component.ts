import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatDialog } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { forkJoin } from 'rxjs';
import { ConfirmDialogComponent } from '../../layouts/components/confirm-dialog.component';
import { FoodItem } from '../../models/catalog.models';
import { MenuDrink, SalesOrder } from '../../models/ops.models';
import { CatalogEngineService } from '../../services/catalog-engine.service';
import { OperationsEngineService } from '../../services/operations-engine.service';
import { SessionService } from '../../services/session.service';
import { apiErrorMessage } from '../../utils/api-error';
import { isoDate } from '../../utils/dates';

interface DraftLine {
  kind: 'BEBIDA' | 'ALIMENTO';
  itemId: number;
  name: string;
  quantity: number;
  unitPrice: number;
}

@Component({
  selector: 'app-orders',
  imports: [
    FormsModule,
    MatCardModule,
    MatButtonModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatSnackBarModule,
    CurrencyPipe,
    DatePipe,
  ],
  template: `
    <div class="page-heading">
      <div>
        <h1>Pedidos y ventas</h1>
        <p>Arma la orden, cobra y descuenta la receta del inventario.</p>
      </div>
    </div>
    <mat-card class="cardWithShadow" style="margin-bottom: 20px">
      <mat-card-content>
        <div class="toolbar-row">
          <mat-form-field appearance="outline">
            <mat-label>Tipo</mat-label>
            <mat-select [(ngModel)]="kind">
              <mat-option value="BEBIDA">Bebida</mat-option>
              <mat-option value="ALIMENTO">Alimento</mat-option>
            </mat-select>
          </mat-form-field>
          <mat-form-field appearance="outline">
            <mat-label>Producto</mat-label>
            <mat-select [(ngModel)]="itemId">
              @if (kind === 'BEBIDA') {
                @for (drink of drinks; track drink.id) {
                  <mat-option [value]="drink.id">{{ drink.name }}</mat-option>
                }
              } @else {
                @for (food of foods; track food.id) {
                  <mat-option [value]="food.id">{{ food.name }}</mat-option>
                }
              }
            </mat-select>
          </mat-form-field>
          <mat-form-field appearance="outline">
            <mat-label>Cantidad</mat-label>
            <input matInput type="number" min="1" [(ngModel)]="quantity" />
          </mat-form-field>
          <button mat-stroked-button type="button" (click)="addLine()">Agregar</button>
        </div>
        <table class="line-table">
          <thead>
            <tr>
              <th>Producto</th>
              <th>Cant.</th>
              <th>Importe</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            @for (line of draft; track $index) {
              <tr>
                <td>{{ line.name }}</td>
                <td>{{ line.quantity }}</td>
                <td>{{ line.unitPrice * line.quantity | currency: 'MXN' }}</td>
                <td><button mat-button type="button" (click)="draft.splice($index, 1)">Quitar</button></td>
              </tr>
            }
          </tbody>
        </table>
        <div class="toolbar-row">
          <mat-form-field appearance="outline">
            <mat-label>Pago</mat-label>
            <mat-select [(ngModel)]="paymentMethod">
              <mat-option value="EFECTIVO">Efectivo</mat-option>
              <mat-option value="TARJETA">Tarjeta</mat-option>
            </mat-select>
          </mat-form-field>
          <button mat-flat-button color="primary" type="button" [disabled]="!draft.length || busy" (click)="submit()">
            Generar orden
          </button>
        </div>
        @if (error) {
          <p>{{ error }}</p>
        }
      </mat-card-content>
    </mat-card>

    <mat-card class="cardWithShadow">
      <mat-card-content>
        <h2 style="margin-bottom: 12px">Órdenes de hoy</h2>
        <table class="line-table">
          <thead>
            <tr>
              <th>Folio</th>
              <th>Hora</th>
              <th>Estado</th>
              <th>Pago</th>
              <th>Total</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            @for (order of orders; track order.id) {
              <tr>
                <td>{{ order.folio }}</td>
                <td>{{ order.createdAt | date: 'shortTime' }}</td>
                <td>{{ order.status }}</td>
                <td>{{ order.paymentMethod }}</td>
                <td>{{ order.total | currency: 'MXN' }}</td>
                <td>
                  @if (canCancel && order.status === 'PAGADA') {
                    <button mat-button type="button" (click)="cancel(order)">Cancelar</button>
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
export class OrdersComponent {
  private readonly operations = inject(OperationsEngineService);
  private readonly catalog = inject(CatalogEngineService);
  private readonly dialog = inject(MatDialog);
  private readonly snackBar = inject(MatSnackBar);
  private readonly session = inject(SessionService);
  drinks: MenuDrink[] = [];
  foods: FoodItem[] = [];
  orders: SalesOrder[] = [];
  draft: DraftLine[] = [];
  kind: 'BEBIDA' | 'ALIMENTO' = 'BEBIDA';
  itemId: number | null = null;
  quantity = 1;
  paymentMethod = 'EFECTIVO';
  busy = false;
  error = '';
  readonly canCancel = (this.session.current()?.editable ?? []).includes('PEDIDOS');

  constructor() {
    forkJoin({
      drinks: this.operations.menu(true),
      foods: this.catalog.foods(),
    }).subscribe({
      next: ({ drinks, foods }) => {
        this.drinks = drinks;
        this.foods = foods;
        this.itemId = drinks[0]?.id ?? null;
      },
      error: (error: unknown) => {
        this.error = apiErrorMessage(error);
      },
    });
    this.reload();
  }

  addLine(): void {
    const quantity = Number(this.quantity);
    if (!this.itemId || quantity < 1) {
      return;
    }
    if (this.kind === 'BEBIDA') {
      const drink = this.drinks.find((item) => item.id === this.itemId);
      if (!drink) {
        return;
      }
      this.draft.push({
        kind: 'BEBIDA',
        itemId: drink.id,
        name: drink.name,
        quantity,
        unitPrice: drink.price,
      });
      return;
    }
    const food = this.foods.find((item) => item.id === this.itemId);
    if (!food) {
      return;
    }
    this.draft.push({
      kind: 'ALIMENTO',
      itemId: food.id,
      name: food.name,
        quantity,
        unitPrice: food.price,
    });
  }

  submit(): void {
    this.busy = true;
    this.error = '';
    this.operations
      .createOrder({
        paymentMethod: this.paymentMethod,
        lines: this.draft.map((line) => ({ kind: line.kind, itemId: line.itemId, quantity: line.quantity })),
      })
      .subscribe({
        next: (order) => {
          this.busy = false;
          this.draft = [];
          this.snackBar.open(`Orden ${order.folio} generada`, 'Cerrar', { duration: 3000 });
          this.reload();
        },
        error: (error: unknown) => {
          this.busy = false;
          this.error = apiErrorMessage(error);
        },
      });
  }

  cancel(order: SalesOrder): void {
    this.dialog
      .open(ConfirmDialogComponent, {
        data: {
          title: `Cancelar ${order.folio}`,
          text: 'La orden deja de contar como venta y el café de la receta regresa al inventario.',
        },
      })
      .afterClosed()
      .subscribe((confirmed) => {
        if (!confirmed) {
          return;
        }
        this.operations.cancelOrder(order.id).subscribe({
          next: () => this.reload(),
          error: (error: unknown) => this.snackBar.open(apiErrorMessage(error), 'Cerrar', { duration: 4000 }),
        });
      });
  }

  private reload(): void {
    const today = isoDate(new Date());
    this.operations.orders(today, today).subscribe({
      next: (orders) => {
        this.orders = orders;
      },
    });
  }
}
