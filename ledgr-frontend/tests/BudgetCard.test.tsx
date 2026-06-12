import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import BudgetCard, { budgetStatus } from '../src/components/BudgetCard';
import type { Budget } from '../src/types';

function budget(overrides: Partial<Budget> = {}): Budget {
  return {
    id: 1,
    categoryId: 10,
    categoryName: 'Alimentación',
    categoryIcon: '🛒',
    categoryColor: '#34d399',
    limitAmount: 100,
    month: 6,
    year: 2026,
    currentSpend: 50,
    percentage: 50,
    ...overrides,
  };
}

describe('budgetStatus', () => {
  it.each([
    [0, 'ok'],
    [79.9, 'ok'],
    [80, 'warning'],
    [99.9, 'warning'],
    [100, 'danger'],
    [150, 'danger'],
  ])('maps %s%% to %s', (percentage, expected) => {
    expect(budgetStatus(Number(percentage))).toBe(expected);
  });
});

describe('BudgetCard', () => {
  it('renders category, spend and limit', () => {
    render(<BudgetCard budget={budget()} />);

    expect(screen.getByText('Alimentación')).toBeInTheDocument();
    expect(screen.getByText(/gastados/)).toBeInTheDocument();
    expect(screen.getByText('50%')).toBeInTheDocument();
  });

  it('shows a green bar below 80%', () => {
    render(<BudgetCard budget={budget({ currentSpend: 50, percentage: 50 })} />);
    const bar = screen.getByRole('progressbar');
    expect(bar).toHaveClass('ok');
    expect(bar).toHaveStyle({ width: '50%' });
  });

  it('shows a warning bar between 80% and 99%', () => {
    render(<BudgetCard budget={budget({ currentSpend: 85, percentage: 85 })} />);
    const bar = screen.getByRole('progressbar');
    expect(bar).toHaveClass('warning');
    expect(bar).toHaveStyle({ width: '85%' });
  });

  it('shows a danger bar capped at 100% when over budget', () => {
    render(<BudgetCard budget={budget({ currentSpend: 150, percentage: 150 })} />);
    const bar = screen.getByRole('progressbar');
    expect(bar).toHaveClass('danger');
    expect(bar).toHaveStyle({ width: '100%' });
    expect(screen.getByText('150%')).toBeInTheDocument();
  });

  it('invokes edit and delete callbacks', async () => {
    const onEdit = vi.fn();
    const onDelete = vi.fn();
    const data = budget();
    render(<BudgetCard budget={data} onEdit={onEdit} onDelete={onDelete} />);

    await userEvent.click(screen.getByRole('button', { name: 'Editar' }));
    await userEvent.click(screen.getByRole('button', { name: 'Eliminar' }));

    expect(onEdit).toHaveBeenCalledWith(data);
    expect(onDelete).toHaveBeenCalledWith(data);
  });

  it('hides actions when no callbacks are provided', () => {
    render(<BudgetCard budget={budget()} />);
    expect(screen.queryByRole('button')).not.toBeInTheDocument();
  });
});
