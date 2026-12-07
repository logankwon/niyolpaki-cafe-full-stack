import { FilledSchema } from './api.models';

export type InventoryItem = FilledSchema<'InventoryItemView'>;
export type MenuDrink = FilledSchema<'MenuDrinkView'>;
export type RecipeIngredient = FilledSchema<'IngredientView'>;
export type Recipe = FilledSchema<'RecipeView'>;
export type OrderLine = FilledSchema<'LineView'>;
export type SalesOrder = FilledSchema<'OrderView'>;
export type FinanceIndicator = FilledSchema<'FinanceIndicator'>;
export type FinanceReport = FilledSchema<'FinanceReport'>;
export type FixedExpense = FilledSchema<'FixedExpenseView'>;

export interface SupplyPurchase {
  id: number;
  packQuantity: number;
  description: string;
  category: string;
  unitCost: number;
  amount: number;
  purchasedOn: string;
  storeName: string;
  discountNote: string | null;
  finalCost: number;
  realPrice: number;
  pieces: number;
  pieceCost: number;
}

export interface StaffMember {
  id: number;
  username: string;
  fullName: string;
  role: 'ADMIN' | 'GERENTE' | 'CAJERO' | 'BARISTA';
  active: boolean;
}

export interface PreparationMaterial {
  id: number;
  code: string;
  name: string;
  category: string;
  purchaseUnit: string;
  purchaseAmount: number;
  purchasePrice: number;
  usageCost: number;
  usageUnit: string;
}
