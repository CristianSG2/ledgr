import client from './client';
import type { Transaction, TransactionInput, TransactionType } from '../types';

export interface TransactionFilters {
  month: number;
  year: number;
  categoryId?: number;
  type?: TransactionType;
}

export async function getTransactions(filters: TransactionFilters): Promise<Transaction[]> {
  const params: Record<string, string | number> = { month: filters.month, year: filters.year };
  if (filters.categoryId) params.categoryId = filters.categoryId;
  if (filters.type) params.type = filters.type;
  const { data } = await client.get<Transaction[]>('/transactions', { params });
  return data;
}

export async function createTransaction(input: TransactionInput): Promise<Transaction> {
  const { data } = await client.post<Transaction>('/transactions', input);
  return data;
}

export async function updateTransaction(id: number, input: TransactionInput): Promise<Transaction> {
  const { data } = await client.put<Transaction>(`/transactions/${id}`, input);
  return data;
}

export async function deleteTransaction(id: number): Promise<void> {
  await client.delete(`/transactions/${id}`);
}
