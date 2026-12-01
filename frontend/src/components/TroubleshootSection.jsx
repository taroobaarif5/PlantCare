import React, { useState, useEffect } from 'react';
import { HelpCircle, Search, ChevronDown, ChevronUp, AlertTriangle, ShieldCheck } from 'lucide-react';
import { api } from '../api';

export default function TroubleshootSection({ isUrdu }) {
  const [items, setItems] = useState([]);
  const [search, setSearch] = useState('');
  const [expandedId, setExpandedId] = useState(null);

  useEffect(() => {
    api.getTroubleshoot().then(setItems);
  }, []);

  const filtered = items.filter(t =>
    t.titleEn.toLowerCase().includes(search.toLowerCase()) ||
    t.titleUr.toLowerCase().includes(search.toLowerCase()) ||
    t.summaryEn.toLowerCase().includes(search.toLowerCase())
  );

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '16px', paddingBottom: '30px' }}>
      {/* Header */}
      <div>
        <h2 style={{ fontSize: '18px', fontWeight: 800, color: '#1b3b24', display: 'flex', alignItems: 'center', gap: '8px' }}>
          <span>🩺</span> {isUrdu ? 'پلانٹ ٹربل شوٹ گائیڈ' : 'Plant Care Troubleshoot'}
        </h2>
        <p style={{ fontSize: '12px', color: '#56705c' }}>
          {isUrdu ? 'پودوں کے عام مسائل، وجوہات اور گھریلو علاج کی اردو اور انگلش معلومات' : 'Bilingual encyclopedia of symptoms, causes, and organic home remedies'}
        </p>
      </div>

      {/* Search Bar */}
      <div style={{ display: 'flex', alignItems: 'center', gap: '8px', background: '#fffefa', border: '1px solid #dde6dc', borderRadius: '16px', padding: '8px 12px' }}>
        <Search size={16} color="#88a18c" />
        <input
          type="text"
          placeholder={isUrdu ? 'مسئلہ تلاش کریں (مثلاً: پیلے پتے)...' : 'Search issues (e.g. yellow leaves)...'}
          value={search}
          onChange={e => setSearch(e.target.value)}
          style={{ border: 'none', outline: 'none', fontSize: '12px', width: '100%', background: 'transparent' }}
        />
      </div>

      {/* Accordion List */}
      <div style={{ display: 'flex', flexDirection: 'column', gap: '10px' }}>
        {filtered.map(item => {
          const isExpanded = expandedId === item.id;
          return (
            <div
              key={item.id}
              style={{ background: '#fffefa', border: '1px solid #dde6dc', borderRadius: '20px', overflow: 'hidden', transition: 'all 0.2s' }}
            >
              <div
                onClick={() => setExpandedId(isExpanded ? null : item.id)}
                style={{ padding: '14px 16px', display: 'flex', alignItems: 'center', justifyContent: 'space-between', cursor: 'pointer' }}
              >
                <div>
                  <span style={{ fontSize: '10px', fontWeight: 700, color: '#2a5434', background: '#e8f1e7', padding: '2px 8px', borderRadius: '8px' }}>
                    {item.category}
                  </span>
                  <h4 style={{ fontSize: '13px', fontWeight: 700, color: '#1b3b24', marginTop: '4px' }} className={isUrdu ? 'urdu-text' : ''}>
                    {isUrdu ? item.titleUr : item.titleEn}
                  </h4>
                </div>
                {isExpanded ? <ChevronUp size={18} color="#2a5434" /> : <ChevronDown size={18} color="#88a18c" />}
              </div>

              {isExpanded && (
                <div style={{ padding: '0 16px 16px 16px', display: 'flex', flexDirection: 'column', gap: '10px', borderTop: '1px solid #f0f5ef' }}>
                  <p style={{ fontSize: '12px', color: '#2b3f2e', lineHeight: 1.5, marginTop: '8px' }} className={isUrdu ? 'urdu-text' : ''}>
                    {isUrdu ? item.summaryUr : item.summaryEn}
                  </p>

                  {/* Causes */}
                  <div style={{ background: '#fffbeb', border: '1px solid #fef3c7', borderRadius: '14px', padding: '10px 12px' }}>
                    <span style={{ fontSize: '11px', fontWeight: 700, color: '#b45309', display: 'flex', alignItems: 'center', gap: '5px' }}>
                      <AlertTriangle size={13} /> {isUrdu ? 'ممکنہ وجوہات:' : 'Likely Causes:'}
                    </span>
                    <ul style={{ paddingLeft: isUrdu ? '0' : '16px', paddingRight: isUrdu ? '16px' : '0', fontSize: '11px', color: '#451a03', marginTop: '4px', display: 'flex', flexDirection: 'column', gap: '3px' }} className={isUrdu ? 'urdu-text' : ''}>
                      {(isUrdu ? item.causesUr : item.causesEn)?.map((c, i) => (
                        <li key={i}>{c}</li>
                      ))}
                    </ul>
                  </div>

                  {/* Remedies */}
                  <div style={{ background: '#f4fbf5', border: '1px solid #d1fae5', borderRadius: '14px', padding: '10px 12px' }}>
                    <span style={{ fontSize: '11px', fontWeight: 700, color: '#047857', display: 'flex', alignItems: 'center', gap: '5px' }}>
                      <ShieldCheck size={13} /> {isUrdu ? 'گھریلو حل اور علاج:' : 'Step-by-Step Remedies:'}
                    </span>
                    <ul style={{ paddingLeft: isUrdu ? '0' : '16px', paddingRight: isUrdu ? '16px' : '0', fontSize: '11px', color: '#064e3b', marginTop: '4px', display: 'flex', flexDirection: 'column', gap: '3px' }} className={isUrdu ? 'urdu-text' : ''}>
                      {(isUrdu ? item.remediesUr : item.remediesEn)?.map((r, i) => (
                        <li key={i}>{r}</li>
                      ))}
                    </ul>
                  </div>
                </div>
              )}
            </div>
          );
        })}
      </div>
    </div>
  );
}
