import client from './client';
import type { Category, TransactionType } from '../types';

export interface CategoryInput {
  name: string;
  icon: string;
  color: string;
  type: TransactionType;
}

export async function getCategories(): Promise<Category[]> {
  const { data } = await client.get<Category[]>('/categories');
  return data;
}

export async function createCategory(input: CategoryInput): Promise<Category> {
  const { data } = await client.post<Category>('/categories', input);
  return data;
}

export async function updateCategory(id: number, input: CategoryInput): Promise<Category> {
  const { data } = await client.put<Category>(`/categories/${id}`, input);
  return data;
}

export async function deleteCategory(id: number): Promise<void> {
  await client.delete(`/categories/${id}`);
}
