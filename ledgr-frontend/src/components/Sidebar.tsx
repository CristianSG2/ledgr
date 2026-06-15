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
import { LogoFull } from './Logo';

const navItems = [
  { to: '/', label: 'Dashboard', icon: <IconDashboard /> },
  { to: '/transactions', label: 'Transacciones', icon: <IconTransactions /> },
  { to: '/budgets', label: 'Presupuestos', icon: <IconBudgets /> },
  { to: '/statistics', label: 'Estadísticas', icon: <IconStatistics /> },
  { to: '/recurring', label: 'Fijos', icon: <IconRecurring /> },
  { to: '/categories', label: 'Categorías', icon: <IconCategories /> },
];

export default function Sidebar() {
  return (
    <aside className="sidebar">
      <div className="sidebar-logo">
        <LogoFull />
      </div>
      <nav>
        {navItems.map((item) => (
          <NavLink
            key={item.to}
            to={item.to}
            end={item.to === '/'}
            className={({ isActive }) => `nav-link${isActive ? ' active' : ''}`}
          >
            <span aria-hidden>{item.icon}</span>
            {item.label}
          </NavLink>
        ))}
        <div className="nav-bottom">
          <NavLink
            to="/settings"
            className={({ isActive }) => `nav-link${isActive ? ' active' : ''}`}
          >
            <span aria-hidden><IconSettings /></span>
            Ajustes
          </NavLink>
        </div>
      </nav>
    </aside>
  );
}
