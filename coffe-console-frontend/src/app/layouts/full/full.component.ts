import { Component, computed, inject, signal } from '@angular/core';
import { NavigationEnd, Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { toSignal } from '@angular/core/rxjs-interop';
import { filter, map, startWith } from 'rxjs';
import { MatButtonModule } from '@angular/material/button';
import { NgIcon } from '@ng-icons/core';
import { navItems } from '../../data/sidebar-data';
import { SessionService } from '../../services/session.service';

@Component({
  selector: 'app-full',
  imports: [RouterOutlet, RouterLink, RouterLinkActive, MatButtonModule, NgIcon],
  template: `
    <div class="app-shell" [class.collapsed]="collapsed()">
      <aside class="app-sidebar">
        <div class="brand-lockup">
          <ng-icon name="tablerCoffee" />
          <span class="brand-text">Niyolpaki</span>
        </div>
        <nav>
          @for (item of menu(); track item.route) {
            <a class="nav-link" [routerLink]="item.route" routerLinkActive="active">
              <ng-icon [name]="item.iconName" />
              <span class="nav-label">{{ item.displayName }}</span>
            </a>
          }
        </nav>
      </aside>
      <div class="app-main">
        <header class="app-header">
          <button mat-icon-button type="button" (click)="collapsed.set(!collapsed())" aria-label="Contraer menú">
            <ng-icon name="tablerMenu2" />
          </button>
          <div style="display: flex; align-items: center; gap: 12px">
            <div>
              <strong>{{ auth()?.fullName }}</strong>
              <div class="muted" style="font-size: 12px">{{ auth()?.role }}</div>
            </div>
            <button mat-stroked-button type="button" (click)="session.signOut()">
              <ng-icon name="tablerLogout" />
              Salir
            </button>
          </div>
        </header>
        <div class="boxed">
          <p class="muted" style="margin-bottom: 16px">
            @for (crumb of crumbs(); track crumb.title; let last = $last) {
              @if (crumb.url && !last) {
                <a [routerLink]="crumb.url">{{ crumb.title }}</a>
              } @else {
                <span>{{ crumb.title }}</span>
              }
              @if (!last) {
                <span> / </span>
              }
            }
          </p>
          <router-outlet />
        </div>
      </div>
    </div>
  `,
})
export class FullComponent {
  private readonly router = inject(Router);
  readonly session = inject(SessionService);
  readonly collapsed = signal(false);
  readonly auth = this.session.current;
  readonly menu = computed(() => {
    const modules = this.auth()?.modules ?? [];
    return navItems.filter((item) => item.module === null || modules.includes(item.module));
  });
  readonly crumbs = toSignal(
    this.router.events.pipe(
      filter((event) => event instanceof NavigationEnd),
      startWith(null),
      map(() => this.readCrumbs()),
    ),
    { initialValue: this.readCrumbs() },
  );

  private readCrumbs(): { title: string; url?: string }[] {
    let current = this.router.routerState.snapshot.root;
    while (current.firstChild) {
      current = current.firstChild;
    }
    return (current.data['urls'] as { title: string; url?: string }[] | undefined) ?? [];
  }
}
