import React from 'react';
import { Sun, Droplets, Thermometer, CloudRain, Layers, Info } from 'lucide-react';

export default function CareGauges({ profile, isUrdu }) {
  if (!profile) return null;

  const sunHours = profile.sunlightHours || 6;
  const sunPercent = Math.min(100, Math.round((sunHours / 12) * 100));

  const waterDays = profile.wateringIntervalDays || 7;
  const waterPercent = Math.min(100, Math.max(15, Math.round((1 - waterDays / 16) * 100)));

  const minTemp = profile.minTempC || 18;
  const maxTemp = profile.maxTempC || 28;
  const tempStart = Math.max(0, Math.round(((minTemp - 10) / 25) * 100));
  const tempWidth = Math.max(20, Math.round(((maxTemp - minTemp) / 25) * 100));

  const humidity = profile.humidityPercent || 60;

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '14px' }}>
      {/* Header */}
      <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between' }}>
        <div>
          <h3 style={{ fontSize: '16px', fontWeight: 700, color: '#1b3b24', display: 'flex', alignItems: 'center', gap: '6px' }}>
            <span>🌿</span> {isUrdu ? 'پودے کی دیکھ بھال کا گراف' : 'Botanical Care Requirements'}
          </h3>
          <p style={{ fontSize: '12px', color: '#56705c' }}>
            {profile.commonName} ({profile.scientificName})
          </p>
        </div>
        <span style={{ fontSize: '11px', fontWeight: 600, background: '#e8f1e7', color: '#2a5434', padding: '4px 10px', borderRadius: '12px' }}>
          {profile.careDifficulty || 'Easy'}
        </span>
      </div>

      {/* Grid of 4 Core Gauges */}
      <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '10px' }}>
        {/* 1. Sunlight */}
        <div style={{ background: '#fffefa', border: '1px solid #dde6dc', borderRadius: '18px', padding: '12px', display: 'flex', flexDirection: 'column', gap: '8px' }}>
          <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between' }}>
            <span style={{ fontSize: '12px', fontWeight: 600, color: '#8a6414', display: 'flex', alignItems: 'center', gap: '5px' }}>
              <Sun size={15} color="#eab308" /> {isUrdu ? 'دھوپ کی ضرورت' : 'Sunlight Need'}
            </span>
            <span style={{ fontSize: '11px', fontWeight: 700, color: '#ca8a04' }}>{sunHours}h / day</span>
          </div>
          {/* Progress Bar */}
          <div style={{ width: '100%', height: '8px', background: '#fef9c3', borderRadius: '999px', overflow: 'hidden' }}>
            <div style={{ width: `${sunPercent}%`, height: '100%', background: 'linear-gradient(90deg, #facc15, #eab308)', borderRadius: '999px' }} />
          </div>
          <p style={{ fontSize: '11px', color: '#56705c', lineHeight: 1.3 }}>{profile.lightType}</p>
        </div>

        {/* 2. Watering */}
        <div style={{ background: '#fffefa', border: '1px solid #dde6dc', borderRadius: '18px', padding: '12px', display: 'flex', flexDirection: 'column', gap: '8px' }}>
          <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between' }}>
            <span style={{ fontSize: '12px', fontWeight: 600, color: '#1d4ed8', display: 'flex', alignItems: 'center', gap: '5px' }}>
              <Droplets size={15} color="#3b82f6" /> {isUrdu ? 'پانی کا نظام' : 'Watering Routine'}
            </span>
            <span style={{ fontSize: '11px', fontWeight: 700, color: '#2563eb' }}>{waterDays}d {isUrdu ? 'وقفہ' : 'cycle'}</span>
          </div>
          {/* Progress Bar */}
          <div style={{ width: '100%', height: '8px', background: '#dbeafe', borderRadius: '999px', overflow: 'hidden' }}>
            <div style={{ width: `${waterPercent}%`, height: '100%', background: 'linear-gradient(90deg, #60a5fa, #3b82f6)', borderRadius: '999px' }} />
          </div>
          <p style={{ fontSize: '11px', color: '#56705c', lineHeight: 1.3 }}>
            {isUrdu ? 'اوپر کی 2 انچ مٹی سوکھنے پر دیں' : 'Water when top 2" soil is dry'}
          </p>
        </div>

        {/* 3. Temperature */}
        <div style={{ background: '#fffefa', border: '1px solid #dde6dc', borderRadius: '18px', padding: '12px', display: 'flex', flexDirection: 'column', gap: '8px' }}>
          <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between' }}>
            <span style={{ fontSize: '12px', fontWeight: 600, color: '#be123c', display: 'flex', alignItems: 'center', gap: '5px' }}>
              <Thermometer size={15} color="#f43f5e" /> {isUrdu ? 'درجہ حرارت' : 'Temperature'}
            </span>
            <span style={{ fontSize: '11px', fontWeight: 700, color: '#e11d48' }}>{minTemp}-{maxTemp}°C</span>
          </div>
          {/* Range Bar */}
          <div style={{ width: '100%', height: '8px', background: '#ffe4e6', borderRadius: '999px', position: 'relative' }}>
            <div style={{ position: 'absolute', left: `${tempStart}%`, width: `${tempWidth}%`, height: '100%', background: 'linear-gradient(90deg, #fb7185, #e11d48)', borderRadius: '999px' }} />
          </div>
          <p style={{ fontSize: '11px', color: '#56705c', lineHeight: 1.3 }}>
            {isUrdu ? 'ٹھنڈی ہوا کے جھونکوں سے بچائیں' : 'Protect from cold drafts (<14°C)'}
          </p>
        </div>

        {/* 4. Humidity */}
        <div style={{ background: '#fffefa', border: '1px solid #dde6dc', borderRadius: '18px', padding: '12px', display: 'flex', flexDirection: 'column', gap: '8px' }}>
          <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between' }}>
            <span style={{ fontSize: '12px', fontWeight: 600, color: '#047857', display: 'flex', alignItems: 'center', gap: '5px' }}>
              <CloudRain size={15} color="#10b981" /> {isUrdu ? 'ہوا کی نمی' : 'Humidity'}
            </span>
            <span style={{ fontSize: '11px', fontWeight: 700, color: '#059669' }}>{humidity}% RH</span>
          </div>
          {/* Progress Bar */}
          <div style={{ width: '100%', height: '8px', background: '#d1fae5', borderRadius: '999px', overflow: 'hidden' }}>
            <div style={{ width: `${humidity}%`, height: '100%', background: 'linear-gradient(90deg, #34d399, #10b981)', borderRadius: '999px' }} />
          </div>
          <p style={{ fontSize: '11px', color: '#56705c', lineHeight: 1.3 }}>
            {humidity >= 60 ? (isUrdu ? 'زیادہ نمی درکار ہے' : 'Prefers pebble tray or mister') : (isUrdu ? 'عام نمی مناسب ہے' : 'Tolerates normal home air')}
          </p>
        </div>
      </div>

      {/* 5. Soil & Drainage Rule */}
      <div style={{ background: '#f5f9f4', border: '1px solid #d2e3d3', borderRadius: '16px', padding: '12px 14px', display: 'flex', alignItems: 'flex-start', gap: '10px' }}>
        <Layers size={18} color="#2a5434" style={{ marginTop: '2px', flexShrink: 0 }} />
        <div>
          <span style={{ fontSize: '12px', fontWeight: 700, color: '#1b3b24' }}>
            {isUrdu ? 'مٹی اور نکاس کی شرط:' : 'Soil Substrate & Drainage:'}
          </span>
          <p style={{ fontSize: '11px', color: '#2d4b33', marginTop: '2px', lineHeight: 1.4 }}>
            {profile.soilMoisture}
          </p>
        </div>
      </div>

      {/* Scientific Integrity Disclaimer */}
      <div style={{ display: 'flex', alignItems: 'center', gap: '6px', padding: '8px 12px', background: '#fdfbf7', border: '1px dashed #e2dad0', borderRadius: '12px' }}>
        <Info size={14} color="#8a7c6f" style={{ flexShrink: 0 }} />
        <p style={{ fontSize: '10px', color: '#7a6d61', lineHeight: 1.3 }}>
          {isUrdu
            ? 'تصویر سے مٹی کی نمی ناپنا ممکن نہیں ہوتا۔ پانی دینے سے پہلے مٹی کو ہاتھ سے ضرور چیک کریں۔'
            : 'Reference species profile: Photographs cannot measure root moisture or room humidity. Touch soil before watering.'}
        </p>
      </div>
    </div>
  );
}
