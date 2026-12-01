import React, { useState } from 'react';
import CareGauges from './CareGauges';

export default function CareGraphView({ profiles, isUrdu }) {
  const [selectedId, setSelectedId] = useState(profiles[0]?.speciesId || 'monstera');

  const profile = profiles.find(p => p.speciesId === selectedId) || profiles[0];

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '16px', paddingBottom: '30px' }}>
      {/* Header */}
      <div>
        <h2 style={{ fontSize: '18px', fontWeight: 800, color: '#1b3b24', display: 'flex', alignItems: 'center', gap: '8px' }}>
          <span>📊</span> {isUrdu ? 'پودوں کی دیکھ بھال کا گراف' : 'Plant-Specific Care Graphs'}
        </h2>
        <p style={{ fontSize: '12px', color: '#56705c' }}>
          {isUrdu ? 'کسی بھی پودے کا انتخاب کریں اور اس کی مکمل دھوپ، پانی اور نمی کی شرائط دیکھیں' : 'Horticultural care profiles across all supported species'}
        </p>
      </div>

      {/* Species Selector Bar */}
      <div style={{ background: '#fffefa', border: '1px solid #dde6dc', borderRadius: '20px', padding: '14px 16px', display: 'flex', flexDirection: 'column', gap: '8px' }}>
        <label style={{ fontSize: '12px', fontWeight: 700, color: '#2a5434' }}>
          {isUrdu ? 'پودے کی قسم منتخب کریں:' : 'Select Botanical Species:'}
        </label>
        <select
          value={selectedId}
          onChange={e => setSelectedId(e.target.value)}
          style={{ width: '100%', padding: '10px 12px', borderRadius: '12px', border: '1px solid #cbd9cc', fontSize: '13px', background: '#fbfdfa', fontWeight: 600, color: '#1b3b24', outline: 'none' }}
        >
          {profiles.map(p => (
            <option key={p.speciesId} value={p.speciesId}>
              {p.commonName} ({p.scientificName}) — {p.category}
            </option>
          ))}
        </select>
        {profile && (
          <p style={{ fontSize: '11px', color: '#68846e', lineHeight: 1.4, marginTop: '2px' }}>
            {profile.description}
          </p>
        )}
      </div>

      {/* Main Gauges Card */}
      {profile && (
        <div style={{ background: '#fffefa', border: '1px solid #dde6dc', borderRadius: '24px', padding: '16px' }}>
          <CareGauges profile={profile} isUrdu={isUrdu} />
        </div>
      )}
    </div>
  );
}
