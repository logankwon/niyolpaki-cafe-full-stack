import { Component, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { LoginEngineService } from '../../services/login-engine.service';
import { apiErrorMessage } from '../../utils/api-error';

@Component({
  selector: 'app-side-login',
  imports: [ReactiveFormsModule, MatCardModule, MatFormFieldModule, MatInputModule, MatButtonModule],
  template: `
    <section class="login-shell">
      <div class="login-brand">
        <p>Portal de operación</p>
        <h1>Niyolpaki Café</h1>
        <p>
          Inventario, carta, recetas, pedidos y los márgenes del día. El acceso depende del rol:
          administración, gerencia, caja o barra.
        </p>
      </div>
      <div class="login-panel">
        <mat-card class="cardWithShadow" style="width: min(420px, 100%)">
          <mat-card-content>
            <h2>Ingresar</h2>
            <p class="muted" style="margin: 6px 0 18px">Usa tu usuario de personal.</p>
            <form [formGroup]="form" (ngSubmit)="submit()">
              <mat-form-field class="full-width" appearance="outline">
                <mat-label>Usuario</mat-label>
                <input matInput formControlName="username" autocomplete="username" />
              </mat-form-field>
              <mat-form-field class="full-width" appearance="outline">
                <mat-label>Contraseña</mat-label>
                <input matInput type="password" formControlName="password" autocomplete="current-password" />
              </mat-form-field>
              @if (error) {
                <p style="color: #ba1a1a">{{ error }}</p>
              }
              <button mat-flat-button color="primary" class="full-width" type="submit" [disabled]="form.invalid || busy">
                Entrar
              </button>
            </form>
            <div class="demo-users">
              Local: admin / Admin123* · gerente / Gerente123* · cajero / Cajero123* · barista / Barista123*
            </div>
          </mat-card-content>
        </mat-card>
      </div>
    </section>
  `,
})
export class SideLoginComponent {
  private readonly formBuilder = inject(FormBuilder);
  private readonly login = inject(LoginEngineService);
  private readonly router = inject(Router);
  busy = false;
  error = '';
  readonly form = this.formBuilder.nonNullable.group({
    username: ['', Validators.required],
    password: ['', Validators.required],
  });

  submit(): void {
    if (this.form.invalid) {
      return;
    }
    this.busy = true;
    this.error = '';
    const value = this.form.getRawValue();
    this.login.login(value.username, value.password).subscribe({
      next: () => void this.router.navigate(['/starter']),
      error: (error: unknown) => {
        this.busy = false;
        this.error = apiErrorMessage(error);
      },
    });
  }
}
