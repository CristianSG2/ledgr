import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import TransactionForm from '../src/components/TransactionForm';
import type { Category } from '../src/types';

const categories: Category[] = [
  { id: 1, name: 'Alimentación', icon: '🛒', color: '#34d399', type: 'EXPENSE', system: true },
  { id: 2, name: 'Ocio', icon: '🎮', color: '#a78bfa', type: 'EXPENSE', system: true },
  { id: 3, name: 'Sueldo', icon: '💼', color: '#6ee7b7', type: 'INCOME', system: true },
];

describe('TransactionForm', () => {
  it('shows validation errors and does not submit when required fields are missing', async () => {
    const onSubmit = vi.fn();
    render(<TransactionForm categories={categories} onSubmit={onSubmit} />);

    await userEvent.clear(screen.getByLabelText('Fecha'));
    await userEvent.click(screen.getByRole('button', { name: 'Añadir' }));

    expect(screen.getByText('Selecciona una categoría')).toBeInTheDocument();
    expect(screen.getByText('Introduce un importe mayor que 0')).toBeInTheDocument();
    expect(screen.getByText('Selecciona una fecha')).toBeInTheDocument();
    expect(onSubmit).not.toHaveBeenCalled();
  });

  it('rejects a non-positive amount', async () => {
    const onSubmit = vi.fn();
    render(<TransactionForm categories={categories} onSubmit={onSubmit} />);

    await userEvent.selectOptions(screen.getByLabelText('Categoría'), '1');
    await userEvent.type(screen.getByLabelText('Importe (€)'), '-10');
    await userEvent.click(screen.getByRole('button', { name: 'Añadir' }));

    expect(screen.getByText('Introduce un importe mayor que 0')).toBeInTheDocument();
    expect(onSubmit).not.toHaveBeenCalled();
  });

  it('submits the entered values', async () => {
    const onSubmit = vi.fn();
    render(<TransactionForm categories={categories} onSubmit={onSubmit} />);

    await userEvent.selectOptions(screen.getByLabelText('Categoría'), '2');
    await userEvent.type(screen.getByLabelText('Importe (€)'), '42.50');
    await userEvent.clear(screen.getByLabelText('Fecha'));
    await userEvent.type(screen.getByLabelText('Fecha'), '2026-06-10');
    await userEvent.type(screen.getByLabelText('Descripción'), 'Cine');
    await userEvent.click(screen.getByRole('button', { name: 'Añadir' }));

    expect(onSubmit).toHaveBeenCalledWith({
      categoryId: 2,
      amount: 42.5,
      type: 'EXPENSE',
      description: 'Cine',
      date: '2026-06-10',
    });
  });

  it('only offers categories matching the selected type', async () => {
    render(<TransactionForm categories={categories} onSubmit={vi.fn()} />);

    // Default type is EXPENSE
    expect(screen.getByRole('option', { name: /Alimentación/ })).toBeInTheDocument();
    expect(screen.queryByRole('option', { name: /Sueldo/ })).not.toBeInTheDocument();

    await userEvent.selectOptions(screen.getByLabelText('Tipo'), 'INCOME');

    expect(screen.getByRole('option', { name: /Sueldo/ })).toBeInTheDocument();
    expect(screen.queryByRole('option', { name: /Alimentación/ })).not.toBeInTheDocument();
  });

  it('prefills the form when editing an existing transaction', () => {
    render(
      <TransactionForm
        categories={categories}
        initial={{
          id: 7,
          categoryId: 1,
          categoryName: 'Alimentación',
          categoryIcon: '🛒',
          categoryColor: '#34d399',
          amount: 12.3,
          type: 'EXPENSE',
          description: 'Pan',
          date: '2026-06-01',
        }}
        onSubmit={vi.fn()}
      />,
    );

    expect(screen.getByLabelText('Importe (€)')).toHaveValue(12.3);
    expect(screen.getByLabelText('Descripción')).toHaveValue('Pan');
    expect(screen.getByLabelText('Fecha')).toHaveValue('2026-06-01');
    expect(screen.getByRole('button', { name: 'Guardar cambios' })).toBeInTheDocument();
  });
});
