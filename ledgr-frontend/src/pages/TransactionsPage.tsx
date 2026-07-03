import { useCallback, useEffect, useState } from 'react';
import { errorMessage } from '../api/client';
import {
  createTransaction,
  deleteTransaction,
  getTransactions,
  updateTransaction,
} from '../api/transactions';
import CategoryIcon from '../components/CategoryIcon';
import ErrorBanner from '../components/ErrorBanner';
import { IconEdit, IconTrash } from '../components/icons';
import Modal from '../components/Modal';
import MonthPicker from '../components/MonthPicker';
import Spinner from '../components/Spinner';
import TransactionForm from '../components/TransactionForm';
import { useCategories } from '../hooks/useCategories';
import type { Transaction, TransactionInput, TransactionType } from '../types';
import { formatDate, formatMoney } from '../utils/format';

export default function TransactionsPage() {
  const now = new Date();
  const [month, setMonth] = useState(now.getMonth() + 1);
  const [year, setYear] = useState(now.getFullYear());
  const [categoryFilter, setCategoryFilter] = useState('');
  const [typeFilter, setTypeFilter] = useState('');

  const { categories } = useCategories();
  const [transactions, setTransactions] = useState<Transaction[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [submitting, setSubmitting] = useState(false);
  const [showForm, setShowForm] = useState(false);
  const [editing, setEditing] = useState<Transaction | null>(null);

  const load = useCallback(() => {
    setLoading(true);
    setError(null);
    getTransactions({
      month,
      year,
      categoryId: categoryFilter ? Number(categoryFilter) : undefined,
      type: typeFilter ? (typeFilter as TransactionType) : undefined,
    })
      .then(setTransactions)
      .catch((err) => setError(errorMessage(err)))
      .finally(() => setLoading(false));
  }, [month, year, categoryFilter, typeFilter]);

  useEffect(load, [load]);

  const handleSubmit = async (input: TransactionInput) => {
    setSubmitting(true);
    setError(null);
    try {
      if (editing) {
        await updateTransaction(editing.id, input);
      } else {
        await createTransaction(input);
      }
      setShowForm(false);
      setEditing(null);
      load();
    } catch (err) {
      setError(errorMessage(err));
    } finally {
      setSubmitting(false);
    }
  };

  const handleDelete = async (transaction: Transaction) => {
    if (!window.confirm('¿Eliminar esta transacción?')) return;
    try {
      await deleteTransaction(transaction.id);
      load();
    } catch (err) {
      setError(errorMessage(err));
    }
  };

  return (
    <>
      <div className="page-header">
        <h1>Transacciones</h1>
        <button
          type="button"
          className="btn btn-primary"
          onClick={() => {
            setEditing(null);
            setShowForm(true);
          }}
        >
          + Nueva transacción
        </button>
      </div>

      <div className="card" style={{ marginBottom: '1rem' }}>
        <div className="page-header" style={{ marginBottom: 0 }}>
          <MonthPicker
            month={month}
            year={year}
            onChange={(nextMonth, nextYear) => {
              setMonth(nextMonth);
              setYear(nextYear);
            }}
          />
          <div style={{ display: 'flex', gap: '0.6rem' }}>
            <select
              aria-label="Filtrar por categoría"
              value={categoryFilter}
              onChange={(event) => setCategoryFilter(event.target.value)}
            >
              <option value="">Todas las categorías</option>
              {categories.map((category) => (
                <option key={category.id} value={category.id}>
                  {category.name}
                </option>
              ))}
            </select>
            <select
              aria-label="Filtrar por tipo"
              value={typeFilter}
              onChange={(event) => setTypeFilter(event.target.value)}
            >
              <option value="">Todos</option>
              <option value="INCOME">Ingresos</option>
              <option value="EXPENSE">Gastos</option>
            </select>
          </div>
        </div>
      </div>

      {error && <ErrorBanner message={error} />}
      {loading ? (
        <Spinner />
      ) : transactions.length === 0 ? (
        <p className="empty-state">No hay transacciones con estos filtros</p>
      ) : (
        <div className="card" style={{ padding: '0.5rem 0.75rem' }}>
          <div className="table-scroll">
          <table className="table">
            <thead>
              <tr>
                <th>Fecha</th>
                <th>Categoría</th>
                <th className="col-description">Descripción</th>
                <th style={{ textAlign: 'right' }}>Importe</th>
                <th />
              </tr>
            </thead>
            <tbody>
              {transactions.map((tx) => (
                <tr key={tx.id}>
                  <td className="muted">{formatDate(tx.date)}</td>
                  <td>
                    <span className="tx-cat">
                      <CategoryIcon icon={tx.categoryIcon} size={14} />
                      <span className="tx-cat-text">
                        <span className="tx-cat-name">{tx.categoryName}</span>
                        {tx.description && <span className="tx-cat-desc">{tx.description}</span>}
                      </span>
                    </span>
                  </td>
                  <td className="col-description">{tx.description || '—'}</td>
                  <td style={{ textAlign: 'right' }}>
                    <span className={`amount ${tx.type === 'INCOME' ? 'income' : 'expense'}`}>
                      {tx.type === 'INCOME' ? '+' : '−'}
                      {formatMoney(tx.amount)}
                    </span>
                  </td>
                  <td style={{ textAlign: 'right', whiteSpace: 'nowrap' }}>
                    <button
                      type="button"
                      className="btn btn-ghost btn-sm hide-sm"
                      onClick={() => {
                        setEditing(tx);
                        setShowForm(true);
                      }}
                    >
                      Editar
                    </button>
                    <button
                      type="button"
                      className="btn btn-ghost btn-sm show-sm"
                      onClick={() => {
                        setEditing(tx);
                        setShowForm(true);
                      }}
                      aria-label={`Editar ${tx.description || tx.categoryName}`}
                    >
                      <IconEdit />
                    </button>
                    <button
                      type="button"
                      className="btn btn-ghost btn-sm"
                      onClick={() => handleDelete(tx)}
                      aria-label={`Eliminar ${tx.description || tx.categoryName}`}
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
      )}

      {showForm && (
        <Modal
          title={editing ? 'Editar transacción' : 'Nueva transacción'}
          onClose={() => {
            setShowForm(false);
            setEditing(null);
          }}
        >
          <TransactionForm
            categories={categories}
            initial={editing ?? undefined}
            submitting={submitting}
            onSubmit={handleSubmit}
            onCancel={() => {
              setShowForm(false);
              setEditing(null);
            }}
          />
        </Modal>
      )}
    </>
  );
}
