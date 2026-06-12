export type TransactionType = 'INCOME' | 'EXPENSE';

export interface User {
  id: number;
  name: string;
  email: string;
  createdAt: string;
}

export interface AuthResponse {
  token: string;
  user: User;
}

export interface Category {
  id: number;
  name: string;
  icon: string;
  color: string;
  type: TransactionType;
  system: boolean;
}

export interface Transaction {
  id: number;
  categoryId: number;
  categoryName: string;
  categoryIcon: string;
  categoryColor: string;
  amount: number;
  type: TransactionType;
  description: string | null;
  date: string;
}

export interface TransactionInput {
  categoryId: number;
  amount: number;
  type: TransactionType;
  description: string;
  date: string;
}

export interface Budget {
  id: number;
  categoryId: number;
  categoryName: string;
  categoryIcon: string;
  categoryColor: string;
  limitAmount: number;
  month: number;
  year: number;
  currentSpend: number;
  percentage: number;
}

export interface BudgetInput {
  categoryId: number;
  limitAmount: number;
  month: number;
  year: number;
}

export interface RecurringTransaction {
  id: number;
  categoryId: number;
  categoryName: string;
  categoryIcon: string;
  categoryColor: string;
  amount: number;
  type: TransactionType;
  description: string | null;
  dayOfMonth: number;
  active: boolean;
}

export interface RecurringTransactionInput {
  categoryId: number;
  amount: number;
  type: TransactionType;
  description: string;
  dayOfMonth: number;
  active: boolean;
}

export interface CategorySpend {
  categoryId: number;
  categoryName: string;
  categoryIcon: string;
  categoryColor: string;
  spent: number;
  limit: number | null;
  percentage: number | null;
}

export interface MonthlyPoint {
  month: number;
  year: number;
  label: string;
  income: number;
  expenses: number;
}

export interface BudgetAlert {
  categoryId: number;
  categoryName: string;
  spent: number;
  limit: number;
  percentage: number;
  status: 'WARNING' | 'EXCEEDED';
}

export interface DashboardData {
  totalIncome: number;
  totalExpenses: number;
  balance: number;
  spendingByCategory: CategorySpend[];
  recentTransactions: Transaction[];
  monthlyEvolution: MonthlyPoint[];
  budgetAlerts: BudgetAlert[];
}
