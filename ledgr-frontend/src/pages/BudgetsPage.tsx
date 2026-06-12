import { useCallback, useEffect, useState, type FormEvent } from 'react';
import { createBudget, deleteBudget, getBudgets, updateBudget } from '../api/budgets';
import { errorMessage } from '../api/client';
import BudgetCard from '../components/BudgetCard';
import ErrorBanner from '../components/ErrorBanner';
import Modal from '../components/Modal';
import MonthPicker from '../components/MonthPicker';
import Spinner from '../components/Spinner';
import { useCategories } from '../hooks/useCategories';
import type { Budget } from '../types';

export default function BudgetsPage() {
  const now = new Date();
  const [month, setMonth] = useState(now.getMonth() + 1);
  const [year, setYear] = useState(now.getFullYear());

  const { categories } = useCategories();
  const expenseCategories = categories.filter((category) => category.type === 'EXPENSE');

  const [budgets, setBudgets] = useState<Budget[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [showForm, setShowForm] = useState(false);
  const [editing, setEditing] = useState<Budget | null>(null);
  const [formCategoryId, setFormCategoryId] = useState('');
  const [formLimit, setFormLimit] = useState('');
  const [formError, setFormError] = useState<string | null>(null);
  const [submitting, setSubmitting] = useState(false);

  const load = useCallback(() => {
    setLoading(true);
    setError(null);
    getBudgets(month, year)
      .then(setBudgets)
      .catch((err) => setError(errorMessage(err)))
      .finally(() => setLoading(false));
  }, [month, year]);

  useEffect(load, [load]);

  const openCreate = () => {
    setEditing(null);
    setFormCategoryId('');
    setFormLimit('');
    setFormError(null);
    setShowForm(true);
  };

  const openEdit = (budget: Budget) => {
    setEditing(budget);
    setFormCategoryId(String(budget.categoryId));
    setFormLimit(String(budget.limitAmount));
    setFormError(null);
    setShowForm(true);
  };

  const handleSubmit = async (event: FormEvent) => {
    event.preventDefault();
    const limit = Number(formLimit);
    if (!formCategoryId) {
      setFormError('Selecciona una categoría');
      return;
    }
    if (!formLimit || Number.isNaN(limit) || limit <= 0) {
      setFormError('Introduce un límite mayor que 0');
      return;
    }
    setSubmitting(true);
    setFormError(null);
    try {
      const input = { categoryId: Number(formCategoryId), limitAmount: limit, month, year };
      if (editing) {
        await updateBudget(editing.id, input);
      } else {
        await createBudget(input);
      }
      setShowForm(false);
      load();
    } catch (err) {
      setFormError(errorMessage(err));
    } finally {
      setSubmitting(false);
    }
  };

  const handleDelete = async (budget: Budget) => {
    if (!window.confirm(`¿Eliminar el presupuesto de ${budget.categoryName}?`)) return;
    try {
      await deleteBudget(budget.id);
      load();
    } catch (err) {
      setError(errorMessage(err));
    }
  };

  return (
    <>
      <div className="page-header">
        <h1>Presupuestos</h1>
        <button type="button" className="btn btn-primary" onClick={openCreate}>
          + Nuevo presupuesto
        </button>
      </div>

      <div className="card" style={{ marginBottom: '1rem' }}>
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
      ) : budgets.length === 0 ? (
        <p className="empty-state">No hay presupuestos para este mes</p>
      ) : (
        <div className="budget-grid">
          {budgets.map((budget) => (
            <BudgetCard key={budget.id} budget={budget} onEdit={openEdit} onDelete={handleDelete} />
          ))}
        </div>
      )}

      {showForm && (
        <Modal
          title={editing ? 'Editar presupuesto' : 'Nuevo presupuesto'}
          onClose={() => setShowForm(false)}
        >
          <form onSubmit={handleSubmit} noValidate>
            {formError && <ErrorBanner message={formError} />}
            <div className="form-grid" style={{ marginTop: formError ? '0.8rem' : 0 }}>
              <div className="form-field">
                <label htmlFor="budget-category">Categoría</label>
                <select
                  id="budget-category"
                  value={formCategoryId}
                  onChange={(event) => setFormCategoryId(event.target.value)}
                  disabled={!!editing}
                >
                  <option value="">Selecciona…</option>
                  {expenseCategories.map((category) => (
                    <option key={category.id} value={category.id}>
                      {category.icon} {category.name}
                    </option>
                  ))}
                </select>
              </div>
              <div className="form-field">
                <label htmlFor="budget-limit">Límite mensual (€)</label>
                <input
                  id="budget-limit"
                  type="number"
                  step="0.01"
                  min="0"
                  value={formLimit}
                  onChange={(event) => setFormLimit(event.target.value)}
                />
              </div>
            </div>
            <div className="form-actions">
              <button type="button" className="btn btn-ghost" onClick={() => setShowForm(false)}>
                Cancelar
              </button>
              <button type="submit" className="btn btn-primary" disabled={submitting}>
                {submitting ? 'Guardando…' : 'Guardar'}
              </button>
            </div>
          </form>
        </Modal>
      )}
    </>
  );
}
