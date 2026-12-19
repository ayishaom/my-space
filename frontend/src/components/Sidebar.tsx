import { useState } from 'react';
import './Sidebar.css';

export type OrbicPage =
  | 'overview'
  | 'jobs'
  | 'matches'
  | 'applications'
  | 'tasks'
  | 'reminders';

type SidebarProps = {
  activePage: OrbicPage;
  onNavigate: (page: OrbicPage) => void;
};

const navigation: {
  id: OrbicPage;
  label: string;
  symbol: string;
}[] = [
  { id: 'overview', label: 'Overview', symbol: '⌂' },
  { id: 'jobs', label: 'Explore Jobs', symbol: '◇' },
  { id: 'matches', label: 'Best Matches', symbol: '✧' },
  { id: 'applications', label: 'Applications', symbol: '▤' },
  { id: 'tasks', label: 'My Tasks', symbol: '✓' },
  { id: 'reminders', label: 'Reminders', symbol: '◷' },
];

export default function Sidebar({
  activePage,
  onNavigate,
}: SidebarProps) {
  const [menuOpen, setMenuOpen] = useState(false);

  function handleNavigate(page: OrbicPage) {
    onNavigate(page);
    setMenuOpen(false);
  }

  return (
    <aside className="orbic-sidebar">
      <div className="orbic-sidebar-top">
        <div className="orbic-sidebar-brand">
          <span className="orbic-brand-flower" aria-hidden="true">
            ✿
          </span>
          <h1>my space.</h1>
          <p>Where your plans come together, beautifully.</p>
        </div>

        <button
          type="button"
          className="orbic-mobile-menu-button"
          aria-label={menuOpen ? 'Close navigation menu' : 'Open navigation menu'}
          aria-expanded={menuOpen}
          aria-controls="orbic-main-navigation"
          onClick={() => setMenuOpen((previous) => !previous)}
        >
          <span aria-hidden="true">{menuOpen ? '✕' : '☰'}</span>
          <span>{menuOpen ? 'Close' : 'Menu'}</span>
        </button>
      </div>

      <nav
        id="orbic-main-navigation"
        className={`orbic-sidebar-nav ${menuOpen ? 'orbic-nav-open' : ''}`}
        aria-label="Main navigation"
      >
        <span className="orbic-sidebar-label">WORKSPACE</span>

        {navigation.map((item) => (
          <button
            key={item.id}
            type="button"
            className={`orbic-nav-item ${
              activePage === item.id ? 'active' : ''
            }`}
            aria-current={activePage === item.id ? 'page' : undefined}
            onClick={() => handleNavigate(item.id)}
          >
            <span className="orbic-nav-symbol" aria-hidden="true">
              {item.symbol}
            </span>
            <span>{item.label}</span>
          </button>
        ))}
      </nav>

      <div className="orbic-sidebar-footer">
        <span aria-hidden="true">✿</span>
        <p>Little steps, lovely progress.</p>
      </div>
    </aside>
  );
}
