import React from 'react';
import { Camera, TrendingUp, Sun, Sparkles, BookOpen, Clock, ArrowRight, ShieldCheck } from 'lucide-react';

export default function DashboardView({ user, stats, isUrdu, onNavigate }) {
  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '16px', paddingBottom: '30px' }}>
      {/* Botanical Welcome Banner */}
      <div style={{ background: 'linear-gradient(135deg, #2a5434 0%, #1b3b24 100%)', borderRadius: '28px', padding: '22px 20px', color: '#fff', position: 'relative', overflow: 'hidden', boxShadow: '0 12px 30px -8px rgba(27, 59, 36, 0.35)' }}>
        <div style={{ position: 'relative', zIndex: 2 }}>
          <span style={{ fontSize: '11px', fontWeight: 600, background: 'rgba(255,255,255,0.18)', padding: '4px 10px', borderRadius: '12px', display: 'inline-block', marginBottom: '8px' }}>
            🌿 {isUrdu ? 'آپ کا پرسکون باغیچہ' : 'Botanical Sanctuary'}
          </span>
          <h2 style={{ fontSize: '20px', fontWeight: 800, lineHeight: 1.2 }}>
            {isUrdu ? `خوش آمدید، ${user ? user.fullName : 'باغبان'}! 🌸` : `Hello, ${user ? user.fullName : 'Plant Lover'}! 🌸`}
          </h2>
          <p style={{ fontSize: '12px', color: '#cbe0cd', marginTop: '4px', lineHeight: 1.4 }}>
            {isUrdu ? 'آج اپنے پودوں کو صحت مند اور سرسبز رکھنے کے لیے تیار ہیں؟' : 'Ready to nurture and track your green companions today?'}
          </p>

          <button
            onClick={() => onNavigate('scan')}
            style={{ marginTop: '14px', background: '#e27e78', color: '#fff', border: 'none', padding: '10px 16px', borderRadius: '14px', fontSize: '12px', fontWeight: 700, cursor: 'pointer', display: 'flex', alignItems: 'center', gap: '6px', boxShadow: '0 6px 16px rgba(226, 126, 120, 0.4)' }}
          >
            <Camera size={15} /> {isUrdu ? 'پودا سکین کریں' : 'Scan Plant Now'}
          </button>
        </div>

        {/* Decorative soft leaf circles */}
        <div style={{ position: 'absolute', right: '-20px', bottom: '-20px', width: '130px', height: '130px', borderRadius: '50%', background: 'rgba(255,255,255,0.06)', pointerEvents: 'none' }} />
        <div style={{ position: 'absolute', right: '40px', top: '-30px', width: '90px', height: '90px', borderRadius: '50%', background: 'rgba(255,255,255,0.04)', pointerEvents: 'none' }} />
      </div>

      {/* 4 Authentic Live Database Stats */}
      <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '10px' }}>
        <div style={{ background: '#fffefa', border: '1px solid #dde6dc', borderRadius: '20px', padding: '14px', display: 'flex', flexDirection: 'column', gap: '4px' }}>
          <span style={{ fontSize: '11px', fontWeight: 600, color: '#56705c' }}>
            {isUrdu ? 'کل سکینز' : 'Total Scans'}
          </span>
          <span style={{ fontSize: '22px', fontWeight: 800, color: '#1b3b24' }}>
            {stats.totalScans || 0}
          </span>
          <span style={{ fontSize: '10px', color: '#88a18c' }}>
            {isUrdu ? 'مستقل ریکارڈز' : 'Saved in SQLite'}
          </span>
        </div>

        <div style={{ background: '#fffefa', border: '1px solid #dde6dc', borderRadius: '20px', padding: '14px', display: 'flex', flexDirection: 'column', gap: '4px' }}>
          <span style={{ fontSize: '11px', fontWeight: 600, color: '#56705c' }}>
            {isUrdu ? 'میرے پودے' : 'My Plants'}
          </span>
          <span style={{ fontSize: '22px', fontWeight: 800, color: '#2a5434' }}>
            {stats.myPlants || 0}
          </span>
          <span style={{ fontSize: '10px', color: '#88a18c' }}>
            {isUrdu ? 'فعال پودے' : 'Active garden'}
          </span>
        </div>

        <div style={{ background: '#fffefa', border: '1px solid #dde6dc', borderRadius: '20px', padding: '14px', display: 'flex', flexDirection: 'column', gap: '4px' }}>
          <span style={{ fontSize: '11px', fontWeight: 600, color: '#56705c' }}>
            {isUrdu ? 'گروتھ لاگز' : 'Growth Logs'}
          </span>
          <span style={{ fontSize: '22px', fontWeight: 800, color: '#e27e78' }}>
            {stats.growthLogs || 0}
          </span>
          <span style={{ fontSize: '10px', color: '#88a18c' }}>
            {isUrdu ? 'پیمائشیں محفوظ' : 'Height curves'}
          </span>
        </div>

        <div style={{ background: '#fffefa', border: '1px solid #dde6dc', borderRadius: '20px', padding: '14px', display: 'flex', flexDirection: 'column', gap: '4px' }}>
          <span style={{ fontSize: '11px', fontWeight: 600, color: '#56705c' }}>
            {isUrdu ? 'کل سرگرمیاں' : 'Activities'}
          </span>
          <span style={{ fontSize: '22px', fontWeight: 800, color: '#ca8a04' }}>
            {stats.totalActivities || 0}
          </span>
          <span style={{ fontSize: '10px', color: '#88a18c' }}>
            {isUrdu ? 'آڈٹ لاگ ایونٹس' : 'Usage history'}
          </span>
        </div>
      </div>

      {/* Quick Action Buttons Grid */}
      <div>
        <h3 style={{ fontSize: '14px', fontWeight: 700, color: '#1b3b24', marginBottom: '10px' }}>
          🌱 {isUrdu ? 'فوری سہولیات' : 'Quick Actions'}
        </h3>
        <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '10px' }}>
          <div
            onClick={() => onNavigate('scan')}
            style={{ background: '#f5f9f4', border: '1px solid #d2e3d3', borderRadius: '20px', padding: '14px', cursor: 'pointer', display: 'flex', flexDirection: 'column', gap: '6px', transition: 'all 0.2s' }}
          >
            <div style={{ width: '36px', height: '36px', borderRadius: '12px', background: '#2a5434', color: '#fff', display: 'flex', alignItems: 'center', justifyContent: 'center' }}>
              <Camera size={18} />
            </div>
            <span style={{ fontSize: '13px', fontWeight: 700, color: '#1b3b24' }}>
              {isUrdu ? 'پودا سکین کریں' : 'Scan Plant'}
            </span>
            <span style={{ fontSize: '11px', color: '#56705c' }}>
              {isUrdu ? 'تصویر سے بیماری کا پتہ لگائیں' : 'Detect foliar disease'}
            </span>
          </div>

          <div
            onClick={() => onNavigate('care')}
            style={{ background: '#fffefa', border: '1px solid #dde6dc', borderRadius: '20px', padding: '14px', cursor: 'pointer', display: 'flex', flexDirection: 'column', gap: '6px', transition: 'all 0.2s' }}
          >
            <div style={{ width: '36px', height: '36px', borderRadius: '12px', background: '#eab308', color: '#fff', display: 'flex', alignItems: 'center', justifyContent: 'center' }}>
              <Sun size={18} />
            </div>
            <span style={{ fontSize: '13px', fontWeight: 700, color: '#1b3b24' }}>
              {isUrdu ? 'کیئر گراف' : 'Care Graphs'}
            </span>
            <span style={{ fontSize: '11px', color: '#56705c' }}>
              {isUrdu ? 'دھوپ، پانی اور نمی' : 'Sunlight & water gauges'}
            </span>
          </div>

          <div
            onClick={() => onNavigate('growth')}
            style={{ background: '#fffefa', border: '1px solid #dde6dc', borderRadius: '20px', padding: '14px', cursor: 'pointer', display: 'flex', flexDirection: 'column', gap: '6px', transition: 'all 0.2s' }}
          >
            <div style={{ width: '36px', height: '36px', borderRadius: '12px', background: '#e27e78', color: '#fff', display: 'flex', alignItems: 'center', justifyContent: 'center' }}>
              <TrendingUp size={18} />
            </div>
            <span style={{ fontSize: '13px', fontWeight: 700, color: '#1b3b24' }}>
              {isUrdu ? 'گروتھ ٹریکر' : 'Growth Tracker'}
            </span>
            <span style={{ fontSize: '11px', color: '#56705c' }}>
              {isUrdu ? 'قد کا حقیقی گراف' : 'Plot height curves'}
            </span>
          </div>

          <div
            onClick={() => onNavigate('troubleshoot')}
            style={{ background: '#f5f9f4', border: '1px solid #d2e3d3', borderRadius: '20px', padding: '14px', cursor: 'pointer', display: 'flex', flexDirection: 'column', gap: '6px', transition: 'all 0.2s' }}
          >
            <div style={{ width: '36px', height: '36px', borderRadius: '12px', background: '#0284c7', color: '#fff', display: 'flex', alignItems: 'center', justifyContent: 'center' }}>
              <BookOpen size={18} />
            </div>
            <span style={{ fontSize: '13px', fontWeight: 700, color: '#1b3b24' }}>
              {isUrdu ? 'ٹربل شوٹ' : 'Troubleshoot'}
            </span>
            <span style={{ fontSize: '11px', color: '#56705c' }}>
              {isUrdu ? 'مسائل کا گائیڈ' : 'Symptoms encyclopedia'}
            </span>
          </div>
        </div>
      </div>

      {/* Daily Plant Tip Card */}
      <div style={{ background: '#f5f9f4', border: '1px solid #d2e3d3', borderRadius: '24px', padding: '16px', display: 'flex', flexDirection: 'column', gap: '6px' }}>
        <div style={{ display: 'flex', alignItems: 'center', gap: '6px', color: '#2a5434' }}>
          <Sparkles size={16} color="#eab308" />
          <span style={{ fontSize: '12px', fontWeight: 700 }}>
            {isUrdu ? 'روزانہ کی باغبان ٹپ' : 'Gardener Tip of the Day'}
          </span>
        </div>
        <p style={{ fontSize: '12px', color: '#2b3f2e', lineHeight: 1.5 }} className={isUrdu ? 'urdu-text' : ''}>
          {isUrdu
            ? 'پانی دینے سے پہلے گملے کی مٹی میں دو انچ انگلی ڈال کر چیک کریں۔ اگر اندر نمی ہو تو مزید دو دن انتظار کریں، کیونکہ زیادہ پانی جڑوں کو گلا سکتا ہے۔'
            : 'Always do the finger test before watering: insert your finger 2 inches into soil. If damp, wait 2 more days. Overwatering is the #1 houseplant hazard.'}
        </p>
      </div>
    </div>
  );
}
