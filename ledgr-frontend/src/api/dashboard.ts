import client from './client';
import type { DashboardData } from '../types';

export async function getDashboard(month?: number, year?: number): Promise<DashboardData> {
  const params: Record<string, number> = {};
  if (month) params.month = month;
  if (year) params.year = year;
  const { data } = await client.get<DashboardData>('/dashboard', { params });
  return data;
}
