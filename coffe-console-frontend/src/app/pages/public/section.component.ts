import { CurrencyPipe } from '@angular/common';
import { Component, inject } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { Observable } from 'rxjs';
import { CatalogEngineService } from '../../services/catalog-engine.service';
import { apiErrorMessage } from '../../utils/api-error';

interface CardItem {
  title: string;
  text: string;
  meta: string;
  price: number | null;
  categoryLabel: string;
}

@Component({
  selector: 'app-section',
  imports: [MatCardModule, CurrencyPipe],
  template: `
    <div [class]="'scene ' + sceneClass">
    <div class="page-heading">
      <div>
        <h1>{{ title }}</h1>
        <p>{{ lead }}</p>
      </div>
    </div>
    @if (error) {
      <mat-card class="cardWithShadow"><mat-card-content>{{ error }}</mat-card-content></mat-card>
    }
    @for (group of groups; track group.label) {
      <section class="group-block">
        <h2>{{ group.label }}</h2>
        <div class="catalog-grid">
          @for (card of group.cards; track card.title) {
            <mat-card class="cardWithShadow">
              <mat-card-content>
                <h3>{{ card.title }}</h3>
                <p style="margin-top: 8px; line-height: 1.5">{{ card.text }}</p>
                @if (card.meta) {
                  <p class="muted" style="margin-top: 8px">{{ card.meta }}</p>
                }
                @if (card.price !== null) {
                  <p class="price" style="margin-top: 12px">{{ card.price | currency: 'MXN' }}</p>
                }
              </mat-card-content>
            </mat-card>
          }
        </div>
      </section>
    }
    </div>
  `,
})
export class SectionComponent {
  private readonly route = inject(ActivatedRoute);
  private readonly catalog = inject(CatalogEngineService);
  title = '';
  lead = '';
  error = '';
  sceneClass = 'scene-cafe';
  groups: { label: string; cards: CardItem[] }[] = [];

  constructor() {
    const data = this.route.snapshot.data;
    this.title = data['title'] as string;
    this.lead = data['lead'] as string;
    const source = data['source'] as string;
    if (source === 'foods') {
      this.sceneClass = 'scene-vitrina';
    } else if (source === 'products') {
      this.sceneClass = 'scene-shelves';
    }
    this.load(data['source'] as string).subscribe({
      next: (cards) => {
        const grouped = new Map<string, CardItem[]>();
        for (const card of cards) {
          const list = grouped.get(card.categoryLabel) ?? [];
          list.push(card);
          grouped.set(card.categoryLabel, list);
        }
        this.groups = [...grouped.entries()].map(([label, items]) => ({ label, cards: items }));
      },
      error: (error: unknown) => {
        this.error = apiErrorMessage(error);
      },
    });
  }

  private load(source: string): Observable<CardItem[]> {
    if (source === 'foods') {
      return new Observable((subscriber) => {
        this.catalog.foods().subscribe({
          next: (items) =>
            subscriber.next(
              items.map((item) => ({
                title: item.name,
                text: item.description,
                meta: item.pairsWith ? `Se acompaña con ${item.pairsWith}` : '',
                price: item.price,
                categoryLabel: item.categoryLabel,
              })),
            ),
          error: (error) => subscriber.error(error),
          complete: () => subscriber.complete(),
        });
      });
    }
    if (source === 'products') {
      return new Observable((subscriber) => {
        this.catalog.products().subscribe({
          next: (items) =>
            subscriber.next(
              items.map((item) => ({
                title: item.name,
                text: item.description,
                meta: '',
                price: item.price,
                categoryLabel: item.categoryLabel,
              })),
            ),
          error: (error) => subscriber.error(error),
          complete: () => subscriber.complete(),
        });
      });
    }
    if (source === 'identity') {
      return new Observable((subscriber) => {
        this.catalog.identity().subscribe({
          next: (items) =>
            subscriber.next(
              items.map((item) => ({
                title: item.title,
                text: item.body,
                meta: [item.region, item.summary].filter(Boolean).join(' · '),
                price: null,
                categoryLabel: item.categoryLabel,
              })),
            ),
          error: (error) => subscriber.error(error),
          complete: () => subscriber.complete(),
        });
      });
    }
    return new Observable((subscriber) => {
      this.catalog.specialties().subscribe({
        next: (items) =>
          subscriber.next(
            items.map((item) => ({
              title: item.name,
              text: item.description,
              meta: [item.region, item.tastingNotes].filter(Boolean).join(' · '),
              price: item.price,
              categoryLabel: item.categoryLabel,
            })),
          ),
        error: (error) => subscriber.error(error),
        complete: () => subscriber.complete(),
      });
    });
  }
}
