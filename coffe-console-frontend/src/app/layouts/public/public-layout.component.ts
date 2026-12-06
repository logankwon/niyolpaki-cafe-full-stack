import { Component } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { NgIcon } from '@ng-icons/core';

@Component({
  selector: 'app-public-layout',
  imports: [RouterOutlet, RouterLink, RouterLinkActive, MatButtonModule, NgIcon],
  template: `
    <header class="public-header">
      <a class="brand-lockup" routerLink="/" style="border: 0; height: auto; padding: 0">
        <ng-icon name="tablerCoffee" />
        <span>Niyolpaki Café</span>
      </a>
      <nav class="public-nav">
        <a routerLink="/especialidad" routerLinkActive="active">El café</a>
        <a routerLink="/alimentos" routerLinkActive="active">Alimentos</a>
        <a routerLink="/productos" routerLinkActive="active">Productos</a>
        <a routerLink="/identidad" routerLinkActive="active">Identidad</a>
        <a mat-flat-button color="primary" routerLink="/authentication/login">Acceso personal</a>
      </nav>
    </header>
    <main class="boxed">
      <router-outlet />
    </main>
  `,
})
export class PublicLayoutComponent {}
