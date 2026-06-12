import client from './client';
import type { RecurringTransaction, RecurringTransactionInput } from '../types';

export async function getRecurring(): Promise<RecurringTransaction[]> {
  const { data } = await client.get<RecurringTransaction[]>('/recurring');
  return data;
}

export async function createRecurring(input: RecurringTransactionInput): Promise<RecurringTransaction> {
  const { data } = await client.post<RecurringTransaction>('/recurring', input);
  return data;
}

export async function updateRecurring(id: number, input: RecurringTransactionInput): Promise<RecurringTransaction> {
  const { data } = await client.put<RecurringTransaction>(`/recurring/${id}`, input);
  return data;
}

export async function deleteRecurring(id: number): Promise<void> {
  await client.delete(`/recurring/${id}`);
}
