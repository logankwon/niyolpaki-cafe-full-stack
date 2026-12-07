import { Component, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatDialog, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { StaffMember } from '../../models/ops.models';
import { OperationsEngineService } from '../../services/operations-engine.service';
import { SessionService } from '../../services/session.service';
import { apiErrorMessage } from '../../utils/api-error';

const ROLES: { value: StaffMember['role']; label: string }[] = [
  { value: 'ADMIN', label: 'Administración' },
  { value: 'GERENTE', label: 'Gerencia' },
  { value: 'CAJERO', label: 'Caja' },
  { value: 'BARISTA', label: 'Barra' },
];

@Component({
  selector: 'app-staff-form-dialog',
  imports: [ReactiveFormsModule, MatDialogModule, MatFormFieldModule, MatInputModule, MatSelectModule, MatButtonModule],
  template: `
    <h2 mat-dialog-title>Nuevo usuario</h2>
    <mat-dialog-content>
      <form [formGroup]="form" id="staff-form" (ngSubmit)="save()">
        <mat-form-field class="full-width" appearance="outline">
          <mat-label>Nombre</mat-label>
          <input matInput formControlName="fullName" />
        </mat-form-field>
        <mat-form-field class="full-width" appearance="outline">
          <mat-label>Usuario</mat-label>
          <input matInput formControlName="username" autocomplete="off" />
        </mat-form-field>
        <mat-form-field class="full-width" appearance="outline">
          <mat-label>Contraseña</mat-label>
          <input matInput type="password" formControlName="password" autocomplete="new-password" />
        </mat-form-field>
        <mat-form-field class="full-width" appearance="outline">
          <mat-label>Rol</mat-label>
          <mat-select formControlName="role">
            @for (role of roles; track role.value) {
              <mat-option [value]="role.value">{{ role.label }}</mat-option>
            }
          </mat-select>
        </mat-form-field>
      </form>
    </mat-dialog-content>
    <mat-dialog-actions align="end">
      <button mat-button type="button" (click)="ref.close()">Cancelar</button>
      <button mat-flat-button color="primary" type="submit" form="staff-form" [disabled]="form.invalid">Guardar</button>
    </mat-dialog-actions>
  `,
})
export class StaffFormDialogComponent {
  readonly ref = inject(MatDialogRef<StaffFormDialogComponent, StaffMemberRequestBody | undefined>);
  readonly roles = ROLES;
  private readonly formBuilder = inject(FormBuilder);
  readonly form = this.formBuilder.nonNullable.group({
    fullName: ['', Validators.required],
    username: ['', [Validators.required, Validators.pattern(/^[A-Za-z0-9._-]+$/)]],
    password: ['', [Validators.required, Validators.minLength(8)]],
    role: ['BARISTA' as StaffMember['role'], Validators.required],
  });

  save(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const value = this.form.getRawValue();
    this.ref.close({
      fullName: value.fullName.trim(),
      username: value.username.trim(),
      password: value.password,
      role: value.role,
    });
  }
}

interface StaffMemberRequestBody {
  fullName: string;
  username: string;
  password: string;
  role: StaffMember['role'];
}

@Component({
  selector: 'app-staff',
  imports: [MatCardModule, MatButtonModule, MatSnackBarModule],
  template: `
    <div class="page-heading">
      <div>
        <h1>Personal</h1>
        <p>Alta y baja de quienes entran a la consola.</p>
      </div>
      @if (canEdit) {
        <button mat-flat-button color="primary" type="button" (click)="openCreate()">Nuevo usuario</button>
      }
    </div>
    @if (error) {
      <p>{{ error }}</p>
    }
    <mat-card class="cardWithShadow">
      <mat-card-content>
        <table class="line-table">
          <thead>
            <tr>
              <th>Nombre</th>
              <th>Usuario</th>
              <th>Rol</th>
              <th>Estado</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            @for (member of members; track member.id) {
              <tr>
                <td>{{ member.fullName }}</td>
                <td>{{ member.username }}</td>
                <td>{{ roleLabel(member.role) }}</td>
                <td>{{ member.active ? 'Activo' : 'Baja' }}</td>
                <td>
                  @if (canEdit && member.active && member.username !== currentUsername) {
                    <button mat-button type="button" (click)="deactivate(member)">Dar de baja</button>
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
export class StaffComponent {
  private readonly operations = inject(OperationsEngineService);
  private readonly dialog = inject(MatDialog);
  private readonly snackBar = inject(MatSnackBar);
  private readonly session = inject(SessionService);
  members: StaffMember[] = [];
  error = '';
  readonly canEdit = (this.session.current()?.editable ?? []).includes('PERSONAL');
  readonly currentUsername = this.session.current()?.username ?? '';

  constructor() {
    this.reload();
  }

  roleLabel(role: StaffMember['role']): string {
    return ROLES.find((item) => item.value === role)?.label ?? role;
  }

  openCreate(): void {
    const ref = this.dialog.open(StaffFormDialogComponent, { width: '480px' });
    ref.afterClosed().subscribe((body) => {
      if (!body) {
        return;
      }
      this.operations.saveStaff(body).subscribe({
        next: () => {
          this.snackBar.open('Usuario registrado', 'Cerrar', { duration: 2500 });
          this.reload();
        },
        error: (error: unknown) => this.snackBar.open(apiErrorMessage(error), 'Cerrar', { duration: 4000 }),
      });
    });
  }

  deactivate(member: StaffMember): void {
    this.operations.deactivateStaff(member.id).subscribe({
      next: () => {
        this.snackBar.open('Usuario dado de baja', 'Cerrar', { duration: 2500 });
        this.reload();
      },
      error: (error: unknown) => this.snackBar.open(apiErrorMessage(error), 'Cerrar', { duration: 4000 }),
    });
  }

  private reload(): void {
    this.operations.staff().subscribe({
      next: (items) => {
        this.members = items;
        this.error = '';
      },
      error: (error: unknown) => {
        this.error = apiErrorMessage(error);
      },
    });
  }
}
