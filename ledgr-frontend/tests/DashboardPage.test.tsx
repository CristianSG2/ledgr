import { render, screen } from '@testing-library/react';
import { getDashboard } from '../src/api/dashboard';
import DashboardPage from '../src/pages/DashboardPage';
import type { DashboardData } from '../src/types';

vi.mock('../src/api/dashboard');

const dashboardData: DashboardData = {
  totalIncome: 900.5,
  totalExpenses: 320.25,
  balance: 580.25,
  spendingByCategory: [
    {
      categoryId: 1,
      categoryName: 'Alimentación',
      categoryIcon: '🛒',
      categoryColor: '#34d399',
      spent: 240,
      limit: 300,
      percentage: 80,
    },
    {
      categoryId: 2,
      categoryName: 'Ocio',
      categoryIcon: '🎮',
      categoryColor: '#a78bfa',
      spent: 80.25,
      limit: null,
      percentage: null,
    },
  ],
  recentTransactions: [
    {
      id: 1,
      categoryId: 1,
      categoryName: 'Alimentación',
      categoryIcon: '🛒',
      categoryColor: '#34d399',
      amount: 45.6,
      type: 'EXPENSE',
      description: 'Supermercado',
      date: '2026-06-10',
    },
    {
      id: 2,
      categoryId: 3,
      categoryName: 'Sueldo',
      categoryIcon: '💼',
      categoryColor: '#6ee7b7',
      amount: 900.5,
      type: 'INCOME',
      description: 'Nómina',
      date: '2026-06-01',
    },
  ],
  monthlyEvolution: [
    { month: 5, year: 2026, label: '2026-05', income: 800, expenses: 500 },
    { month: 6, year: 2026, label: '2026-06', income: 900.5, expenses: 320.25 },
  ],
  budgetAlerts: [
    {
      categoryId: 1,
      categoryName: 'Alimentación',
      spent: 240,
      limit: 300,
      percentage: 80,
      status: 'WARNING',
    },
  ],
};

describe('DashboardPage', () => {
  beforeEach(() => {
    vi.mocked(getDashboard).mockResolvedValue(dashboardData);
  });

  it('renders the three summary metric cards', async () => {
    render(<DashboardPage />);

    expect(await screen.findByText('Ingresos del mes')).toBeInTheDocument();
    expect(screen.getByText('Gastos del mes')).toBeInTheDocument();
    expect(screen.getByText('Balance')).toBeInTheDocument();

    const metricValue = (label: string) =>
      screen.getByText(label).closest('.metric-card')!.querySelector('.metric-value')!;
    expect(metricValue('Ingresos del mes')).toHaveTextContent('900,50');
    expect(metricValue('Gastos del mes')).toHaveTextContent('320,25');
    expect(metricValue('Balance')).toHaveTextContent('580,25');
  });

  it('renders budget progress only for budgeted categories', async () => {
    render(<DashboardPage />);

    expect(await screen.findByText('Presupuestos')).toBeInTheDocument();
    // Alimentación has a budget (80%), Ocio does not
    expect(screen.getByText('80%')).toBeInTheDocument();
    const budgetSection = screen.getByText('Presupuestos').closest('.card')!;
    expect(budgetSection).toHaveTextContent('Alimentación');
    expect(budgetSection).not.toHaveTextContent('Ocio');
  });

  it('renders the recent transactions with signed amounts', async () => {
    render(<DashboardPage />);

    expect(await screen.findByText('Últimos movimientos')).toBeInTheDocument();
    expect(screen.getByText('Supermercado')).toBeInTheDocument();
    expect(screen.getByText('Nómina')).toBeInTheDocument();
    expect(screen.getByText(/−.*45,60/)).toBeInTheDocument();
    expect(screen.getByText(/\+.*900,50/)).toBeInTheDocument();
  });

  it('shows an error banner when the API fails', async () => {
    vi.mocked(getDashboard).mockRejectedValue(new Error('boom'));
    render(<DashboardPage />);

    expect(await screen.findByRole('alert')).toBeInTheDocument();
  });
});
