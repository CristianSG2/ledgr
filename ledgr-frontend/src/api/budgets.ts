import client from './client';
import type { Budget, BudgetInput } from '../types';

export async function getBudgets(month: number, year: number): Promise<Budget[]> {
  const { data } = await client.get<Budget[]>('/budgets', { params: { month, year } });
  return data;
}

export async function createBudget(input: BudgetInput): Promise<Budget> {
  const { data } = await client.post<Budget>('/budgets', input);
  return data;
}

export async function updateBudget(id: number, input: BudgetInput): Promise<Budget> {
  const { data } = await client.put<Budget>(`/budgets/${id}`, input);
  return data;
}

export async function deleteBudget(id: number): Promise<void> {
  await client.delete(`/budgets/${id}`);
}
