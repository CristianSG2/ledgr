import { useCallback, useEffect, useState } from 'react';
import { errorMessage } from '../api/client';
import { getDashboard } from '../api/dashboard';
import ErrorBanner from '../components/ErrorBanner';
import MonthPicker from '../components/MonthPicker';
import Spinner from '../components/Spinner';
import EvolutionChart from '../components/charts/EvolutionChart';
import SpendingDonut from '../components/charts/SpendingDonut';
import type { DashboardData, MonthlyPoint } from '../types';

export default function StatisticsPage() {
  const now = new Date();
  const [month, setMonth] = useState(now.getMonth() + 1);
  const [year, setYear] = useState(now.getFullYear());

  const [data, setData] = useState<DashboardData | null>(null);
  const [annual, setAnnual] = useState<MonthlyPoint[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const load = useCallback(() => {
    setLoading(true);
    setError(null);
    // The dashboard returns a 6-month window ending at the requested month, so
    // June + December cover the whole year for the annual chart.
    Promise.all([getDashboard(month, year), getDashboard(6, year), getDashboard(12, year)])
      .then(([monthData, firstHalf, secondHalf]) => {
        setData(monthData);
        setAnnual([...firstHalf.monthlyEvolution, ...secondHalf.monthlyEvolution]);
      })
      .catch((err) => setError(errorMessage(err)))
      .finally(() => setLoading(false));
  }, [month, year]);

  useEffect(load, [load]);

  return (
    <>
      <div className="page-header">
        <h1>Estadísticas</h1>
        <MonthPicker
          month={month}
          year={year}
          onChange={(nextMonth, nextYear) => {
            setMonth(nextMonth);
            setYear(nextYear);
          }}
        />
      </div>

      {error && <ErrorBanner message={error} />}
      {loading ? (
        <Spinner />
      ) : (
        data && (
          <>
            <div className="card chart-card" style={{ marginBottom: '1rem' }}>
              <h2>Evolución últimos 6 meses</h2>
              <EvolutionChart data={data.monthlyEvolution} />
            </div>
            <div className="dashboard-grid">
              <div className="card chart-card">
                <h2>Gasto por categoría del mes</h2>
                <SpendingDonut data={data.spendingByCategory} />
              </div>
              <div className="card chart-card">
                <h2>Resumen anual {year}</h2>
                <EvolutionChart data={annual} />
              </div>
            </div>
          </>
        )
      )}
    </>
  );
}
