import { MONTH_NAMES } from '../utils/format';

interface MonthPickerProps {
  month: number;
  year: number;
  onChange: (month: number, year: number) => void;
}

export default function MonthPicker({ month, year, onChange }: MonthPickerProps) {
  const previous = () => {
    if (month === 1) onChange(12, year - 1);
    else onChange(month - 1, year);
  };
  const next = () => {
    if (month === 12) onChange(1, year + 1);
    else onChange(month + 1, year);
  };

  return (
    <div className="month-picker">
      <button type="button" className="btn btn-ghost btn-sm" onClick={previous} aria-label="Mes anterior">
        ‹
      </button>
      <strong>
        {MONTH_NAMES[month - 1]} {year}
      </strong>
      <button type="button" className="btn btn-ghost btn-sm" onClick={next} aria-label="Mes siguiente">
        ›
      </button>
    </div>
  );
}
