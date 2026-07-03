import { useCallback, useEffect, useState } from 'react';
import { errorMessage } from '../api/client';
import { getDashboard } from '../api/dashboard';
import CategoryIcon from '../components/CategoryIcon';
import ErrorBanner from '../components/ErrorBanner';
import MetricCard from '../components/MetricCard';
import MonthPicker from '../components/MonthPicker';
import Spinner from '../components/Spinner';
import SpendingDonut from '../components/charts/SpendingDonut';
import type { CategorySpend, DashboardData } from '../types';
import { formatDate, formatMoney } from '../utils/format';

function progressClass(percentage: number): string {
  if (percentage >= 100) return 'danger';
  if (percentage >= 80) return 'warning';
  return 'ok';
}

function BudgetProgressRow({ spend }: { spend: CategorySpend }) {
  const percentage = spend.percentage ?? 0;
  const status = progressClass(percentage);
  return (
    <div style={{ marginBottom: '0.9rem' }}>
      <div className="budget-card-header">
        <span className="budget-card-title">
          <CategoryIcon icon={spend.categoryIcon} size={16} />
          {spend.categoryName}
        </span>
        <span className={`badge ${status}`}>{percentage.toFixed(0)}%</span>
      </div>
      <div className="progress-track">
        <div className={`progress-fill ${status}`} style={{ width: `${Math.min(percentage, 100)}%` }} />
      </div>
      <div className="budget-amounts">
        <span>{formatMoney(spend.spent)}</span>
        <span>de {formatMoney(spend.limit ?? 0)}</span>
      </div>
    </div>
  );
}

export default function DashboardPage() {
  const now = new Date();
  const [month, setMonth] = useState(now.getMonth() + 1);
  const [year, setYear] = useState(now.getFullYear());

  const [data, setData] = useState<DashboardData | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const load = useCallback(() => {
    setLoading(true);
    setError(null);
    getDashboard(month, year)
      .then(setData)
      .catch((err) => setError(errorMessage(err)))
      .finally(() => setLoading(false));
  }, [month, year]);

  useEffect(load, [load]);

  const budgeted = data ? data.spendingByCategory.filter((spend) => spend.limit !== null) : [];

  return (
    <>
      <div className="page-header">
        <h1>Dashboard</h1>
        <MonthPicker
          month={month}
          year={year}
          onChange={(nextMonth, nextYear) => {
            setMonth(nextMonth);
            setYear(nextYear);
          }}
        />
      </div>

      {loading ? (
        <Spinner />
      ) : error ? (
        <ErrorBanner message={error} />
      ) : !data ? null : (
        <>
          <div className="metric-grid">
            <MetricCard label="Ingresos del mes" value={data.totalIncome} tone="income" />
            <MetricCard label="Gastos del mes" value={data.totalExpenses} tone="expense" />
            <MetricCard label="Balance" value={data.balance} tone="neutral" />
          </div>

          <div className="card" style={{ marginBottom: '1rem' }}>
            <h2>Presupuestos</h2>
            {budgeted.length === 0 ? (
              <p className="empty-state">No hay presupuestos para este mes</p>
            ) : (
              budgeted.map((spend) => <BudgetProgressRow key={spend.categoryId} spend={spend} />)
            )}
          </div>

          <div className="dashboard-grid">
            <div className="card chart-card">
              <h2>Gasto por categoría</h2>
              <SpendingDonut data={data.spendingByCategory} />
            </div>
            <div className="card">
              <h2>Últimos movimientos</h2>
              {data.recentTransactions.length === 0 ? (
                <p className="empty-state">Aún no hay movimientos</p>
              ) : (
                <ul className="tx-list">
                  {data.recentTransactions.map((tx) => (
                    <li key={tx.id}>
                      <span className="tx-meta">
                        <span className="tx-icon">
                          <CategoryIcon icon={tx.categoryIcon} size={16} />
                        </span>
                        <span>
                          <span className="tx-title">{tx.description || tx.categoryName}</span>
                          <br />
                          <span className="tx-sub">{formatDate(tx.date)}</span>
                        </span>
                      </span>
                      <span className={`amount ${tx.type === 'INCOME' ? 'income' : 'expense'}`}>
                        {tx.type === 'INCOME' ? '+' : '−'}
                        {formatMoney(tx.amount)}
                      </span>
                    </li>
                  ))}
                </ul>
              )}
            </div>
          </div>
        </>
      )}
    </>
  );
}
