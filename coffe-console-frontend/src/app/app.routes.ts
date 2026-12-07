import { Routes } from '@angular/router';
import { authGuard, moduleGuard, staffMatch } from './auth.guard';

export const routes: Routes = [
  {
    path: 'authentication',
    loadComponent: () => import('./layouts/blank/blank.component').then((m) => m.BlankComponent),
    children: [
      {
        path: 'login',
        loadComponent: () =>
          import('./pages/authentication/side-login.component').then((m) => m.SideLoginComponent),
        data: { title: 'Ingresar' },
      },
      { path: '', pathMatch: 'full', redirectTo: 'login' },
    ],
  },
  {
    path: '',
    canMatch: [staffMatch],
    canActivate: [authGuard],
    loadComponent: () => import('./layouts/full/full.component').then((m) => m.FullComponent),
    children: [
      {
        path: 'starter',
        loadComponent: () => import('./pages/starter/starter.component').then((m) => m.StarterComponent),
        data: { title: 'Inicio', urls: [{ title: 'Portal' }, { title: 'Inicio' }] },
      },
      {
        path: 'inventario',
        canActivate: [moduleGuard],
        loadComponent: () => import('./pages/inventory/inventory.component').then((m) => m.InventoryComponent),
        data: {
          title: 'Inventario',
          module: 'INVENTARIO',
          urls: [{ title: 'Portal', url: '/starter' }, { title: 'Inventario' }],
        },
      },
      {
        path: 'insumos',
        canActivate: [moduleGuard],
        loadComponent: () => import('./pages/supplies/supplies.component').then((m) => m.SuppliesComponent),
        data: {
          title: 'Insumos',
          module: 'INSUMOS',
          urls: [{ title: 'Portal', url: '/starter' }, { title: 'Insumos' }],
        },
      },
      {
        path: 'carta',
        canActivate: [moduleGuard],
        loadComponent: () => import('./pages/menu/menu.component').then((m) => m.MenuComponent),
        data: {
          title: 'Menú',
          module: 'CARTA',
          urls: [{ title: 'Portal', url: '/starter' }, { title: 'Menú' }],
        },
      },
      {
        path: 'recetas',
        canActivate: [moduleGuard],
        loadComponent: () => import('./pages/recipes/recipes.component').then((m) => m.RecipesComponent),
        data: {
          title: 'Recetas',
          module: 'RECETAS',
          urls: [{ title: 'Portal', url: '/starter' }, { title: 'Recetas' }],
        },
      },
      {
        path: 'pedidos',
        canActivate: [moduleGuard],
        loadComponent: () => import('./pages/orders/orders.component').then((m) => m.OrdersComponent),
        data: {
          title: 'Pedidos y ventas',
          module: 'PEDIDOS',
          urls: [{ title: 'Portal', url: '/starter' }, { title: 'Pedidos' }],
        },
      },
      {
        path: 'personal',
        canActivate: [moduleGuard],
        loadComponent: () => import('./pages/staff/staff.component').then((m) => m.StaffComponent),
        data: {
          title: 'Personal',
          module: 'PERSONAL',
          urls: [{ title: 'Portal', url: '/starter' }, { title: 'Personal' }],
        },
      },
      {
        path: 'finanzas',
        canActivate: [moduleGuard],
        loadComponent: () => import('./pages/finance/finance.component').then((m) => m.FinanceComponent),
        data: {
          title: 'Indicadores financieros',
          module: 'FINANZAS',
          urls: [{ title: 'Portal', url: '/starter' }, { title: 'Finanzas' }],
        },
      },
    ],
  },
  {
    path: '',
    loadComponent: () => import('./layouts/public/public-layout.component').then((m) => m.PublicLayoutComponent),
    children: [
      {
        path: '',
        loadComponent: () => import('./pages/public/home.component').then((m) => m.HomeComponent),
      },
      {
        path: 'especialidad',
        loadComponent: () => import('./pages/public/section.component').then((m) => m.SectionComponent),
        data: {
          source: 'specialty',
          title: 'Nuestra especialidad: el café',
          lead: 'Olla tradicional, especialidad y orígenes mexicanos.',
        },
      },
      {
        path: 'alimentos',
        loadComponent: () => import('./pages/public/section.component').then((m) => m.SectionComponent),
        data: {
          source: 'foods',
          title: 'Menú de alimentos y snacks',
          lead: 'Mini pasteles, empanadas y promociones para acompañar la taza.',
        },
      },
      {
        path: 'productos',
        loadComponent: () => import('./pages/public/section.component').then((m) => m.SectionComponent),
        data: {
          source: 'products',
          title: 'Productos complementarios',
          lead: 'Miel, chocolate, café para llevar a casa y piezas de alfarería.',
        },
      },
      {
        path: 'identidad',
        loadComponent: () => import('./pages/public/section.component').then((m) => m.SectionComponent),
        data: {
          source: 'identity',
          title: 'Identidad mexicana',
          lead: 'Tradiciones, regiones productoras y la sobremesa.',
        },
      },
    ],
  },
  { path: '**', redirectTo: '' },
];
