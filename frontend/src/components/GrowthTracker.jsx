import React, { useState, useEffect } from 'react';
import { Plus, Trash2, TrendingUp, Calendar, AlertCircle } from 'lucide-react';
import { api } from '../api';

export default function GrowthTracker({ user, isUrdu, onRecordAdded }) {
  const [plants, setPlants] = useState([]);
  const [selectedPlantId, setSelectedPlantId] = useState('');
  const [records, setRecords] = useState([]);
  const [showAddPlant, setShowAddPlant] = useState(false);
  const [newPlantName, setNewPlantName] = useState('');
  const [newSpeciesId, setNewSpeciesId] = useState('monstera');
  const [heightInput, setHeightInput] = useState('');
  const [healthStatus, setHealthStatus] = useState('Healthy');
  const [notesInput, setNotesInput] = useState('');

  useEffect(() => {
    loadPlants();
  }, [user]);

  useEffect(() => {
    if (selectedPlantId) {
      loadGrowthRecords(selectedPlantId);
    } else {
      setRecords([]);
    }
  }, [selectedPlantId]);

  const loadPlants = async () => {
    const list = await api.getPlants(user?.id);
    setPlants(list);
    if (list.length > 0 && !selectedPlantId) {
      setSelectedPlantId(list[0].id);
    }
  };

  const loadGrowthRecords = async (plantId) => {
    const data = await api.getGrowth(plantId, user?.id);
    setRecords(data);
  };

  const handleCreatePlant = async (e) => {
    e.preventDefault();
    if (!newPlantName.trim()) return;
    await api.addPlant({
      userId: user?.id || 1,
      plantName: newPlantName.trim(),
      speciesId: newSpeciesId,
      notes: ''
    });
    setNewPlantName('');
    setShowAddPlant(false);
    await loadPlants();
  };

  const handleAddMeasurement = async (e) => {
    e.preventDefault();
    const h = parseFloat(heightInput);
    if (isNaN(h) || h <= 0) return;

    await api.addGrowth({
      userId: user?.id || 1,
      plantId: selectedPlantId,
      heightCm: h,
      healthStatus,
      notes: notesInput
    });

    setHeightInput('');
    setNotesInput('');
    await loadGrowthRecords(selectedPlantId);
    if (onRecordAdded) onRecordAdded();
  };

  const handleDeleteRecord = async (id) => {
    await api.deleteGrowth(id, user?.id);
    await loadGrowthRecords(selectedPlantId);
  };

  // SVG Growth Chart Coordinates Calculation
  const renderChart = () => {
    if (!records || records.length === 0) {
      return (
        <div style={{ padding: '36px 16px', textAlign: 'center', color: '#68846e', fontSize: '12px' }}>
          🌱 {isUrdu ? 'ابھی تک کوئی پیمائش درج نہیں ہوئی۔ نیچے پودے کا قد درج کریں!' : 'No growth records yet. Log your first measurement below to start the curve!'}
        </div>
      );
    }

    const width = 380;
    const height = 180;
    const padding = 32;

    const heights = records.map(r => r.heightCm);
    let minH = Math.min(...heights);
    let maxH = Math.max(...heights);
    if (minH === maxH) {
      minH = Math.max(0, minH - 5);
      maxH += 5;
    } else {
      minH = Math.max(0, minH - 2);
      maxH += 2;
    }

    const points = records.map((r, i) => {
      const x = records.length === 1 ? width / 2 : padding + (i / (records.length - 1)) * (width - padding * 2);
      const normY = (r.heightCm - minH) / (maxH - minH);
      const y = height - padding - normY * (height - padding * 2);
      return { x, y, r };
    });

    const pathData = points.reduce((acc, pt, i) => {
      return i === 0 ? `M ${pt.x} ${pt.y}` : `${acc} L ${pt.x} ${pt.y}`;
    }, '');

    return (
      <div style={{ position: 'relative', width: '100%', overflowX: 'auto' }}>
        <svg viewBox={`0 0 ${width} ${height}`} style={{ width: '100%', height: 'auto', overflow: 'visible' }}>
          {/* Subtle Grid Lines */}
          {[0, 0.5, 1].map((ratio, idx) => {
            const y = height - padding - ratio * (height - padding * 2);
            const val = (minH + ratio * (maxH - minH)).toFixed(1);
            return (
              <g key={idx}>
                <line x1={padding} y1={y} x2={width - padding} y2={y} stroke="#e4ede3" strokeWidth="1" strokeDasharray="3 3" />
                <text x={padding - 6} y={y + 3} textAnchor="end" fontSize="9" fill="#88a18c">{val} cm</text>
              </g>
            );
          })}

          {/* Connected Path */}
          {records.length > 1 && (
            <path d={pathData} fill="none" stroke="#2a5434" strokeWidth="3" strokeLinecap="round" strokeLinejoin="round" />
          )}

          {/* Data Points */}
          {points.map((pt, idx) => (
            <g key={idx}>
              <circle cx={pt.x} cy={pt.y} r="5" fill="#e27e78" stroke="#fff" strokeWidth="2" />
              <text x={pt.x} y={pt.y - 8} textAnchor="middle" fontSize="10" fontWeight="700" fill="#1b3b24">
                {pt.r.heightCm} cm
              </text>
              <text x={pt.x} y={height - 10} textAnchor="middle" fontSize="8" fill="#88a18c">
                {pt.r.recordedAt ? pt.r.recordedAt.split(' ')[0].slice(5) : `Log ${idx + 1}`}
              </text>
            </g>
          ))}
        </svg>
      </div>
    );
  };

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '16px', paddingBottom: '30px' }}>
      {/* Header */}
      <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between' }}>
        <div>
          <h2 style={{ fontSize: '18px', fontWeight: 800, color: '#1b3b24', display: 'flex', alignItems: 'center', gap: '8px' }}>
            <span>🌱</span> {isUrdu ? 'پودے کی نشوونما کا ٹریکر' : 'Plant Growth Tracker'}
          </h2>
          <p style={{ fontSize: '12px', color: '#56705c' }}>
            {isUrdu ? 'اپنے پودوں کے قد کی پیمائش محفوظ کریں اور گروتھ کرو دیکھیں' : 'Log plant height over time to plot authentic growth curves'}
          </p>
        </div>
        <button
          onClick={() => setShowAddPlant(!showAddPlant)}
          style={{ display: 'flex', alignItems: 'center', gap: '5px', fontSize: '11px', fontWeight: 700, color: '#fff', background: '#2a5434', border: 'none', padding: '7px 12px', borderRadius: '14px', cursor: 'pointer' }}
        >
          <Plus size={14} /> {isUrdu ? 'نیا پودا' : 'Add Plant'}
        </button>
      </div>

      {/* Add New Plant Form Modal/Accordion */}
      {showAddPlant && (
        <form onSubmit={handleCreatePlant} style={{ background: '#f5f9f4', border: '1px solid #d2e3d3', borderRadius: '20px', padding: '16px', display: 'flex', flexDirection: 'column', gap: '10px' }}>
          <h4 style={{ fontSize: '13px', fontWeight: 700, color: '#1b3b24' }}>
            {isUrdu ? 'نیا پودا رجسٹر کریں' : 'Register New Plant'}
          </h4>
          <input
            type="text"
            placeholder={isUrdu ? 'پودے کا نام (مثلاً: منی پلانٹ)' : 'Plant Nickname (e.g., Living Room Monstera)'}
            value={newPlantName}
            onChange={e => setNewPlantName(e.target.value)}
            style={{ width: '100%', padding: '10px 12px', borderRadius: '12px', border: '1px solid #cbd9cc', fontSize: '12px', outline: 'none' }}
          />
          <div style={{ display: 'flex', gap: '8px' }}>
            <select
              value={newSpeciesId}
              onChange={e => setNewSpeciesId(e.target.value)}
              style={{ flex: 1, padding: '10px 12px', borderRadius: '12px', border: '1px solid #cbd9cc', fontSize: '12px', background: '#fff' }}
            >
              <option value="monstera">Monstera Deliciosa</option>
              <option value="snake_plant">Snake Plant</option>
              <option value="peace_lily">Peace Lily</option>
              <option value="rose">Garden Rose</option>
              <option value="sweet_basil">Sweet Basil</option>
              <option value="fiddle_leaf_fig">Fiddle Leaf Fig</option>
            </select>
            <button type="submit" style={{ background: '#2a5434', color: '#fff', border: 'none', padding: '10px 16px', borderRadius: '12px', fontSize: '12px', fontWeight: 700, cursor: 'pointer' }}>
              {isUrdu ? 'محفوظ کریں' : 'Save'}
            </button>
          </div>
        </form>
      )}

      {/* Plant Selector Bar */}
      <div style={{ background: '#fffefa', border: '1px solid #dde6dc', borderRadius: '18px', padding: '12px 14px', display: 'flex', alignItems: 'center', gap: '10px' }}>
        <span style={{ fontSize: '12px', fontWeight: 700, color: '#2a5434' }}>
          {isUrdu ? 'منتخب پودا:' : 'Active Plant:'}
        </span>
        {plants.length > 0 ? (
          <select
            value={selectedPlantId}
            onChange={e => setSelectedPlantId(e.target.value)}
            style={{ flex: 1, padding: '6px 10px', borderRadius: '10px', border: '1px solid #cbd9cc', fontSize: '12px', background: '#fbfdfa', fontWeight: 600, color: '#1b3b24' }}
          >
            {plants.map(p => (
              <option key={p.id} value={p.id}>{p.plantName}</option>
            ))}
          </select>
        ) : (
          <span style={{ fontSize: '12px', color: '#88a18c' }}>{isUrdu ? 'کوئی پودا رجسٹر نہیں ہے' : 'No plants registered yet'}</span>
        )}
      </div>

      {/* Interactive Growth Chart Card */}
      <div style={{ background: '#fffefa', border: '1px solid #dde6dc', borderRadius: '24px', padding: '16px', display: 'flex', flexDirection: 'column', gap: '8px' }}>
        <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between' }}>
          <h4 style={{ fontSize: '13px', fontWeight: 700, color: '#1b3b24', display: 'flex', alignItems: 'center', gap: '6px' }}>
            <TrendingUp size={16} color="#2a5434" /> {isUrdu ? 'نشوونما کا ٹرینڈ گراف' : 'Height Growth Trajectory'}
          </h4>
          {records.length > 0 && (
            <span style={{ fontSize: '11px', fontWeight: 700, color: '#e27e78' }}>
              {isUrdu ? 'موجودہ قد:' : 'Latest:'} {records[records.length - 1].heightCm} cm
            </span>
          )}
        </div>
        {renderChart()}
      </div>

      {/* Log Measurement Form */}
      {selectedPlantId && (
        <form onSubmit={handleAddMeasurement} style={{ background: '#fffefa', border: '1px solid #dde6dc', borderRadius: '24px', padding: '16px', display: 'flex', flexDirection: 'column', gap: '12px' }}>
          <h4 style={{ fontSize: '13px', fontWeight: 700, color: '#1b3b24' }}>
            📏 {isUrdu ? 'نئی پیمائش درج کریں' : 'Log New Measurement'}
          </h4>
          <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '10px' }}>
            <div>
              <label style={{ fontSize: '11px', color: '#56705c', display: 'block', marginBottom: '4px' }}>
                {isUrdu ? 'قد (سینٹی میٹر میں):' : 'Height in cm (e.g. 24.5):'}
              </label>
              <input
                type="number"
                step="0.1"
                placeholder="24.5"
                value={heightInput}
                onChange={e => setHeightInput(e.target.value)}
                style={{ width: '100%', padding: '10px 12px', borderRadius: '12px', border: '1px solid #cbd9cc', fontSize: '12px', outline: 'none' }}
                required
              />
            </div>
            <div>
              <label style={{ fontSize: '11px', color: '#56705c', display: 'block', marginBottom: '4px' }}>
                {isUrdu ? 'صحت کی حالت:' : 'Health Condition:'}
              </label>
              <select
                value={healthStatus}
                onChange={e => setHealthStatus(e.target.value)}
                style={{ width: '100%', padding: '10px 12px', borderRadius: '12px', border: '1px solid #cbd9cc', fontSize: '12px', background: '#fff' }}
              >
                <option value="Healthy">{isUrdu ? 'صحت مند' : 'Healthy'}</option>
                <option value="New Shoots">{isUrdu ? 'نئی شاخیں' : 'New Shoots'}</option>
                <option value="Recovering">{isUrdu ? 'بحالی' : 'Recovering'}</option>
                <option value="Stressed">{isUrdu ? 'تناؤ' : 'Stressed'}</option>
              </select>
            </div>
          </div>

          <input
            type="text"
            placeholder={isUrdu ? 'اضافی نوٹس (مثلاً: نیا پتہ نکلا)' : 'Care observations / Notes'}
            value={notesInput}
            onChange={e => setNotesInput(e.target.value)}
            style={{ width: '100%', padding: '10px 12px', borderRadius: '12px', border: '1px solid #cbd9cc', fontSize: '12px', outline: 'none' }}
          />

          <button
            type="submit"
            style={{ background: '#2a5434', color: '#fff', border: 'none', padding: '12px', borderRadius: '16px', fontSize: '12px', fontWeight: 700, cursor: 'pointer' }}
          >
            {isUrdu ? 'پیمائش محفوظ کریں' : 'Save Measurement'}
          </button>
        </form>
      )}

      {/* Measurement Records History Table */}
      {records.length > 0 && (
        <div style={{ background: '#fffefa', border: '1px solid #dde6dc', borderRadius: '24px', padding: '16px' }}>
          <h4 style={{ fontSize: '13px', fontWeight: 700, color: '#1b3b24', marginBottom: '10px' }}>
            📋 {isUrdu ? 'ماضی کی پیمائشیں' : 'Measurement Log History'}
          </h4>
          <div style={{ display: 'flex', flexDirection: 'column', gap: '8px' }}>
            {records.map(r => (
              <div key={r.id} style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', padding: '10px 12px', background: '#fbfdfa', border: '1px solid #eef4ee', borderRadius: '14px' }}>
                <div>
                  <span style={{ fontSize: '13px', fontWeight: 700, color: '#1b3b24' }}>{r.heightCm} cm</span>
                  <span style={{ fontSize: '10px', background: '#e8f1e7', color: '#2a5434', padding: '2px 6px', borderRadius: '8px', marginLeft: '6px' }}>
                    {r.healthStatus}
                  </span>
                  <p style={{ fontSize: '10px', color: '#88a18c', marginTop: '2px' }}>{r.recordedAt}</p>
                </div>
                <button
                  onClick={() => handleDeleteRecord(r.id)}
                  style={{ background: 'none', border: 'none', color: '#dc2626', cursor: 'pointer', padding: '4px' }}
                >
                  <Trash2 size={15} />
                </button>
              </div>
            ))}
          </div>
        </div>
      )}
    </div>
  );
}
