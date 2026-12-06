import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable, map } from 'rxjs';
import { environment } from '../../environments/environment';
import { Schemas } from '../models/api.models';
import { FoodItem, IdentityItem, ProductItem, SpecialtyItem } from '../models/catalog.models';

@Injectable({ providedIn: 'root' })
export class CatalogEngineService {
  constructor(private http: HttpClient) {}

  specialties(): Observable<SpecialtyItem[]> {
    return this.list<Schemas['ApiEnvelopeListSpecialtyView'], SpecialtyItem>('/public/specialty');
  }

  foods(): Observable<FoodItem[]> {
    return this.list<Schemas['ApiEnvelopeListFoodView'], FoodItem>('/public/foods');
  }

  products(): Observable<ProductItem[]> {
    return this.list<Schemas['ApiEnvelopeListProductView'], ProductItem>('/public/products');
  }

  identity(): Observable<IdentityItem[]> {
    return this.list<Schemas['ApiEnvelopeListIdentityView'], IdentityItem>('/public/identity');
  }

  private list<E extends { data?: unknown }, T>(path: string): Observable<T[]> {
    return this.http.get<E>(`${environment.baseUrl}${path}`).pipe(map((response) => (response.data ?? []) as T[]));
  }
}
