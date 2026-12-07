import { CurrencyPipe } from '@angular/common';
import { Component, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { forkJoin } from 'rxjs';
import { CatalogEngineService } from '../../services/catalog-engine.service';
import { apiErrorMessage } from '../../utils/api-error';

@Component({
  selector: 'app-home',
  imports: [RouterLink, MatCardModule],
  template: `
    <div class="scene scene-cafe">
    <section class="hero">
      <p>Café mexicano de barra y de casa</p>
      <h1>Niyolpaki Café</h1>
      <p>
        La olla de barro abre la carta. Después vienen el espresso de altura, el snack para acompañar
        y lo que te llevas: grano, miel o una taza hecha a mano.
      </p>
    </section>
    @if (error) {
      <mat-card class="cardWithShadow"><mat-card-content>{{ error }}</mat-card-content></mat-card>
    }
    <div class="catalog-grid">
      @for (section of sections; track section.route) {
        <a [routerLink]="section.route" style="text-decoration: none; color: inherit">
          <mat-card class="cardWithShadow">
            <mat-card-content>
              <p class="muted">{{ section.kicker }}</p>
              <h2 style="margin: 8px 0">{{ section.title }}</h2>
              <p>{{ section.text }}</p>
              @if (section.preview) {
                <p class="price" style="margin-top: 12px">{{ section.preview }}</p>
              }
            </mat-card-content>
          </mat-card>
        </a>
      }
    </div>
    </div>
  `,
})
export class HomeComponent {
  private readonly catalog = inject(CatalogEngineService);
  error = '';
  readonly sections = [
    {
      route: '/especialidad',
      kicker: '01',
      title: 'Nuestra especialidad: el café',
      text: 'Café de olla, de especialidad y de regiones mexicanas.',
      preview: '',
    },
    {
      route: '/alimentos',
      kicker: '02',
      title: 'Alimentos y snacks',
      text: 'Mini pasteles, empanadas y promociones con café.',
      preview: '',
    },
    {
      route: '/productos',
      kicker: '03',
      title: 'Productos complementarios',
      text: 'Miel, chocolate, grano y utensilios artesanales.',
      preview: '',
    },
    {
      route: '/identidad',
      kicker: '04',
      title: 'Identidad mexicana',
      text: 'Tradiciones cafetaleras, regiones y sobremesa.',
      preview: '',
    },
  ];

  constructor() {
    forkJoin({
      specialty: this.catalog.specialties(),
      foods: this.catalog.foods(),
      products: this.catalog.products(),
      identity: this.catalog.identity(),
    }).subscribe({
      next: (data) => {
        this.sections[0].preview = data.specialty[0] ? `${data.specialty[0].name}` : '';
        this.sections[1].preview = data.foods[0] ? data.foods[0].name : '';
        this.sections[2].preview = data.products[0]
          ? new CurrencyPipe('es-MX').transform(data.products[0].price, 'MXN') ?? ''
          : '';
        this.sections[3].preview = data.identity[0] ? data.identity[0].title : '';
      },
      error: (error: unknown) => {
        this.error = apiErrorMessage(error);
      },
    });
  }
}
