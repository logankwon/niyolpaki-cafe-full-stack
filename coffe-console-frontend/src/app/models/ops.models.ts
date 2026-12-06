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
