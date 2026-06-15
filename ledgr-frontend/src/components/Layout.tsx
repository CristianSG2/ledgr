import { useState } from 'react';
import { Outlet } from 'react-router-dom';
import { IconMenu } from './icons';
import Sidebar from './Sidebar';

export default function Layout() {
  const [open, setOpen] = useState(false);

  return (
    <div className="app-shell">
      <button
        type="button"
        className="hamburger"
        aria-label="Abrir menú"
        onClick={() => setOpen(true)}
      >
        <IconMenu />
      </button>

      {open && (
        <div className="sidebar-backdrop" onClick={() => setOpen(false)} />
      )}

      <Sidebar open={open} onClose={() => setOpen(false)} />

      <main className="main-content">
        <Outlet />
      </main>
    </div>
  );
}
