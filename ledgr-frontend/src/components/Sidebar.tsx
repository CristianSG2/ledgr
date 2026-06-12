import { NavLink } from 'react-router-dom';

const navItems = [
  { to: '/', label: 'Dashboard', icon: '📊' },
  { to: '/transactions', label: 'Transacciones', icon: '💸' },
  { to: '/budgets', label: 'Presupuestos', icon: '🎯' },
  { to: '/statistics', label: 'Estadísticas', icon: '📈' },
  { to: '/recurring', label: 'Fijos', icon: '🔁' },
  { to: '/categories', label: 'Categorías', icon: '🏷️' },
];

export default function Sidebar() {
  return (
    <aside className="sidebar">
      <div className="sidebar-logo">Ledgr</div>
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
            <span aria-hidden>⚙️</span>
            Ajustes
          </NavLink>
        </div>
      </nav>
    </aside>
  );
}
