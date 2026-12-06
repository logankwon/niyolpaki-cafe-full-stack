import { CurrencyPipe, DecimalPipe } from '@angular/common';
import { Component, inject } from '@angular/core';
import { FormArray, FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MAT_DIALOG_DATA, MatDialog, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { InventoryItem, Recipe } from '../../models/ops.models';
import { OperationsEngineService } from '../../services/operations-engine.service';
import { apiErrorMessage } from '../../utils/api-error';

interface RecipeDialogData {
  recipe: Recipe;
  inventory: InventoryItem[];
}

@Component({
  selector: 'app-recipe-dialog',
  imports: [ReactiveFormsModule, MatDialogModule, MatFormFieldModule, MatInputModule, MatSelectModule, MatButtonModule],
  template: `
    <h2 mat-dialog-title>{{ data.recipe.menuDrinkName }}</h2>
    <mat-dialog-content>
      <form [formGroup]="form" id="recipe-form" (ngSubmit)="save()">
        <mat-form-field class="full-width" appearance="outline">
          <mat-label>Método de extracción</mat-label>
          <input matInput formControlName="extractionMethod" />
        </mat-form-field>
        <mat-form-field class="full-width" appearance="outline">
          <mat-label>Preparación</mat-label>
          <textarea matInput rows="4" formControlName="preparationSteps"></textarea>
        </mat-form-field>
        <mat-form-field class="full-width" appearance="outline">
          <mat-label>Latte art y técnica</mat-label>
          <textarea matInput rows="3" formControlName="latteArtNotes"></textarea>
        </mat-form-field>
        <div formArrayName="ingredients">
          @for (group of ingredients.controls; track $index) {
            <div [formGroupName]="$index" class="toolbar-row">
              <mat-form-field appearance="outline" style="flex: 1">
                <mat-label>Insumo</mat-label>
                <mat-select formControlName="inventoryItemId">
                  @for (item of data.inventory; track item.id) {
                    <mat-option [value]="item.id">{{ item.name }} ({{ item.unit }})</mat-option>
                  }
                </mat-select>
              </mat-form-field>
              <mat-form-field appearance="outline" style="width: 140px">
                <mat-label>Cantidad</mat-label>
                <input matInput type="number" formControlName="quantity" />
              </mat-form-field>
              <button mat-button type="button" (click)="remove($index)">Quitar</button>
            </div>
          }
        </div>
        <button mat-stroked-button type="button" (click)="add()">Agregar insumo</button>
      </form>
    </mat-dialog-content>
    <mat-dialog-actions align="end">
      <button mat-button type="button" (click)="ref.close()">Cerrar</button>
      <button mat-flat-button color="primary" type="submit" form="recipe-form" [disabled]="form.invalid">Guardar receta</button>
    </mat-dialog-actions>
  `,
})
export class RecipeDialogComponent {
  readonly ref = inject(MatDialogRef<RecipeDialogComponent>);
  readonly data = inject<RecipeDialogData>(MAT_DIALOG_DATA);
  private readonly formBuilder = inject(FormBuilder);
  readonly form = this.formBuilder.nonNullable.group({
    extractionMethod: [this.data.recipe.extractionMethod, Validators.required],
    preparationSteps: [this.data.recipe.preparationSteps, Validators.required],
    latteArtNotes: [this.data.recipe.latteArtNotes ?? ''],
    ingredients: this.formBuilder.array(
      this.data.recipe.ingredients.map((line) => this.line(line.inventoryItemId, line.quantity)),
    ),
  });

  get ingredients(): FormArray {
    return this.form.controls.ingredients;
  }

  add(): void {
    const first = this.data.inventory[0];
    this.ingredients.push(this.line(first?.id ?? 0, 1));
  }

  remove(index: number): void {
    this.ingredients.removeAt(index);
  }

  save(): void {
    if (this.form.invalid) {
      return;
    }
    const value = this.form.getRawValue();
    this.ref.close({
      menuDrinkId: this.data.recipe.menuDrinkId,
      extractionMethod: value.extractionMethod,
      preparationSteps: value.preparationSteps,
      latteArtNotes: value.latteArtNotes,
      ingredients: value.ingredients.map((line) => ({
        inventoryItemId: Number(line.inventoryItemId),
        quantity: Number(line.quantity),
      })),
    });
  }

  private line(inventoryItemId: number, quantity: number) {
    return this.formBuilder.nonNullable.group({
      inventoryItemId: [inventoryItemId, Validators.required],
      quantity: [quantity, Validators.required],
    });
  }
}

@Component({
  selector: 'app-recipes',
  imports: [MatCardModule, MatButtonModule, MatSnackBarModule, CurrencyPipe, DecimalPipe],
  template: `
    <div class="page-heading">
      <div>
        <h1>Calidad y preparación</h1>
        <p>Método de extracción, pasos del espresso y la técnica de latte art.</p>
      </div>
    </div>
    @if (error) {
      <p>{{ error }}</p>
    }
    <div class="catalog-grid">
      @for (recipe of recipes; track recipe.id) {
        <mat-card class="cardWithShadow">
          <mat-card-content>
            <h2>{{ recipe.menuDrinkName }}</h2>
            <p style="margin-top: 8px"><strong>Extracción.</strong> {{ recipe.extractionMethod }}</p>
            <p style="margin-top: 8px; white-space: pre-line">{{ recipe.preparationSteps }}</p>
            @if (recipe.latteArtNotes) {
              <p style="margin-top: 8px"><strong>Latte art.</strong> {{ recipe.latteArtNotes }}</p>
            }
            <p class="muted" style="margin-top: 10px">
              Costo por taza {{ recipe.costPerServing | currency: 'MXN' }} ·
              {{ recipe.ingredients.length }} insumos
            </p>
            <ul>
              @for (line of recipe.ingredients; track line.inventoryItemId) {
                <li>{{ line.quantity | number: '1.0-3' }} {{ line.unit }} de {{ line.name }}</li>
              }
            </ul>
            <button mat-button type="button" (click)="open(recipe)">Editar receta</button>
          </mat-card-content>
        </mat-card>
      }
    </div>
  `,
})
export class RecipesComponent {
  private readonly operations = inject(OperationsEngineService);
  private readonly dialog = inject(MatDialog);
  private readonly snackBar = inject(MatSnackBar);
  recipes: Recipe[] = [];
  inventory: InventoryItem[] = [];
  error = '';

  constructor() {
    this.reload();
    this.operations.inventory().subscribe({
      next: (items) => {
        this.inventory = items.filter((item) => item.active);
      },
    });
  }

  open(recipe: Recipe): void {
    this.dialog
      .open(RecipeDialogComponent, { width: '720px', data: { recipe, inventory: this.inventory } })
      .afterClosed()
      .subscribe((body) => {
        if (!body) {
          return;
        }
        this.operations.saveRecipe(body).subscribe({
          next: () => {
            this.snackBar.open('Receta guardada', 'Cerrar', { duration: 2500 });
            this.reload();
          },
          error: (error: unknown) => this.snackBar.open(apiErrorMessage(error), 'Cerrar', { duration: 4000 }),
        });
      });
  }

  private reload(): void {
    this.operations.recipes().subscribe({
      next: (recipes) => {
        this.recipes = recipes;
        this.error = '';
      },
      error: (error: unknown) => {
        this.error = apiErrorMessage(error);
      },
    });
  }
}
