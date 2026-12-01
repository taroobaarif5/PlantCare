import React, { useState } from 'react';
import { X, Lock, Mail, User, Sprout, ArrowRight } from 'lucide-react';
import { api } from '../api';

export default function AuthModal({ isOpen, onClose, onAuthSuccess, isUrdu }) {
  const [isRegister, setIsRegister] = useState(false);
  const [fullName, setFullName] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [confirmPassword, setConfirmPassword] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  if (!isOpen) return null;

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);

    try {
      if (isRegister) {
        if (!fullName.trim()) throw new Error('Please enter your full name.');
        if (password.length < 6) throw new Error('Password must be at least 6 characters.');
        if (password !== confirmPassword) throw new Error('Passwords do not match.');

        const res = await api.register(fullName, email, password, confirmPassword);
        if (res.success && res.user) {
          onAuthSuccess(res.user);
          onClose();
        } else {
          setError(res.error || 'Registration failed.');
        }
      } else {
        const res = await api.login(email, password);
        if (res.success && res.user) {
          onAuthSuccess(res.user);
          onClose();
        } else {
          setError(res.error || 'Invalid email or password.');
        }
      }
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  const handleQuickDemo = async () => {
    try {
      setLoading(true);
      const res = await api.login('tarooba@plantcare.local', 'plant123');
      if (res.success && res.user) {
        onAuthSuccess(res.user);
        onClose();
      }
    } catch {
      setError('Could not connect to demo account.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div style={{ position: 'fixed', inset: 0, background: 'rgba(15, 30, 20, 0.6)', backdropFilter: 'blur(5px)', zIndex: 100, display: 'flex', alignItems: 'center', justifyContent: 'center', padding: '16px' }}>
      <div style={{ background: '#fffefa', width: '100%', maxWidth: '380px', borderRadius: '28px', padding: '24px', boxShadow: '0 25px 50px -12px rgba(0,0,0,0.25)', position: 'relative', display: 'flex', flexDirection: 'column', gap: '16px' }}>
        {/* Close button */}
        <button
          onClick={onClose}
          style={{ position: 'absolute', top: '16px', right: '16px', background: '#f5f7f4', border: 'none', borderRadius: '50%', width: '32px', height: '32px', display: 'flex', alignItems: 'center', justifyContent: 'center', cursor: 'pointer', color: '#56705c' }}
        >
          <X size={16} />
        </button>

        {/* Header */}
        <div style={{ textAlign: 'center' }}>
          <div style={{ width: '48px', height: '48px', borderRadius: '24px', background: '#e8f1e7', margin: '0 auto 8px auto', display: 'flex', alignItems: 'center', justifyContent: 'center', color: '#2a5434' }}>
            <Sprout size={24} />
          </div>
          <h3 style={{ fontSize: '18px', fontWeight: 800, color: '#1b3b24' }}>
            {isRegister ? (isUrdu ? 'نیا اکاؤنٹ بنائیں' : 'Create Account') : (isUrdu ? 'لاگ ان کریں' : 'Welcome to PlantCare')}
          </h3>
          <p style={{ fontSize: '12px', color: '#68846e', marginTop: '2px' }}>
            {isRegister ? (isUrdu ? 'اپنے پودوں کے سفر کا آغاز کریں' : 'Join your personal botanical sanctuary') : (isUrdu ? 'اپنے محفوظ پودوں کے لاگز تک رسائی حاصل کریں' : 'Log in to access your private plant logs')}
          </p>
        </div>

        {error && (
          <div style={{ background: '#fee2e2', color: '#991b1b', padding: '8px 12px', borderRadius: '12px', fontSize: '11px', fontWeight: 600 }}>
            {error}
          </div>
        )}

        <form onSubmit={handleSubmit} style={{ display: 'flex', flexDirection: 'column', gap: '10px' }}>
          {isRegister && (
            <div>
              <label style={{ fontSize: '11px', fontWeight: 600, color: '#2a5434', display: 'block', marginBottom: '3px' }}>
                {isUrdu ? 'پورا نام' : 'Full Name'}
              </label>
              <div style={{ display: 'flex', alignItems: 'center', gap: '8px', border: '1px solid #cbd9cc', borderRadius: '12px', padding: '10px 12px', background: '#fbfdfa' }}>
                <User size={15} color="#88a18c" />
                <input
                  type="text"
                  placeholder="Tarooba"
                  value={fullName}
                  onChange={e => setFullName(e.target.value)}
                  style={{ border: 'none', outline: 'none', fontSize: '12px', width: '100%', background: 'transparent' }}
                  required
                />
              </div>
            </div>
          )}

          <div>
            <label style={{ fontSize: '11px', fontWeight: 600, color: '#2a5434', display: 'block', marginBottom: '3px' }}>
              {isUrdu ? 'ای میل' : 'Email Address'}
            </label>
            <div style={{ display: 'flex', alignItems: 'center', gap: '8px', border: '1px solid #cbd9cc', borderRadius: '12px', padding: '10px 12px', background: '#fbfdfa' }}>
              <Mail size={15} color="#88a18c" />
              <input
                type="email"
                placeholder="tarooba@plantcare.local"
                value={email}
                onChange={e => setEmail(e.target.value)}
                style={{ border: 'none', outline: 'none', fontSize: '12px', width: '100%', background: 'transparent' }}
                required
              />
            </div>
          </div>

          <div>
            <label style={{ fontSize: '11px', fontWeight: 600, color: '#2a5434', display: 'block', marginBottom: '3px' }}>
              {isUrdu ? 'پاس ورڈ' : 'Password'}
            </label>
            <div style={{ display: 'flex', alignItems: 'center', gap: '8px', border: '1px solid #cbd9cc', borderRadius: '12px', padding: '10px 12px', background: '#fbfdfa' }}>
              <Lock size={15} color="#88a18c" />
              <input
                type="password"
                placeholder="••••••••"
                value={password}
                onChange={e => setPassword(e.target.value)}
                style={{ border: 'none', outline: 'none', fontSize: '12px', width: '100%', background: 'transparent' }}
                required
              />
            </div>
          </div>

          {isRegister && (
            <div>
              <label style={{ fontSize: '11px', fontWeight: 600, color: '#2a5434', display: 'block', marginBottom: '3px' }}>
                {isUrdu ? 'پاس ورڈ کی تصدیق' : 'Confirm Password'}
              </label>
              <div style={{ display: 'flex', alignItems: 'center', gap: '8px', border: '1px solid #cbd9cc', borderRadius: '12px', padding: '10px 12px', background: '#fbfdfa' }}>
                <Lock size={15} color="#88a18c" />
                <input
                  type="password"
                  placeholder="••••••••"
                  value={confirmPassword}
                  onChange={e => setConfirmPassword(e.target.value)}
                  style={{ border: 'none', outline: 'none', fontSize: '12px', width: '100%', background: 'transparent' }}
                  required
                />
              </div>
            </div>
          )}

          <button
            type="submit"
            disabled={loading}
            style={{ marginTop: '6px', background: '#2a5434', color: '#fff', border: 'none', padding: '12px', borderRadius: '14px', fontSize: '13px', fontWeight: 700, cursor: 'pointer', display: 'flex', alignItems: 'center', justifyContent: 'center', gap: '6px' }}
          >
            {loading ? 'Please wait...' : isRegister ? (isUrdu ? 'اکاؤنٹ بنائیں' : 'Create Account') : (isUrdu ? 'لاگ ان کریں' : 'Log In')}
            <ArrowRight size={15} />
          </button>
        </form>

        {/* Quick Demo Button */}
        <button
          onClick={handleQuickDemo}
          style={{ background: '#fef3f2', border: '1px solid #fecdd3', color: '#be123c', padding: '8px 12px', borderRadius: '12px', fontSize: '11px', fontWeight: 700, cursor: 'pointer' }}
        >
          🌸 {isUrdu ? 'ڈیمو اکاؤنٹ (Tarooba) سے فوری لاگ ان' : 'Quick Demo Login (Tarooba)'}
        </button>

        {/* Toggle between Login and Register */}
        <p style={{ textAlign: 'center', fontSize: '11px', color: '#68846e' }}>
          {isRegister ? (
            <>
              {isUrdu ? 'پہلے سے اکاؤنٹ ہے؟' : 'Already have an account?'}{' '}
              <span onClick={() => { setIsRegister(false); setError(''); }} style={{ color: '#2a5434', fontWeight: 700, cursor: 'pointer' }}>
                {isUrdu ? 'لاگ ان کریں' : 'Log In'}
              </span>
            </>
          ) : (
            <>
              {isUrdu ? 'اکاؤنٹ نہیں ہے؟' : "Don't have an account?"}{' '}
              <span onClick={() => { setIsRegister(true); setError(''); }} style={{ color: '#2a5434', fontWeight: 700, cursor: 'pointer' }}>
                {isUrdu ? 'نیا اکاؤنٹ بنائیں' : 'Sign Up'}
              </span>
            </>
          )}
        </p>
      </div>
    </div>
  );
}
