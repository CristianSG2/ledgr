import { NavLink } from 'react-router-dom';
import {
  IconBudgets,
  IconCategories,
  IconDashboard,
  IconRecurring,
  IconSettings,
  IconStatistics,
  IconTransactions,
} from './icons';
import { LogoFull, LogoMark } from './Logo';

const navItems = [
  { to: '/', label: 'Dashboard', icon: <IconDashboard /> },
  { to: '/transactions', label: 'Transacciones', icon: <IconTransactions /> },
  { to: '/budgets', label: 'Presupuestos', icon: <IconBudgets /> },
  { to: '/statistics', label: 'Estadísticas', icon: <IconStatistics /> },
  { to: '/recurring', label: 'Fijos', icon: <IconRecurring /> },
  { to: '/categories', label: 'Categorías', icon: <IconCategories /> },
];

interface SidebarProps {
  open: boolean;
  onClose: () => void;
}

export default function Sidebar({ open, onClose }: SidebarProps) {
  return (
    <aside className={`sidebar${open ? ' sidebar-open' : ''}`}>
      <div className="sidebar-logo">
        <span className="sidebar-logo-full"><LogoFull /></span>
        <span className="sidebar-logo-mark"><LogoMark /></span>
      </div>
      <nav>
        {navItems.map((item) => (
          <NavLink
            key={item.to}
            to={item.to}
            end={item.to === '/'}
            className={({ isActive }) => `nav-link${isActive ? ' active' : ''}`}
            onClick={onClose}
          >
            <span aria-hidden>{item.icon}</span>
            <span className="nav-label">{item.label}</span>
          </NavLink>
        ))}
        <div className="nav-bottom">
          <NavLink
            to="/settings"
            className={({ isActive }) => `nav-link${isActive ? ' active' : ''}`}
            onClick={onClose}
          >
            <span aria-hidden><IconSettings /></span>
            <span className="nav-label">Ajustes</span>
          </NavLink>
        </div>
      </nav>
    </aside>
  );
}
