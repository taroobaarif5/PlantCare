import React, { useState, useEffect } from 'react';
import { Clock, Search, Filter, ShieldCheck, Leaf } from 'lucide-react';
import { api } from '../api';

export default function HistorySection({ user, isUrdu }) {
  const [activeTab, setActiveTab] = useState('activities'); // 'activities' | 'scans'
  const [activities, setActivities] = useState([]);
  const [scans, setScans] = useState([]);
  const [searchQuery, setSearchQuery] = useState('');

  useEffect(() => {
    loadData();
  }, [user]);

  const loadData = async () => {
    const actList = await api.getActivities(user?.id);
    setActivities(actList);
    const scanList = await api.getScans(user?.id);
    setScans(scanList);
  };

  const filteredActivities = activities.filter(a =>
    a.description.toLowerCase().includes(searchQuery.toLowerCase()) ||
    a.activityType.toLowerCase().includes(searchQuery.toLowerCase())
  );

  const filteredScans = scans.filter(s =>
    s.plantSpecies.toLowerCase().includes(searchQuery.toLowerCase()) ||
    s.problemEn.toLowerCase().includes(searchQuery.toLowerCase()) ||
    s.problemUr.toLowerCase().includes(searchQuery.toLowerCase())
  );

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '16px', paddingBottom: '30px' }}>
      {/* Header */}
      <div>
        <h2 style={{ fontSize: '18px', fontWeight: 800, color: '#1b3b24', display: 'flex', alignItems: 'center', gap: '8px' }}>
          <span>🕒</span> {isUrdu ? 'روزمرہ سرگرمی اور سکین ہسٹری' : 'Daily Usage & Care History'}
        </h2>
        <p style={{ fontSize: '12px', color: '#56705c' }}>
          {isUrdu ? 'آپ کے اکاؤنٹ کے تمام سکینز اور لاگز مستقل طور پر محفوظ ہیں' : 'Persistent audit log of scans, logins, and plant treatments'}
        </p>
      </div>

      {/* Tabs */}
      <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', background: '#e8f1e7', padding: '4px', borderRadius: '16px' }}>
        <button
          onClick={() => setActiveTab('activities')}
          style={{ padding: '8px', border: 'none', borderRadius: '12px', fontSize: '12px', fontWeight: 700, cursor: 'pointer', background: activeTab === 'activities' ? '#fff' : 'transparent', color: activeTab === 'activities' ? '#1b3b24' : '#56705c', transition: 'all 0.2s' }}
        >
          📜 {isUrdu ? 'سرگرمی لاگز' : 'Activity Logs'}
        </button>
        <button
          onClick={() => setActiveTab('scans')}
          style={{ padding: '8px', border: 'none', borderRadius: '12px', fontSize: '12px', fontWeight: 700, cursor: 'pointer', background: activeTab === 'scans' ? '#fff' : 'transparent', color: activeTab === 'scans' ? '#1b3b24' : '#56705c', transition: 'all 0.2s' }}
        >
          🔬 {isUrdu ? 'پلانٹ سکینز' : 'Plant Scans'}
        </button>
      </div>

      {/* Search Bar */}
      <div style={{ display: 'flex', alignItems: 'center', gap: '8px', background: '#fffefa', border: '1px solid #dde6dc', borderRadius: '16px', padding: '8px 12px' }}>
        <Search size={16} color="#88a18c" />
        <input
          type="text"
          placeholder={isUrdu ? 'ہسٹری میں تلاش کریں...' : 'Search records...'}
          value={searchQuery}
          onChange={e => setSearchQuery(e.target.value)}
          style={{ border: 'none', outline: 'none', fontSize: '12px', width: '100%', background: 'transparent' }}
        />
      </div>

      {/* Activities Tab */}
      {activeTab === 'activities' && (
        <div style={{ display: 'flex', flexDirection: 'column', gap: '8px' }}>
          {filteredActivities.length === 0 ? (
            <p style={{ textAlign: 'center', padding: '30px', color: '#88a18c', fontSize: '12px' }}>
              {isUrdu ? 'کوئی سرگرمی نہیں ملی' : 'No activities recorded yet'}
            </p>
          ) : (
            filteredActivities.map(a => (
              <div key={a.id} style={{ background: '#fffefa', border: '1px solid #dde6dc', borderRadius: '16px', padding: '12px', display: 'flex', alignItems: 'flex-start', gap: '10px' }}>
                <div style={{ width: '32px', height: '32px', borderRadius: '10px', background: '#e8f1e7', display: 'flex', alignItems: 'center', justifyContent: 'center', color: '#2a5434', flexShrink: 0 }}>
                  <Clock size={16} />
                </div>
                <div style={{ flex: 1 }}>
                  <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between' }}>
                    <span style={{ fontSize: '11px', fontWeight: 700, color: '#2a5434', background: '#f0f7f0', padding: '2px 8px', borderRadius: '8px' }}>
                      {a.activityType}
                    </span>
                    <span style={{ fontSize: '10px', color: '#88a18c' }}>{a.timestamp}</span>
                  </div>
                  <p style={{ fontSize: '12px', color: '#2b3f2e', marginTop: '4px', lineHeight: 1.4 }}>
                    {a.description}
                  </p>
                </div>
              </div>
            ))
          )}
        </div>
      )}

      {/* Scans Tab */}
      {activeTab === 'scans' && (
        <div style={{ display: 'flex', flexDirection: 'column', gap: '10px' }}>
          {filteredScans.length === 0 ? (
            <p style={{ textAlign: 'center', padding: '30px', color: '#88a18c', fontSize: '12px' }}>
              {isUrdu ? 'کوئی محفوظ شدہ سکین موجود نہیں' : 'No saved plant scans yet'}
            </p>
          ) : (
            filteredScans.map(s => (
              <div key={s.id} style={{ background: '#fffefa', border: '1px solid #dde6dc', borderRadius: '18px', padding: '14px', display: 'flex', flexDirection: 'column', gap: '8px' }}>
                <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between' }}>
                  <span style={{ fontSize: '13px', fontWeight: 700, color: '#1b3b24', display: 'flex', alignItems: 'center', gap: '6px' }}>
                    <Leaf size={14} color="#2a5434" /> {s.plantSpecies}
                  </span>
                  <span style={{ fontSize: '10px', color: '#88a18c' }}>{s.scannedAt}</span>
                </div>
                <div style={{ background: '#f5f9f4', padding: '8px 10px', borderRadius: '10px', display: 'flex', flexDirection: 'column', gap: '3px' }}>
                  <span style={{ fontSize: '12px', fontWeight: 700, color: '#dc2626' }}>
                    {isUrdu ? s.problemUr : s.problemEn}
                  </span>
                  <p style={{ fontSize: '11px', color: '#56705c', lineHeight: 1.3 }}>
                    {isUrdu ? s.diagnosisUr : s.diagnosisEn}
                  </p>
                </div>
                <p style={{ fontSize: '11px', color: '#2a5434', lineHeight: 1.3 }}>
                  <b>{isUrdu ? 'علاج:' : 'Remedy:'}</b> {isUrdu ? s.remedyUr : s.remedyEn}
                </p>
              </div>
            ))
          )}
        </div>
      )}
    </div>
  );
}
