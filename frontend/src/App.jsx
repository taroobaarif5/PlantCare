import React, { useState, useEffect } from 'react';
import Header from './components/Header';
import BottomNav from './components/BottomNav';
import DashboardView from './components/DashboardView';
import ScannerView from './components/ScannerView';
import CareGraphView from './components/CareGraphView';
import GrowthTracker from './components/GrowthTracker';
import HistorySection from './components/HistorySection';
import TroubleshootSection from './components/TroubleshootSection';
import AuthModal from './components/AuthModal';
import { api } from './api';

export default function App() {
  const [activeTab, setActiveTab] = useState('home');
  const [isUrdu, setIsUrdu] = useState(false);
  const [user, setUser] = useState(null);
  const [authModalOpen, setAuthModalOpen] = useState(false);
  const [profiles, setProfiles] = useState([]);
  const [stats, setStats] = useState({ totalScans: 0, myPlants: 0, growthLogs: 0, totalActivities: 0 });

  useEffect(() => {
    // Check saved session or auto-login demo Tarooba
    const savedUser = localStorage.getItem('plantcare_user');
    if (savedUser) {
      try {
        setUser(JSON.parse(savedUser));
      } catch (e) {
        setUser({ id: 1, fullName: 'Tarooba', email: 'tarooba@plantcare.local' });
      }
    } else {
      // Default demo account
      setUser({ id: 1, fullName: 'Tarooba', email: 'tarooba@plantcare.local' });
    }

    loadInitialData();
  }, []);

  useEffect(() => {
    if (user) {
      api.getStats(user.id).then(setStats);
    }
  }, [user, activeTab]);

  const loadInitialData = async () => {
    try {
      const pList = await api.getProfiles();
      setProfiles(pList);
    } catch (err) {
      console.error('Failed loading profiles', err);
    }
  };

  const handleAuthSuccess = (authenticatedUser) => {
    setUser(authenticatedUser);
    localStorage.setItem('plantcare_user', JSON.stringify(authenticatedUser));
    api.getStats(authenticatedUser.id).then(setStats);
  };

  const handleLogout = () => {
    setUser(null);
    localStorage.removeItem('plantcare_user');
    setStats({ totalScans: 0, myPlants: 0, growthLogs: 0, totalActivities: 0 });
  };

  return (
    <div className="app-viewport">
      {/* Top Header */}
      <Header
        user={user}
        isUrdu={isUrdu}
        onToggleLanguage={() => setIsUrdu(!isUrdu)}
        onOpenAuth={() => setAuthModalOpen(true)}
        onLogout={handleLogout}
      />

      {/* Main Screen Content */}
      <main style={{ flex: 1, padding: '16px 18px', overflowY: 'auto' }}>
        {activeTab === 'home' && (
          <DashboardView
            user={user}
            stats={stats}
            isUrdu={isUrdu}
            onNavigate={(tab) => setActiveTab(tab)}
          />
        )}

        {activeTab === 'scan' && (
          <ScannerView
            user={user}
            profiles={profiles}
            isUrdu={isUrdu}
            onScanComplete={() => api.getStats(user?.id).then(setStats)}
          />
        )}

        {activeTab === 'care' && (
          <CareGraphView
            profiles={profiles}
            isUrdu={isUrdu}
          />
        )}

        {activeTab === 'growth' && (
          <GrowthTracker
            user={user}
            isUrdu={isUrdu}
            onRecordAdded={() => api.getStats(user?.id).then(setStats)}
          />
        )}

        {activeTab === 'history' && (
          <HistorySection
            user={user}
            isUrdu={isUrdu}
          />
        )}

        {activeTab === 'troubleshoot' && (
          <TroubleshootSection
            isUrdu={isUrdu}
          />
        )}
      </main>

      {/* Modern Bottom Navigation */}
      <BottomNav
        activeTab={activeTab}
        onTabChange={setActiveTab}
        isUrdu={isUrdu}
      />

      {/* Login & Register Modal */}
      <AuthModal
        isOpen={authModalOpen}
        onClose={() => setAuthModalOpen(false)}
        onAuthSuccess={handleAuthSuccess}
        isUrdu={isUrdu}
      />
    </div>
  );
}
