import type { Budget } from '../types';
import { formatMoney } from '../utils/format';
import CategoryIcon from './CategoryIcon';

export type BudgetStatus = 'ok' | 'warning' | 'danger';

export function budgetStatus(percentage: number): BudgetStatus {
  if (percentage >= 100) return 'danger';
  if (percentage >= 80) return 'warning';
  return 'ok';
}

interface BudgetCardProps {
  budget: Budget;
  onEdit?: (budget: Budget) => void;
  onDelete?: (budget: Budget) => void;
}

export default function BudgetCard({ budget, onEdit, onDelete }: BudgetCardProps) {
  const status = budgetStatus(budget.percentage);
  const width = Math.min(budget.percentage, 100);

  return (
    <div className="card budget-card" data-testid="budget-card">
      <div className="budget-card-header">
        <span className="budget-card-title">
          <CategoryIcon icon={budget.categoryIcon} size={16} />
          {budget.categoryName}
        </span>
        <span className={`badge ${status}`}>{budget.percentage.toFixed(0)}%</span>
      </div>
      <div className="progress-track">
        <div
          className={`progress-fill ${status}`}
          style={{ width: `${width}%` }}
          role="progressbar"
          aria-valuenow={Math.round(budget.percentage)}
          aria-valuemin={0}
          aria-valuemax={100}
        />
      </div>
      <div className="budget-amounts">
        <span>{formatMoney(budget.currentSpend)} gastados</span>
        <span>de {formatMoney(budget.limitAmount)}</span>
      </div>
      {(onEdit || onDelete) && (
        <div className="form-actions">
          {onEdit && (
            <button type="button" className="btn btn-ghost btn-sm" onClick={() => onEdit(budget)}>
              Editar
            </button>
          )}
          {onDelete && (
            <button type="button" className="btn btn-danger btn-sm" onClick={() => onDelete(budget)}>
              Eliminar
            </button>
          )}
        </div>
      )}
    </div>
  );
}
