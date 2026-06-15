import { useState, type FormEvent } from 'react';
import { createCategory, deleteCategory, updateCategory } from '../api/categories';
import { errorMessage } from '../api/client';
import CategoryIcon, { AVAILABLE_ICONS } from '../components/CategoryIcon';
import ErrorBanner from '../components/ErrorBanner';
import { IconTrash } from '../components/icons';
import Modal from '../components/Modal';
import Spinner from '../components/Spinner';
import { useCategories } from '../hooks/useCategories';
import type { Category, TransactionType } from '../types';

const DEFAULT_COLOR = '#6ee7b7';
const DEFAULT_ICON = 'circle';

export default function CategoriesPage() {
  const { categories, loading, error, reload } = useCategories();
  const [actionError, setActionError] = useState<string | null>(null);

  const [showForm, setShowForm] = useState(false);
  const [editing, setEditing] = useState<Category | null>(null);
  const [formName, setFormName] = useState('');
  const [formIcon, setFormIcon] = useState(DEFAULT_ICON);
  const [formColor, setFormColor] = useState(DEFAULT_COLOR);
  const [formType, setFormType] = useState<TransactionType>('EXPENSE');
  const [formError, setFormError] = useState<string | null>(null);
  const [submitting, setSubmitting] = useState(false);

  const systemCategories = categories.filter((category) => category.system);
  const customCategories = categories.filter((category) => !category.system);

  const openCreate = () => {
    setEditing(null);
    setFormName('');
    setFormIcon(DEFAULT_ICON);
    setFormColor(DEFAULT_COLOR);
    setFormType('EXPENSE');
    setFormError(null);
    setShowForm(true);
  };

  const openEdit = (category: Category) => {
    setEditing(category);
    setFormName(category.name);
    setFormIcon(AVAILABLE_ICONS.includes(category.icon) ? category.icon : DEFAULT_ICON);
    setFormColor(category.color);
    setFormType(category.type);
    setFormError(null);
    setShowForm(true);
  };

  const handleSubmit = async (event: FormEvent) => {
    event.preventDefault();
    if (!formName.trim()) {
      setFormError('El nombre es obligatorio');
      return;
    }
    setSubmitting(true);
    setFormError(null);
    try {
      const input = { name: formName.trim(), icon: formIcon, color: formColor, type: formType };
      if (editing) {
        await updateCategory(editing.id, input);
      } else {
        await createCategory(input);
      }
      setShowForm(false);
      reload();
    } catch (err) {
      setFormError(errorMessage(err));
    } finally {
      setSubmitting(false);
    }
  };

  const handleDelete = async (category: Category) => {
    if (!window.confirm(`¿Eliminar la categoría "${category.name}"?`)) return;
    setActionError(null);
    try {
      await deleteCategory(category.id);
      reload();
    } catch (err) {
      setActionError(errorMessage(err));
    }
  };

  return (
    <>
      <div className="page-header">
        <h1>Categorías</h1>
        <button type="button" className="btn btn-primary" onClick={openCreate}>
          + Nueva categoría
        </button>
      </div>

      {error && <ErrorBanner message={error} />}
      {actionError && <ErrorBanner message={actionError} />}
      {loading ? (
        <Spinner />
      ) : (
        <>
          <div className="card" style={{ marginBottom: '1rem' }}>
            <h2>Tus categorías</h2>
            {customCategories.length === 0 ? (
              <p className="empty-state">Aún no has creado categorías propias</p>
            ) : (
              <ul className="tx-list">
                {customCategories.map((category) => (
                  <li key={category.id}>
                    <span className="tx-meta">
                      <span className="tx-icon">
                        <CategoryIcon icon={category.icon} size={16} />
                      </span>
                      <span>
                        <span className="tx-title">{category.name}</span>
                        <br />
                        <span className="tx-sub">
                          <span className="color-dot" style={{ background: category.color }} />{' '}
                          {category.type === 'INCOME' ? 'Ingreso' : 'Gasto'}
                        </span>
                      </span>
                    </span>
                    <span style={{ whiteSpace: 'nowrap' }}>
                      <button
                        type="button"
                        className="btn btn-ghost btn-sm"
                        onClick={() => openEdit(category)}
                      >
                        Editar
                      </button>
                      <button
                        type="button"
                        className="btn btn-ghost btn-sm"
                        onClick={() => handleDelete(category)}
                        aria-label={`Eliminar ${category.name}`}
                      >
                        <IconTrash />
                      </button>
                    </span>
                  </li>
                ))}
              </ul>
            )}
          </div>

          <div className="card">
            <h2>Categorías del sistema</h2>
            <p className="muted">Disponibles para todos los usuarios, no se pueden editar.</p>
            <ul className="tx-list">
              {systemCategories.map((category) => (
                <li key={category.id}>
                  <span className="tx-meta">
                    <span className="tx-icon">
                      <CategoryIcon icon={category.icon} size={16} />
                    </span>
                    <span className="tx-title">{category.name}</span>
                  </span>
                  <span className="tx-sub">{category.type === 'INCOME' ? 'Ingreso' : 'Gasto'}</span>
                </li>
              ))}
            </ul>
          </div>
        </>
      )}

      {showForm && (
        <Modal title={editing ? 'Editar categoría' : 'Nueva categoría'} onClose={() => setShowForm(false)}>
          <form onSubmit={handleSubmit} noValidate>
            {formError && <ErrorBanner message={formError} />}
            <div className="form-grid" style={{ marginTop: formError ? '0.8rem' : 0 }}>
              <div className="form-field" style={{ gridColumn: '1 / -1' }}>
                <label htmlFor="cat-name">Nombre</label>
                <input
                  id="cat-name"
                  type="text"
                  value={formName}
                  onChange={(event) => setFormName(event.target.value)}
                />
              </div>
              <div className="form-field" style={{ gridColumn: '1 / -1' }}>
                <label>Icono</label>
                <div className="icon-picker">
                  {AVAILABLE_ICONS.map((id) => (
                    <button
                      key={id}
                      type="button"
                      className={`icon-picker-btn${formIcon === id ? ' selected' : ''}`}
                      onClick={() => setFormIcon(id)}
                      title={id}
                      aria-label={id}
                      aria-pressed={formIcon === id}
                    >
                      <CategoryIcon icon={id} size={16} />
                    </button>
                  ))}
                </div>
              </div>
              <div className="form-field">
                <label htmlFor="cat-color">Color</label>
                <input
                  id="cat-color"
                  type="color"
                  value={formColor}
                  onChange={(event) => setFormColor(event.target.value)}
                  style={{ height: '42px', padding: '0.2rem' }}
                />
              </div>
              <div className="form-field">
                <label htmlFor="cat-type">Tipo</label>
                <select
                  id="cat-type"
                  value={formType}
                  onChange={(event) => setFormType(event.target.value as TransactionType)}
                >
                  <option value="EXPENSE">Gasto</option>
                  <option value="INCOME">Ingreso</option>
                </select>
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
