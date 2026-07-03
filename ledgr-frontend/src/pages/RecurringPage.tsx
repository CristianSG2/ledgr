import { useCallback, useEffect, useState, type FormEvent } from 'react';
import { errorMessage } from '../api/client';
import { createRecurring, deleteRecurring, getRecurring, updateRecurring } from '../api/recurring';
import CategoryIcon from '../components/CategoryIcon';
import ErrorBanner from '../components/ErrorBanner';
import { IconTrash } from '../components/icons';
import Modal from '../components/Modal';
import Spinner from '../components/Spinner';
import { useCategories } from '../hooks/useCategories';
import type { RecurringTransaction, TransactionType } from '../types';
import { formatMoney } from '../utils/format';

export default function RecurringPage() {
  const { categories } = useCategories();
  const [items, setItems] = useState<RecurringTransaction[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const [showForm, setShowForm] = useState(false);
  const [editing, setEditing] = useState<RecurringTransaction | null>(null);
  const [formType, setFormType] = useState<TransactionType>('EXPENSE');
  const [formCategoryId, setFormCategoryId] = useState('');
  const [formAmount, setFormAmount] = useState('');
  const [formDescription, setFormDescription] = useState('');
  const [formDay, setFormDay] = useState('1');
  const [formError, setFormError] = useState<string | null>(null);
  const [submitting, setSubmitting] = useState(false);

  const load = useCallback(() => {
    setLoading(true);
    setError(null);
    getRecurring()
      .then(setItems)
      .catch((err) => setError(errorMessage(err)))
      .finally(() => setLoading(false));
  }, []);

  useEffect(load, [load]);

  const typeCategories = categories.filter((category) => category.type === formType);

  const openCreate = () => {
    setEditing(null);
    setFormType('EXPENSE');
    setFormCategoryId('');
    setFormAmount('');
    setFormDescription('');
    setFormDay('1');
    setFormError(null);
    setShowForm(true);
  };

  const openEdit = (item: RecurringTransaction) => {
    setEditing(item);
    setFormType(item.type);
    setFormCategoryId(String(item.categoryId));
    setFormAmount(String(item.amount));
    setFormDescription(item.description ?? '');
    setFormDay(String(item.dayOfMonth));
    setFormError(null);
    setShowForm(true);
  };

  const handleSubmit = async (event: FormEvent) => {
    event.preventDefault();
    const amount = Number(formAmount);
    const day = Number(formDay);
    if (!formCategoryId) {
      setFormError('Selecciona una categoría');
      return;
    }
    if (!formAmount || Number.isNaN(amount) || amount <= 0) {
      setFormError('Introduce un importe mayor que 0');
      return;
    }
    if (Number.isNaN(day) || day < 1 || day > 31) {
      setFormError('El día debe estar entre 1 y 31');
      return;
    }
    setSubmitting(true);
    setFormError(null);
    try {
      const input = {
        categoryId: Number(formCategoryId),
        amount,
        type: formType,
        description: formDescription.trim(),
        dayOfMonth: day,
        active: editing ? editing.active : true,
      };
      if (editing) {
        await updateRecurring(editing.id, input);
      } else {
        await createRecurring(input);
      }
      setShowForm(false);
      load();
    } catch (err) {
      setFormError(errorMessage(err));
    } finally {
      setSubmitting(false);
    }
  };

  const toggleActive = async (item: RecurringTransaction) => {
    try {
      await updateRecurring(item.id, {
        categoryId: item.categoryId,
        amount: item.amount,
        type: item.type,
        description: item.description ?? '',
        dayOfMonth: item.dayOfMonth,
        active: !item.active,
      });
      load();
    } catch (err) {
      setError(errorMessage(err));
    }
  };

  const handleDelete = async (item: RecurringTransaction) => {
    if (!window.confirm('¿Eliminar este movimiento fijo?')) return;
    try {
      await deleteRecurring(item.id);
      load();
    } catch (err) {
      setError(errorMessage(err));
    }
  };

  return (
    <>
      <div className="page-header">
        <h1>Fijos</h1>
        <button type="button" className="btn btn-primary" onClick={openCreate}>
          + Nuevo fijo
        </button>
      </div>
      <p className="muted" style={{ marginTop: '-0.75rem', marginBottom: '1.25rem' }}>
        Ingresos y gastos que se generan automáticamente cada mes.
      </p>

      {error && <ErrorBanner message={error} />}
      {loading ? (
        <Spinner />
      ) : items.length === 0 ? (
        <p className="empty-state">No tienes movimientos fijos</p>
      ) : (
        <>
        <div className="card recurring-table-card" style={{ padding: '0.5rem 0.75rem' }}>
          <div className="table-scroll">
          <table className="table">
            <thead>
              <tr>
                <th>Categoría</th>
                <th>Descripción</th>
                <th>Día</th>
                <th style={{ textAlign: 'right' }}>Importe</th>
                <th>Estado</th>
                <th />
              </tr>
            </thead>
            <tbody>
              {items.map((item) => (
                <tr key={item.id} style={{ opacity: item.active ? 1 : 0.55 }}>
                  <td>
                    <span style={{ display: 'inline-flex', alignItems: 'center', gap: '0.4rem' }}>
                      <CategoryIcon icon={item.categoryIcon} size={14} />
                      {item.categoryName}
                    </span>
                  </td>
                  <td>{item.description || '—'}</td>
                  <td className="muted">día {item.dayOfMonth}</td>
                  <td style={{ textAlign: 'right' }}>
                    <span className={`amount ${item.type === 'INCOME' ? 'income' : 'expense'}`}>
                      {item.type === 'INCOME' ? '+' : '−'}
                      {formatMoney(item.amount)}
                    </span>
                  </td>
                  <td>
                    <button
                      type="button"
                      className={`badge ${item.active ? 'ok' : 'danger'}`}
                      style={{ border: 'none', cursor: 'pointer' }}
                      onClick={() => toggleActive(item)}
                    >
                      {item.active ? 'Activo' : 'Pausado'}
                    </button>
                  </td>
                  <td style={{ textAlign: 'right', whiteSpace: 'nowrap' }}>
                    <button type="button" className="btn btn-ghost btn-sm" onClick={() => openEdit(item)}>
                      Editar
                    </button>
                    <button
                      type="button"
                      className="btn btn-ghost btn-sm"
                      onClick={() => handleDelete(item)}
                      aria-label={`Eliminar ${item.description || item.categoryName}`}
                    >
                      <IconTrash />
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
          </div>
        </div>

        <div className="recurring-cards">
          {items.map((item) => (
            <div key={item.id} className="card recurring-card" style={{ opacity: item.active ? 1 : 0.55 }}>
              <div className="recurring-card-header">
                <div className="recurring-card-title">
                  <CategoryIcon icon={item.categoryIcon} size={16} />
                  <div className="recurring-card-text">
                    <span className="recurring-card-name">{item.categoryName}</span>
                    {item.description && (
                      <span className="recurring-card-desc">{item.description}</span>
                    )}
                  </div>
                </div>
                <span className={`amount ${item.type === 'INCOME' ? 'income' : 'expense'}`}>
                  {item.type === 'INCOME' ? '+' : '−'}
                  {formatMoney(item.amount)}
                </span>
              </div>
              <div className="recurring-card-badges">
                <span className="badge neutral">Día {item.dayOfMonth}</span>
                <button
                  type="button"
                  className={`badge ${item.active ? 'ok' : 'danger'}`}
                  style={{ border: 'none', cursor: 'pointer' }}
                  onClick={() => toggleActive(item)}
                >
                  {item.active ? 'Activo' : 'Pausado'}
                </button>
              </div>
              <div className="form-actions" style={{ marginTop: '0.6rem' }}>
                <button type="button" className="btn btn-ghost btn-sm" onClick={() => openEdit(item)}>
                  Editar
                </button>
                <button
                  type="button"
                  className="btn btn-ghost btn-sm"
                  onClick={() => handleDelete(item)}
                  aria-label={`Eliminar ${item.description || item.categoryName}`}
                >
                  <IconTrash />
                </button>
              </div>
            </div>
          ))}
        </div>
        </>
      )}

      {showForm && (
        <Modal title={editing ? 'Editar fijo' : 'Nuevo fijo'} onClose={() => setShowForm(false)}>
          <form onSubmit={handleSubmit} noValidate>
            {formError && <ErrorBanner message={formError} />}
            <div className="form-grid" style={{ marginTop: formError ? '0.8rem' : 0 }}>
              <div className="form-field">
                <label htmlFor="rec-type">Tipo</label>
                <select
                  id="rec-type"
                  value={formType}
                  onChange={(event) => {
                    setFormType(event.target.value as TransactionType);
                    setFormCategoryId('');
                  }}
                >
                  <option value="EXPENSE">Gasto</option>
                  <option value="INCOME">Ingreso</option>
                </select>
              </div>
              <div className="form-field">
                <label htmlFor="rec-category">Categoría</label>
                <select
                  id="rec-category"
                  value={formCategoryId}
                  onChange={(event) => setFormCategoryId(event.target.value)}
                >
                  <option value="">Selecciona…</option>
                  {typeCategories.map((category) => (
                    <option key={category.id} value={category.id}>
                      {category.name}
                    </option>
                  ))}
                </select>
              </div>
              <div className="form-field">
                <label htmlFor="rec-amount">Importe (€)</label>
                <input
                  id="rec-amount"
                  type="number"
                  step="0.01"
                  min="0"
                  value={formAmount}
                  onChange={(event) => setFormAmount(event.target.value)}
                />
              </div>
              <div className="form-field">
                <label htmlFor="rec-day">Día del mes</label>
                <input
                  id="rec-day"
                  type="number"
                  min="1"
                  max="31"
                  value={formDay}
                  onChange={(event) => setFormDay(event.target.value)}
                />
              </div>
              <div className="form-field" style={{ gridColumn: '1 / -1' }}>
                <label htmlFor="rec-description">Descripción</label>
                <input
                  id="rec-description"
                  type="text"
                  value={formDescription}
                  onChange={(event) => setFormDescription(event.target.value)}
                  placeholder="Opcional"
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
