import {
  Bar,
  BarChart,
  CartesianGrid,
  Legend,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis,
} from 'recharts';
import type { MonthlyPoint } from '../../types';
import { formatMoney } from '../../utils/format';

export default function EvolutionChart({ data }: { data: MonthlyPoint[] }) {
  return (
    <ResponsiveContainer width="100%" height={280}>
      <BarChart data={data}>
        <CartesianGrid strokeDasharray="3 3" stroke="var(--border)" />
        <XAxis dataKey="label" stroke="var(--text-muted)" fontSize={12} />
        <YAxis stroke="var(--text-muted)" fontSize={12} />
        <Tooltip
          formatter={(value, name) => [formatMoney(Number(value)), name === 'income' ? 'Ingresos' : 'Gastos']}
          contentStyle={{ background: 'var(--card-bg)', border: '1px solid var(--border)', borderRadius: 8 }}
        />
        <Legend formatter={(value) => (value === 'income' ? 'Ingresos' : 'Gastos')} />
        <Bar dataKey="income" fill="var(--income)" radius={[4, 4, 0, 0]} />
        <Bar dataKey="expenses" fill="var(--expense)" radius={[4, 4, 0, 0]} />
      </BarChart>
    </ResponsiveContainer>
  );
}
