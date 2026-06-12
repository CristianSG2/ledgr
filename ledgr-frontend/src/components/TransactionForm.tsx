import { useState, type FormEvent } from 'react';
import type { Category, Transaction, TransactionInput, TransactionType } from '../types';
import { todayISO } from '../utils/format';

interface TransactionFormProps {
  categories: Category[];
  initial?: Transaction;
  submitting?: boolean;
  onSubmit: (input: TransactionInput) => void | Promise<void>;
  onCancel?: () => void;
}

interface FieldErrors {
  categoryId?: string;
  amount?: string;
  date?: string;
}

export default function TransactionForm({
  categories,
  initial,
  submitting = false,
  onSubmit,
  onCancel,
}: TransactionFormProps) {
  const [type, setType] = useState<TransactionType>(initial?.type ?? 'EXPENSE');
  const [categoryId, setCategoryId] = useState<string>(initial ? String(initial.categoryId) : '');
  const [amount, setAmount] = useState<string>(initial ? String(initial.amount) : '');
  const [description, setDescription] = useState<string>(initial?.description ?? '');
  const [date, setDate] = useState<string>(initial?.date ?? todayISO());
  const [errors, setErrors] = useState<FieldErrors>({});

  const typeCategories = categories.filter((category) => category.type === type);

  const handleTypeChange = (nextType: TransactionType) => {
    setType(nextType);
    const stillValid = categories.some(
      (category) => category.id === Number(categoryId) && category.type === nextType,
    );
    if (!stillValid) {
      setCategoryId('');
    }
  };

  const validate = (): FieldErrors => {
    const next: FieldErrors = {};
    if (!categoryId) {
      next.categoryId = 'Selecciona una categoría';
    }
    const parsedAmount = Number(amount);
    if (!amount || Number.isNaN(parsedAmount) || parsedAmount <= 0) {
      next.amount = 'Introduce un importe mayor que 0';
    }
    if (!date) {
      next.date = 'Selecciona una fecha';
    }
    return next;
  };

  const handleSubmit = (event: FormEvent) => {
    event.preventDefault();
    const nextErrors = validate();
    setErrors(nextErrors);
    if (Object.keys(nextErrors).length > 0) {
      return;
    }
    void onSubmit({
      categoryId: Number(categoryId),
      amount: Number(amount),
      type,
      description: description.trim(),
      date,
    });
  };

  return (
    <form onSubmit={handleSubmit} noValidate>
      <div className="form-grid">
        <div className="form-field">
          <label htmlFor="tx-type">Tipo</label>
          <select
            id="tx-type"
            value={type}
            onChange={(event) => handleTypeChange(event.target.value as TransactionType)}
          >
            <option value="EXPENSE">Gasto</option>
            <option value="INCOME">Ingreso</option>
          </select>
        </div>
        <div className="form-field">
          <label htmlFor="tx-category">Categoría</label>
          <select
            id="tx-category"
            value={categoryId}
            onChange={(event) => setCategoryId(event.target.value)}
          >
            <option value="">Selecciona…</option>
            {typeCategories.map((category) => (
              <option key={category.id} value={category.id}>
                {category.icon} {category.name}
              </option>
            ))}
          </select>
          {errors.categoryId && <span className="field-error">{errors.categoryId}</span>}
        </div>
        <div className="form-field">
          <label htmlFor="tx-amount">Importe (€)</label>
          <input
            id="tx-amount"
            type="number"
            step="0.01"
            min="0"
            value={amount}
            onChange={(event) => setAmount(event.target.value)}
          />
          {errors.amount && <span className="field-error">{errors.amount}</span>}
        </div>
        <div className="form-field">
          <label htmlFor="tx-date">Fecha</label>
          <input
            id="tx-date"
            type="date"
            value={date}
            onChange={(event) => setDate(event.target.value)}
          />
          {errors.date && <span className="field-error">{errors.date}</span>}
        </div>
        <div className="form-field" style={{ gridColumn: '1 / -1' }}>
          <label htmlFor="tx-description">Descripción</label>
          <input
            id="tx-description"
            type="text"
            value={description}
            onChange={(event) => setDescription(event.target.value)}
            placeholder="Opcional"
          />
        </div>
      </div>
      <div className="form-actions">
        {onCancel && (
          <button type="button" className="btn btn-ghost" onClick={onCancel}>
            Cancelar
          </button>
        )}
        <button type="submit" className="btn btn-primary" disabled={submitting}>
          {submitting ? 'Guardando…' : initial ? 'Guardar cambios' : 'Añadir'}
        </button>
      </div>
    </form>
  );
}
