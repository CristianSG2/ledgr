import { Cell, Legend, Pie, PieChart, ResponsiveContainer, Tooltip } from 'recharts';
import type { CategorySpend } from '../../types';
import { formatMoney } from '../../utils/format';

export default function SpendingDonut({ data }: { data: CategorySpend[] }) {
  const slices = data
    .filter((spend) => spend.spent > 0)
    .map((spend) => ({
      name: spend.categoryName ?? 'Sin categoría',
      value: spend.spent,
      color: spend.categoryColor ?? '#64748b',
    }));

  if (slices.length === 0) {
    return <p className="empty-state">Sin gastos este mes</p>;
  }

  return (
    <ResponsiveContainer width="100%" height={280}>
      <PieChart>
        <Pie data={slices} dataKey="value" nameKey="name" innerRadius={60} outerRadius={95} paddingAngle={2}>
          {slices.map((slice) => (
            <Cell key={slice.name} fill={slice.color} stroke="transparent" />
          ))}
        </Pie>
        <Tooltip formatter={(value) => formatMoney(Number(value))} />
        <Legend />
      </PieChart>
    </ResponsiveContainer>
  );
}
