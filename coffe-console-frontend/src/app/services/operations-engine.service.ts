import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable, map } from 'rxjs';
import { environment } from '../../environments/environment';
import { Schemas } from '../models/api.models';
import {
  FinanceReport,
  FixedExpense,
  InventoryItem,
  MenuDrink,
  PreparationMaterial,
  Recipe,
  SalesOrder,
  StaffMember,
  SupplyPurchase,
} from '../models/ops.models';

@Injectable({ providedIn: 'root' })
export class OperationsEngineService {
  constructor(private http: HttpClient) {}

  staff(): Observable<StaffMember[]> {
    return this.envelope<StaffMember[]>('/staff');
  }

  saveStaff(body: unknown): Observable<StaffMember> {
    return this.save<StaffMember>('/staff', body);
  }

  deactivateStaff(id: number): Observable<void> {
    return this.remove(`/staff/${id}`);
  }

  purchases(): Observable<SupplyPurchase[]> {
    return this.envelope<SupplyPurchase[]>('/supplies/purchases');
  }

  savePurchase(body: unknown, id?: number): Observable<SupplyPurchase> {
    return this.save<SupplyPurchase>('/supplies/purchases', body, id);
  }

  deletePurchase(id: number): Observable<void> {
    return this.remove(`/supplies/purchases/${id}`);
  }

  materials(): Observable<PreparationMaterial[]> {
    return this.envelope<PreparationMaterial[]>('/supplies/materials');
  }

  saveMaterial(body: unknown, id?: number): Observable<PreparationMaterial> {
    return this.save<PreparationMaterial>('/supplies/materials', body, id);
  }

  deleteMaterial(id: number): Observable<void> {
    return this.remove(`/supplies/materials/${id}`);
  }

  inventory(): Observable<InventoryItem[]> {
    return this.list<Schemas['ApiEnvelopeListInventoryItemView'], InventoryItem>('/inventory');
  }

  saveInventory(body: unknown, id?: number): Observable<InventoryItem> {
    const url = `${environment.baseUrl}/inventory`;
    const request = id
      ? this.http.put<Schemas['ApiEnvelopeInventoryItemView']>(`${url}/${id}`, body)
      : this.http.post<Schemas['ApiEnvelopeInventoryItemView']>(url, body);
    return request.pipe(map((response) => response.data as InventoryItem));
  }

  menu(availableOnly = false): Observable<MenuDrink[]> {
    return this.list<Schemas['ApiEnvelopeListMenuDrinkView'], MenuDrink>(`/menu?availableOnly=${availableOnly}`);
  }

  saveMenu(body: unknown, id?: number): Observable<MenuDrink> {
    const url = `${environment.baseUrl}/menu`;
    const request = id
      ? this.http.put<Schemas['ApiEnvelopeMenuDrinkView']>(`${url}/${id}`, body)
      : this.http.post<Schemas['ApiEnvelopeMenuDrinkView']>(url, body);
    return request.pipe(map((response) => response.data as MenuDrink));
  }

  recipes(): Observable<Recipe[]> {
    return this.list<Schemas['ApiEnvelopeListRecipeView'], Recipe>('/recipes');
  }

  saveRecipe(body: unknown): Observable<Recipe> {
    return this.http
      .post<Schemas['ApiEnvelopeRecipeView']>(`${environment.baseUrl}/recipes`, body)
      .pipe(map((response) => response.data as Recipe));
  }

  orders(from: string, to: string): Observable<SalesOrder[]> {
    return this.list<Schemas['ApiEnvelopeListOrderView'], SalesOrder>(`/orders?from=${from}&to=${to}`);
  }

  createOrder(body: unknown): Observable<SalesOrder> {
    return this.http
      .post<Schemas['ApiEnvelopeOrderView']>(`${environment.baseUrl}/orders`, body)
      .pipe(map((response) => response.data as SalesOrder));
  }

  cancelOrder(id: number): Observable<SalesOrder> {
    return this.http
      .post<Schemas['ApiEnvelopeOrderView']>(`${environment.baseUrl}/orders/${id}/cancel`, {})
      .pipe(map((response) => response.data as SalesOrder));
  }

  indicators(from: string, to: string): Observable<FinanceReport> {
    return this.http
      .get<Schemas['ApiEnvelopeFinanceReport']>(`${environment.baseUrl}/finance/indicators?from=${from}&to=${to}`)
      .pipe(map((response) => response.data as FinanceReport));
  }

  expenses(from: string, to: string): Observable<FixedExpense[]> {
    return this.list<Schemas['ApiEnvelopeListFixedExpenseView'], FixedExpense>(
      `/finance/expenses?from=${from}&to=${to}`,
    );
  }

  addExpense(body: unknown): Observable<FixedExpense> {
    return this.http
      .post<Schemas['ApiEnvelopeFixedExpenseView']>(`${environment.baseUrl}/finance/expenses`, body)
      .pipe(map((response) => response.data as FixedExpense));
  }

  private list<E extends { data?: unknown }, T>(path: string): Observable<T[]> {
    return this.http.get<E>(`${environment.baseUrl}${path}`).pipe(map((response) => (response.data ?? []) as T[]));
  }

  private envelope<T>(path: string): Observable<T> {
    return this.http
      .get<{ data?: T }>(`${environment.baseUrl}${path}`)
      .pipe(map((response) => (response.data ?? []) as T));
  }

  private save<T>(path: string, body: unknown, id?: number): Observable<T> {
    const url = `${environment.baseUrl}${path}`;
    const request = id
      ? this.http.put<{ data: T }>(`${url}/${id}`, body)
      : this.http.post<{ data: T }>(url, body);
    return request.pipe(map((response) => response.data));
  }

  private remove(path: string): Observable<void> {
    return this.http.delete(`${environment.baseUrl}${path}`).pipe(map(() => undefined));
  }
}
