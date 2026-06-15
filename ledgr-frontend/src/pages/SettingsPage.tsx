import { useNavigate } from 'react-router-dom';
import { IconMoon, IconSun } from '../components/icons';
import { useAuth } from '../hooks/useAuth';
import { useTheme } from '../hooks/useTheme';

export default function SettingsPage() {
  const { user, logout } = useAuth();
  const { theme, toggleTheme } = useTheme();
  const navigate = useNavigate();

  const handleLogout = async () => {
    await logout();
    navigate('/login');
  };

  return (
    <>
      <div className="page-header">
        <h1>Ajustes</h1>
      </div>

      <div className="card" style={{ marginBottom: '1rem' }}>
        <h2>Perfil</h2>
        <p>
          <strong>{user?.name}</strong>
          <br />
          <span className="muted">{user?.email}</span>
        </p>
        {user?.createdAt && (
          <p className="muted" style={{ marginBottom: 0 }}>
            Miembro desde {new Date(user.createdAt).toLocaleDateString('es-ES')}
          </p>
        )}
      </div>

      <div className="card" style={{ marginBottom: '1rem' }}>
        <h2>Apariencia</h2>
        <div className="page-header" style={{ marginBottom: 0 }}>
          <span>
            Tema actual: <strong>{theme === 'dark' ? 'Oscuro' : 'Claro'}</strong>
          </span>
          <button type="button" className="btn" onClick={toggleTheme} style={{ display: 'flex', alignItems: 'center', gap: '0.4rem' }}>
            {theme === 'dark' ? <><IconSun /> Cambiar a claro</> : <><IconMoon /> Cambiar a oscuro</>}
          </button>
        </div>
      </div>

      <div className="card">
        <h2>Sesión</h2>
        <button type="button" className="btn btn-danger" onClick={handleLogout}>
          Cerrar sesión
        </button>
      </div>
    </>
  );
}
