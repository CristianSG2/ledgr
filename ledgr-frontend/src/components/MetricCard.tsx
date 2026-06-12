import { formatMoney } from '../utils/format';

interface MetricCardProps {
  label: string;
  value: number;
  tone: 'income' | 'expense' | 'neutral';
}

export default function MetricCard({ label, value, tone }: MetricCardProps) {
  return (
    <div className="card metric-card">
      <div className="metric-label">{label}</div>
      <div className={`metric-value ${tone}`}>{formatMoney(value)}</div>
    </div>
  );
}
