import React from 'react';
import { Home, Camera, Sun, TrendingUp, Clock } from 'lucide-react';

export default function BottomNav({ activeTab, onTabChange, isUrdu }) {
  const tabs = [
    { id: 'home', label: isUrdu ? 'ہوم' : 'Home', icon: Home },
    { id: 'care', label: isUrdu ? 'کیئر گراف' : 'Care', icon: Sun },
    { id: 'scan', label: isUrdu ? 'سکینر' : 'Scan', icon: Camera, isPrimary: true },
    { id: 'growth', label: isUrdu ? 'گروتھ' : 'Growth', icon: TrendingUp },
    { id: 'history', label: isUrdu ? 'ہسٹری' : 'History', icon: Clock }
  ];

  return (
    <nav style={{ position: 'sticky', bottom: 0, left: 0, right: 0, background: '#fffefa', borderTop: '1px solid #dde6dc', display: 'flex', alignItems: 'center', justifyContent: 'space-around', padding: '8px 10px 12px 10px', zIndex: 30, boxShadow: '0 -4px 16px rgba(0,0,0,0.04)' }}>
      {tabs.map(tab => {
        const Icon = tab.icon;
        const isActive = activeTab === tab.id;

        if (tab.isPrimary) {
          return (
            <button
              key={tab.id}
              onClick={() => onTabChange(tab.id)}
              style={{ display: 'flex', flexDirection: 'column', alignItems: 'center', gap: '2px', background: 'none', border: 'none', cursor: 'pointer', marginTop: '-20px' }}
            >
              <div style={{ width: '48px', height: '48px', borderRadius: '50%', background: 'linear-gradient(135deg, #2a5434 0%, #1b3b24 100%)', color: '#fff', display: 'flex', alignItems: 'center', justifyContent: 'center', boxShadow: '0 8px 18px rgba(27, 59, 36, 0.35)', border: '3px solid #fffefa' }}>
                <Icon size={22} />
              </div>
              <span style={{ fontSize: '10px', fontWeight: 700, color: '#1b3b24' }}>
                {tab.label}
              </span>
            </button>
          );
        }

        return (
          <button
            key={tab.id}
            onClick={() => onTabChange(tab.id)}
            style={{ display: 'flex', flexDirection: 'column', alignItems: 'center', gap: '3px', background: 'none', border: 'none', cursor: 'pointer', color: isActive ? '#2a5434' : '#88a18c', padding: '4px 8px', transition: 'all 0.2s' }}
          >
            <Icon size={18} strokeWidth={isActive ? 2.5 : 1.8} />
            <span style={{ fontSize: '10px', fontWeight: isActive ? 700 : 500 }}>
              {tab.label}
            </span>
          </button>
        );
      })}
    </nav>
  );
}
