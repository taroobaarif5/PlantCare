import React from 'react';
import { Sprout, Globe, User, LogOut } from 'lucide-react';

export default function Header({ user, isUrdu, onToggleLanguage, onOpenAuth, onLogout }) {
  return (
    <header style={{ padding: '16px 20px', display: 'flex', alignItems: 'center', justifyContent: 'space-between', borderBottom: '1px solid #dde6dc', background: '#fffefa', position: 'sticky', top: 0, zIndex: 30 }}>
      {/* Brand */}
      <div style={{ display: 'flex', alignItems: 'center', gap: '8px' }}>
        <div style={{ width: '36px', height: '36px', borderRadius: '12px', background: '#e8f1e7', display: 'flex', alignItems: 'center', justifyContent: 'center', color: '#2a5434' }}>
          <Sprout size={20} />
        </div>
        <div>
          <h1 style={{ fontSize: '16px', fontWeight: 800, color: '#1b3b24', lineHeight: 1 }}>PlantCare</h1>
          <span style={{ fontSize: '9px', fontWeight: 600, color: '#68846e', letterSpacing: '0.5px' }}>BOTANICAL SMART APP</span>
        </div>
      </div>

      {/* Controls: Language Toggle & User Profile */}
      <div style={{ display: 'flex', alignItems: 'center', gap: '8px' }}>
        {/* Language Switch Button */}
        <button
          onClick={onToggleLanguage}
          style={{ display: 'flex', alignItems: 'center', gap: '4px', background: '#f4f8f4', border: '1px solid #d2e3d3', color: '#2a5434', padding: '6px 10px', borderRadius: '12px', fontSize: '11px', fontWeight: 700, cursor: 'pointer' }}
        >
          <Globe size={13} /> {isUrdu ? 'English' : 'اردو'}
        </button>

        {/* User Account / Login Button */}
        {user ? (
          <div style={{ display: 'flex', alignItems: 'center', gap: '6px' }}>
            <span style={{ fontSize: '11px', fontWeight: 700, color: '#1b3b24', background: '#e8f1e7', padding: '6px 10px', borderRadius: '12px' }}>
              🌸 {user.fullName.split(' ')[0]}
            </span>
            <button
              onClick={onLogout}
              title="Logout"
              style={{ background: '#fef2f2', border: 'none', color: '#dc2626', width: '28px', height: '28px', borderRadius: '50%', display: 'flex', alignItems: 'center', justifyContent: 'center', cursor: 'pointer' }}
            >
              <LogOut size={13} />
            </button>
          </div>
        ) : (
          <button
            onClick={onOpenAuth}
            style={{ display: 'flex', alignItems: 'center', gap: '4px', background: '#2a5434', color: '#fff', border: 'none', padding: '6px 12px', borderRadius: '12px', fontSize: '11px', fontWeight: 700, cursor: 'pointer' }}
          >
            <User size={13} /> {isUrdu ? 'لاگ ان' : 'Log In'}
          </button>
        )}
      </div>
    </header>
  );
}
