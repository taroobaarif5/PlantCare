const API_BASE = 'http://localhost:8080/api';

export const api = {
  async register(fullName, email, password, confirmPassword) {
    const res = await fetch(`${API_BASE}/register`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ fullName, email, password, confirmPassword })
    });
    return res.json();
  },

  async login(email, password) {
    const res = await fetch(`${API_BASE}/login`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ email, password })
    });
    return res.json();
  },

  async getStats(userId) {
    try {
      const res = await fetch(`${API_BASE}/stats?userId=${userId || 1}`);
      return res.json();
    } catch {
      return { totalScans: 0, myPlants: 0, growthLogs: 0, totalActivities: 0 };
    }
  },

  async getProfiles() {
    try {
      const res = await fetch(`${API_BASE}/profiles`);
      return res.json();
    } catch {
      return [];
    }
  },

  async scanPlant(payload) {
    try {
      const res = await fetch(`${API_BASE}/scan`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(payload)
      });
      let data;
      try {
        data = await res.json();
      } catch {
        throw new Error(`Server returned unexpected response (HTTP ${res.status})`);
      }
      if (!res.ok) {
        throw new Error(data?.error || `Scan request failed with HTTP ${res.status}`);
      }
      return data;
    } catch (err) {
      console.error('API scan error:', err);
      throw err;
    }
  },

  async getScans(userId) {
    try {
      const res = await fetch(`${API_BASE}/scans?userId=${userId || 1}`);
      return res.json();
    } catch {
      return [];
    }
  },

  async getPlants(userId) {
    try {
      const res = await fetch(`${API_BASE}/plants?userId=${userId || 1}`);
      return res.json();
    } catch {
      return [];
    }
  },

  async addPlant(payload) {
    const res = await fetch(`${API_BASE}/plants`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(payload)
    });
    return res.json();
  },

  async getGrowth(plantId, userId) {
    try {
      const res = await fetch(`${API_BASE}/growth?plantId=${plantId || 0}&userId=${userId || 1}`);
      return res.json();
    } catch {
      return [];
    }
  },

  async addGrowth(payload) {
    const res = await fetch(`${API_BASE}/growth`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(payload)
    });
    return res.json();
  },

  async deleteGrowth(id, userId) {
    const res = await fetch(`${API_BASE}/growth?id=${id}&userId=${userId || 1}`, {
      method: 'DELETE'
    });
    return res.json();
  },

  async getActivities(userId) {
    try {
      const res = await fetch(`${API_BASE}/activities?userId=${userId || 1}`);
      return res.json();
    } catch {
      return [];
    }
  },

  async getTroubleshoot() {
    try {
      const res = await fetch(`${API_BASE}/troubleshoot`);
      return res.json();
    } catch {
      return [];
    }
  }
};
