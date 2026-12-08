import { useAuth } from '../context/AuthContext';
import { StatusBadge } from './StatusBadge';

export function Layout({ navItems, activeTab, onSelectTab, children }) {
  const { usuario, logout } = useAuth();

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <div className="sidebar-header">
          <div className="brand-mark">SM</div>
          <div>
            <h2>Sistema de Matrículas</h2>
            <span>PUC Minas • DIAW</span>
          </div>
        </div>

        <nav className="sidebar-nav">
          {navItems.map((item) => (
            <button
              key={item.id}
              type="button"
              className={`nav-btn ${activeTab === item.id ? 'active' : ''}`}
              onClick={() => onSelectTab(item.id)}
            >
              <span>{item.label}</span>
              {item.count !== undefined && <span className="badge badge-neutral">{item.count}</span>}
            </button>
          ))}
        </nav>

        <div className="sidebar-footer">
          <div className="user-pill">
            <strong>{usuario?.nome}</strong>
            <small>{usuario?.email}</small>
            <StatusBadge value={usuario?.perfil} />
          </div>
          <button type="button" className="btn btn-ghost-dark" onClick={logout}>
            Sair do Sistema
          </button>
        </div>
      </aside>

      <main className="main-area">{children}</main>
    </div>
  );
}
