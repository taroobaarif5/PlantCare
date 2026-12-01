import React, { useState, useRef, useEffect } from 'react';
import { Camera, Upload, Sparkles, AlertCircle, CheckCircle2, ShieldAlert, RefreshCw, HelpCircle, Leaf, Zap, ShieldCheck } from 'lucide-react';
import { api } from '../api';
import CareGauges from './CareGauges';

// Helper to resize image to max dimension JPEG with quality compression via Canvas
function resizeImageToJpeg(img, maxDimension = 1024, quality = 0.85) {
  const canvas = document.createElement('canvas');
  let width = img.naturalWidth || img.width || 640;
  let height = img.naturalHeight || img.height || 480;

  if (width > maxDimension || height > maxDimension) {
    if (width > height) {
      height = Math.round((height * maxDimension) / width);
      width = maxDimension;
    } else {
      width = Math.round((width * maxDimension) / height);
      height = maxDimension;
    }
  }

  canvas.width = Math.max(1, width);
  canvas.height = Math.max(1, height);
  const ctx = canvas.getContext('2d');
  ctx.drawImage(img, 0, 0, canvas.width, canvas.height);

  const dataUrl = canvas.toDataURL('image/jpeg', quality);
  const base64 = dataUrl.includes(',') ? dataUrl.split(',')[1] : dataUrl;
  return { dataUrl, base64, mimeType: 'image/jpeg' };
}

// Helper to extract color metrics on a small sample for offline fallback
function computeColorMetrics(img) {
  const sampleCanvas = document.createElement('canvas');
  sampleCanvas.width = Math.min(img.naturalWidth || img.width || 300, 300);
  sampleCanvas.height = Math.min(img.naturalHeight || img.height || 300, 300);
  const ctx = sampleCanvas.getContext('2d');
  ctx.drawImage(img, 0, 0, sampleCanvas.width, sampleCanvas.height);

  const imgData = ctx.getImageData(0, 0, sampleCanvas.width, sampleCanvas.height);
  const data = imgData.data;

  let greenCount = 0;
  let yellowCount = 0;
  let brownCount = 0;
  let total = 0;

  for (let i = 0; i < data.length; i += 16) {
    const r = data[i];
    const g = data[i + 1];
    const b = data[i + 2];
    total++;

    if (g > r && g > b && g > 60) {
      greenCount++;
    } else if (r > 130 && g > 130 && Math.abs(r - g) < 55 && b < 100) {
      yellowCount++;
    } else if (r > g && g > b && r < 180 && r > 50 && b < 90) {
      brownCount++;
    }
  }

  return {
    greenRatio: greenCount / (total || 1),
    yellowRatio: yellowCount / (total || 1),
    brownRatio: brownCount / (total || 1)
  };
}

// Fuzzy matching to link diagnosed plant species to knowledge base Care Profile
function matchPlantProfile(profilesList, detectedSpecies, userSpecies) {
  if (!profilesList || profilesList.length === 0) return null;

  const candidates = [detectedSpecies, userSpecies]
    .filter(Boolean)
    .map(s => s.toLowerCase().trim())
    .filter(s => s && s !== 'unknown' && s !== 'non-plant object' && s !== 'auto-detect');

  for (const name of candidates) {
    // 1. Exact speciesId match
    let found = profilesList.find(p => p.speciesId?.toLowerCase() === name);
    if (found) return found;

    // 2. Contains match
    found = profilesList.find(p =>
      p.commonName?.toLowerCase().includes(name) ||
      name.includes(p.commonName?.toLowerCase()) ||
      p.scientificName?.toLowerCase().includes(name) ||
      p.speciesId?.toLowerCase().includes(name)
    );
    if (found) return found;

    // 3. Significant token match
    const tokens = name.split(/[\s,()/-]+/).filter(t => t.length > 2);
    for (const token of tokens) {
      found = profilesList.find(p =>
        p.commonName?.toLowerCase().includes(token) ||
        p.speciesId?.toLowerCase().includes(token) ||
        p.scientificName?.toLowerCase().includes(token)
      );
      if (found) return found;
    }
  }

  // Neutral beginner-friendly default instead of hardcoded Monstera
  return profilesList.find(p => p.speciesId === 'golden_pothos') || profilesList[0] || null;
}

export default function ScannerView({ user, profiles = [], isUrdu, onScanComplete }) {
  const [imageSrc, setImageSrc] = useState(null);
  const [isScanning, setIsScanning] = useState(false);
  const [scanStep, setScanStep] = useState('');
  const [diagnosis, setDiagnosis] = useState(null);
  const [selectedProfile, setSelectedProfile] = useState(null);
  const [cameraActive, setCameraActive] = useState(false);
  const [detectedMetrics, setDetectedMetrics] = useState(null);
  const [selectedSpecies, setSelectedSpecies] = useState('');
  const [selectedSymptom, setSelectedSymptom] = useState('');
  const [errorMessage, setErrorMessage] = useState(null);

  const fileInputRef = useRef(null);
  const videoRef = useRef(null);

  useEffect(() => {
    return () => {
      stopCamera();
    };
  }, []);

  const startCamera = async () => {
    setErrorMessage(null);
    try {
      setCameraActive(true);
      const stream = await navigator.mediaDevices.getUserMedia({ video: { facingMode: 'environment' } });
      if (videoRef.current) {
        videoRef.current.srcObject = stream;
        videoRef.current.play();
      }
    } catch {
      alert(isUrdu ? 'کیمرہ کھولنے میں مسئلہ پیش آیا۔ برائے مہربانی تصویر اپلوڈ کریں۔' : 'Could not access camera. Please upload an image instead.');
      setCameraActive(false);
    }
  };

  const stopCamera = () => {
    if (videoRef.current && videoRef.current.srcObject) {
      const stream = videoRef.current.srcObject;
      const tracks = stream.getTracks();
      tracks.forEach(track => track.stop());
      videoRef.current.srcObject = null;
    }
    setCameraActive(false);
  };

  const capturePhoto = () => {
    if (!videoRef.current) return;
    const canvas = document.createElement('canvas');
    canvas.width = videoRef.current.videoWidth || 640;
    canvas.height = videoRef.current.videoHeight || 480;
    const ctx = canvas.getContext('2d');
    ctx.drawImage(videoRef.current, 0, 0, canvas.width, canvas.height);
    const dataUrl = canvas.toDataURL('image/jpeg', 0.85);
    stopCamera();
    processImage(dataUrl);
  };

  const handleFileUpload = (e) => {
    const file = e.target.files[0];
    if (!file) return;
    setErrorMessage(null);
    const reader = new FileReader();
    reader.onload = (event) => {
      processImage(event.target.result);
    };
    reader.readAsDataURL(file);
  };

  // Sample quick test leaves
  const loadSample = (type) => {
    setErrorMessage(null);
    const canvas = document.createElement('canvas');
    canvas.width = 400;
    canvas.height = 320;
    const ctx = canvas.getContext('2d');

    ctx.fillStyle = '#faf8f5';
    ctx.fillRect(0, 0, 400, 320);

    if (type === 'yellow') {
      ctx.fillStyle = '#6b9b5a';
      ctx.beginPath();
      ctx.ellipse(200, 160, 140, 100, 0, 0, Math.PI * 2);
      ctx.fill();
      ctx.fillStyle = '#eab308';
      ctx.beginPath();
      ctx.ellipse(240, 160, 80, 60, 0, 0, Math.PI * 2);
      ctx.fill();
    } else if (type === 'spots') {
      ctx.fillStyle = '#558b4b';
      ctx.beginPath();
      ctx.ellipse(200, 160, 140, 100, 0, 0, Math.PI * 2);
      ctx.fill();
      const spots = [[160, 130, 22], [220, 120, 26], [240, 180, 20], [180, 200, 24]];
      spots.forEach(([x, y, r]) => {
        ctx.fillStyle = '#fde047';
        ctx.beginPath();
        ctx.arc(x, y, r + 5, 0, Math.PI * 2);
        ctx.fill();
        ctx.fillStyle = '#6b3e1c';
        ctx.beginPath();
        ctx.arc(x, y, r, 0, Math.PI * 2);
        ctx.fill();
      });
    } else {
      ctx.fillStyle = '#227b3d';
      ctx.beginPath();
      ctx.ellipse(200, 160, 140, 100, 0, 0, Math.PI * 2);
      ctx.fill();
      ctx.fillStyle = '#faf8f5';
      ctx.beginPath();
      ctx.ellipse(170, 120, 12, 28, 0.4, 0, Math.PI * 2);
      ctx.fill();
      ctx.beginPath();
      ctx.ellipse(230, 140, 12, 28, -0.4, 0, Math.PI * 2);
      ctx.fill();
    }

    processImage(canvas.toDataURL('image/jpeg', 0.85));
  };

  const processImage = (src) => {
    setImageSrc(src);
    setDiagnosis(null);
    setErrorMessage(null);
    setIsScanning(true);
    setScanStep(isUrdu ? 'پودے کی تصویر کا تجزیہ ہو رہا ہے...' : 'Analyzing plant foliage optics...');

    const img = new Image();
    img.crossOrigin = 'anonymous';

    img.onload = async () => {
      try {
        // 1. Resize image to max 1024px JPEG (quality ~0.85) via canvas
        const { dataUrl, base64, mimeType } = resizeImageToJpeg(img, 1024, 0.85);
        setImageSrc(dataUrl);

        // 2. Compute color ratios locally (used by backend offline fallback)
        const metrics = computeColorMetrics(img);
        setDetectedMetrics(metrics);

        setScanStep(isUrdu ? 'مقامی اے آئی ماڈل پودے کی شناخت اور صحت کا تجزیہ کر رہا ہے...' : 'Local AI model identifying the plant and analysing its health...');

        // 3. Prepare payload. Only send plantSpecies/symptom if user explicitly selected
        const payload = {
          userId: user ? user.id : 1,
          imageBase64: base64,
          mimeType: mimeType,
          greenRatio: metrics.greenRatio,
          yellowRatio: metrics.yellowRatio,
          brownRatio: metrics.brownRatio
        };

        if (selectedSpecies && selectedSpecies.trim()) {
          payload.plantSpecies = selectedSpecies.trim();
        }
        if (selectedSymptom && selectedSymptom.trim() && selectedSymptom !== 'none') {
          payload.symptom = selectedSymptom.trim();
        }

        // 4. Real network call with real loading state (no fake setTimeout animation)
        const res = await api.scanPlant(payload);
        setDiagnosis(res);

        // 5. Match profile for care graph
        const matched = matchPlantProfile(profiles, res.detectedSpecies, selectedSpecies);
        setSelectedProfile(matched);

        if (onScanComplete) onScanComplete();
      } catch (err) {
        console.error('Scan error:', err);
        setErrorMessage(
          err.message ||
          (isUrdu
            ? 'سکین اور تشخیص میں مسئلہ پیش آیا۔ براہ کرم دوبارہ کوشش کریں۔'
            : 'Diagnosis failed. Please check network and try again.')
        );
      } finally {
        setIsScanning(false);
      }
    };

    img.onerror = () => {
      setIsScanning(false);
      setErrorMessage(isUrdu ? 'تصویر لوڈ نہیں ہو سکی' : 'Failed to process image');
    };

    img.src = src;
  };

  const resetScanner = () => {
    setImageSrc(null);
    setDiagnosis(null);
    setIsScanning(false);
    setErrorMessage(null);
  };

  // AI confidence as returned by the local PlantCare AI (0-1). No made-up scores.
  const confidencePct = () => {
    const c = diagnosis?.confidence;
    return typeof c === 'number' ? `${Math.round(c * 100)}%` : 'N/A';
  };
  const LEVEL_UR = { high: 'زیادہ', medium: 'درمیانہ', low: 'کم' };
  const confidenceLevel = () => {
    const lvl = diagnosis?.confidenceLevel || (typeof diagnosis?.confidence === 'string' ? diagnosis.confidence : '');
    return isUrdu ? (LEVEL_UR[lvl] || lvl) : lvl;
  };

  const isHealthyOrNonPlant = () => {
    if (!diagnosis) return false;
    if (diagnosis.healthStatus) return diagnosis.healthStatus === 'healthy';
    return (diagnosis.problemEn || '').toLowerCase().includes('healthy');
  };

  const isNotPlant = () => {
    if (!diagnosis) return false;
    if (diagnosis.healthStatus) return diagnosis.healthStatus === 'unsupported' || diagnosis.healthStatus === 'uncertain';
    const prob = (diagnosis.problemEn || '').toLowerCase();
    return prob.includes('not a plant') || prob.includes('unclear');
  };

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '16px', paddingBottom: '30px' }}>
      {/* Top Header */}
      <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between' }}>
        <div>
          <h2 style={{ fontSize: '18px', fontWeight: 800, color: '#1b3b24', display: 'flex', alignItems: 'center', gap: '8px' }}>
            <span>🔬</span> {isUrdu ? 'پلانٹ اور پھول سکینر' : 'Live Botanical Scanner'}
          </h2>
          <p style={{ fontSize: '12px', color: '#56705c' }}>
            {isUrdu ? 'مقامی اے آئی ماڈل سے پودوں کی شناخت اور بیماری کی تشخیص' : 'Local AI plant identification & disease diagnosis'}
          </p>
        </div>
        {diagnosis && (
          <button
            onClick={resetScanner}
            style={{ display: 'flex', alignItems: 'center', gap: '4px', fontSize: '11px', fontWeight: 600, color: '#2a5434', background: '#e8f1e7', border: 'none', padding: '6px 12px', borderRadius: '14px', cursor: 'pointer' }}
          >
            <RefreshCw size={13} /> {isUrdu ? 'نیا سکین' : 'Scan Again'}
          </button>
        )}
      </div>

      {/* Optional Species & Symptom Selectors */}
      {!diagnosis && !cameraActive && (
        <div style={{ background: '#f8faf7', border: '1px solid #dde6dc', borderRadius: '18px', padding: '12px 14px', display: 'flex', flexDirection: 'column', gap: '10px' }}>
          <div style={{ display: 'flex', alignItems: 'center', gap: '6px' }}>
            <Leaf size={14} color="#2a5434" />
            <span style={{ fontSize: '12px', fontWeight: 700, color: '#1b3b24' }}>
              {isUrdu ? 'اختیاری معلومات (اگر معلوم ہو)' : 'Optional Plant Hints'}
            </span>
          </div>

          <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '8px' }}>
            <div>
              <label style={{ fontSize: '11px', fontWeight: 600, color: '#56705c', display: 'block', marginBottom: '3px' }}>
                {isUrdu ? 'پودے کی قسم' : 'Plant Species'}
              </label>
              <select
                value={selectedSpecies}
                onChange={(e) => setSelectedSpecies(e.target.value)}
                style={{ width: '100%', padding: '6px 8px', borderRadius: '10px', border: '1px solid #cbd9cc', background: '#fff', fontSize: '11px', color: '#1b3b24' }}
              >
                <option value="">{isUrdu ? 'خودکار شناخت (Auto-detect)' : 'Auto-detect species'}</option>
                {profiles.map(p => (
                  <option key={p.speciesId} value={p.commonName}>
                    {p.commonName}
                  </option>
                ))}
              </select>
            </div>

            <div>
              <label style={{ fontSize: '11px', fontWeight: 600, color: '#56705c', display: 'block', marginBottom: '3px' }}>
                {isUrdu ? 'نمایاں علامت' : 'Observed Symptom'}
              </label>
              <select
                value={selectedSymptom}
                onChange={(e) => setSelectedSymptom(e.target.value)}
                style={{ width: '100%', padding: '6px 8px', borderRadius: '10px', border: '1px solid #cbd9cc', background: '#fff', fontSize: '11px', color: '#1b3b24' }}
              >
                <option value="">{isUrdu ? 'کوئی نہیں / خودکار جانچ' : 'Auto-detect symptoms'}</option>
                <option value="Yellow leaves">{isUrdu ? 'پتے پیلے ہونا' : 'Yellow leaves'}</option>
                <option value="Brown spots">{isUrdu ? 'بھورے دھبے' : 'Brown spots'}</option>
                <option value="Wilting leaves">{isUrdu ? 'مرجھانا / لٹکنا' : 'Wilting / drooping'}</option>
                <option value="White powdery coating">{isUrdu ? 'سفید سفوفی پھپھوندی' : 'White powder / mildew'}</option>
                <option value="Insects or pests">{isUrdu ? 'کیڑے یا جالا' : 'Insects / pests / webbing'}</option>
              </select>
            </div>
          </div>
        </div>
      )}

      {/* Error Alert */}
      {errorMessage && (
        <div style={{ background: '#fef2f2', border: '1px solid #fecaca', borderRadius: '16px', padding: '12px 16px', display: 'flex', alignItems: 'center', justifyContent: 'space-between', gap: '10px' }}>
          <div style={{ display: 'flex', alignItems: 'center', gap: '8px' }}>
            <AlertCircle size={18} color="#dc2626" />
            <span style={{ fontSize: '12px', fontWeight: 600, color: '#991b1b' }} className={isUrdu ? 'urdu-text' : ''}>
              {errorMessage}
            </span>
          </div>
          <button
            onClick={() => { setErrorMessage(null); if (imageSrc) processImage(imageSrc); }}
            style={{ background: '#dc2626', color: '#fff', border: 'none', borderRadius: '10px', padding: '6px 12px', fontSize: '11px', fontWeight: 600, cursor: 'pointer' }}
          >
            {isUrdu ? 'دوبارہ کوشش' : 'Retry'}
          </button>
        </div>
      )}

      {/* Camera Live Stream Viewfinder */}
      {cameraActive && (
        <div style={{ position: 'relative', width: '100%', height: '360px', background: '#000', borderRadius: '24px', overflow: 'hidden' }}>
          <video ref={videoRef} autoPlay playsInline style={{ width: '100%', height: '100%', objectFit: 'cover' }} />
          <div style={{ position: 'absolute', inset: '40px', border: '2px dashed rgba(255,255,255,0.7)', borderRadius: '20px', pointerEvents: 'none', display: 'flex', alignItems: 'center', justifyContent: 'center' }}>
            <span style={{ color: '#fff', fontSize: '12px', background: 'rgba(0,0,0,0.5)', padding: '4px 10px', borderRadius: '12px' }}>
              {isUrdu ? 'پتے کو فریم کے اندر رکھیں' : 'Center leaf in frame'}
            </span>
          </div>

          <div style={{ position: 'absolute', bottom: '16px', left: 0, right: 0, display: 'flex', justifyContent: 'center', gap: '16px' }}>
            <button
              onClick={capturePhoto}
              style={{ width: '60px', height: '60px', borderRadius: '50%', background: '#fff', border: '4px solid #10b981', cursor: 'pointer', display: 'flex', alignItems: 'center', justifyContent: 'center' }}
            >
              <div style={{ width: '42px', height: '42px', borderRadius: '50%', background: '#10b981' }} />
            </button>
            <button
              onClick={stopCamera}
              style={{ position: 'absolute', right: '20px', top: '-300px', background: 'rgba(0,0,0,0.6)', color: '#fff', border: 'none', borderRadius: '50%', width: '36px', height: '36px', cursor: 'pointer' }}
            >
              ✕
            </button>
          </div>
        </div>
      )}

      {/* Upload & Scanner Card */}
      {!cameraActive && (
        <div style={{ background: '#fffefa', border: '1px solid #dde6dc', borderRadius: '24px', padding: '16px', display: 'flex', flexDirection: 'column', gap: '14px', position: 'relative', overflow: 'hidden' }}>
          {/* Image Display & Optical HUD */}
          {imageSrc ? (
            <div style={{ position: 'relative', width: '100%', height: '260px', borderRadius: '18px', overflow: 'hidden', background: '#eef4ed', display: 'flex', alignItems: 'center', justifyContent: 'center' }}>
              <img src={imageSrc} alt="Scanned plant" style={{ width: '100%', height: '100%', objectFit: 'cover' }} />

              {/* Real Scanning Indicator */}
              {isScanning && (
                <>
                  <div className="scanner-laser" />
                  <div style={{ position: 'absolute', bottom: '12px', left: '12px', right: '12px', background: 'rgba(15, 30, 20, 0.9)', backdropFilter: 'blur(8px)', borderRadius: '14px', padding: '12px 14px', color: '#fff', display: 'flex', alignItems: 'center', justifyContent: 'space-between' }}>
                    <div style={{ display: 'flex', alignItems: 'center', gap: '8px' }}>
                      <RefreshCw size={15} style={{ animation: 'spin 1.4s linear infinite', color: '#34d399' }} />
                      <span style={{ fontSize: '11px', fontWeight: 600, color: '#34d399' }} className={isUrdu ? 'urdu-text' : ''}>
                        {scanStep}
                      </span>
                    </div>
                    <span style={{ fontSize: '10px', color: '#94a3b8' }}>
                      {isUrdu ? 'تجزیہ جاری...' : 'Processing...'}
                    </span>
                  </div>
                </>
              )}
            </div>
          ) : (
            /* Upload Action Area */
            <div style={{ border: '2px dashed #cbd9cc', borderRadius: '20px', padding: '26px 16px', display: 'flex', flexDirection: 'column', alignItems: 'center', justifyContent: 'center', gap: '12px', background: '#fbfdfa' }}>
              <div style={{ width: '56px', height: '56px', borderRadius: '28px', background: '#e8f1e7', display: 'flex', alignItems: 'center', justifyContent: 'center', color: '#2a5434' }}>
                <Camera size={26} />
              </div>
              <div style={{ textAlign: 'center' }}>
                <p style={{ fontSize: '14px', fontWeight: 700, color: '#1b3b24' }}>
                  {isUrdu ? 'پودے یا پھول کی تصویر لیں' : 'Capture or Upload Plant Photo'}
                </p>
                <p style={{ fontSize: '11px', color: '#68846e', marginTop: '2px' }}>
                  {isUrdu ? 'پتے کی واضح تصویر سلیکٹ کریں یا کیمرہ استعمال کریں' : 'Take a photo of leaves, flowers, or spots for AI analysis'}
                </p>
              </div>

              {/* Action Buttons: Camera & Upload */}
              <div style={{ display: 'flex', gap: '10px', marginTop: '4px', width: '100%' }}>
                <button
                  onClick={startCamera}
                  style={{ flex: 1, display: 'flex', alignItems: 'center', justifyContent: 'center', gap: '6px', background: '#2a5434', color: '#fff', border: 'none', padding: '12px', borderRadius: '16px', fontSize: '12px', fontWeight: 700, cursor: 'pointer' }}
                >
                  <Camera size={15} /> {isUrdu ? 'کیمرہ کھولیں' : 'Open Camera'}
                </button>
                <button
                  onClick={() => fileInputRef.current && fileInputRef.current.click()}
                  style={{ flex: 1, display: 'flex', alignItems: 'center', justifyContent: 'center', gap: '6px', background: '#e8f1e7', color: '#2a5434', border: 'none', padding: '12px', borderRadius: '16px', fontSize: '12px', fontWeight: 700, cursor: 'pointer' }}
                >
                  <Upload size={15} /> {isUrdu ? 'تصویر منتخب کریں' : 'Choose File'}
                </button>
              </div>

              <input
                ref={fileInputRef}
                type="file"
                accept="image/*"
                style={{ display: 'none' }}
                onChange={handleFileUpload}
              />
            </div>
          )}

          {/* Quick Test Samples */}
          {!diagnosis && !isScanning && (
            <div style={{ display: 'flex', flexDirection: 'column', gap: '6px' }}>
              <span style={{ fontSize: '11px', fontWeight: 600, color: '#68846e' }}>
                {isUrdu ? 'فوری ٹیسٹ کے لیے نمونہ پتوں کا انتخاب کریں:' : 'Or tap a sample leaf for instant optical test:'}
              </span>
              <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr 1fr', gap: '8px' }}>
                <button
                  onClick={() => loadSample('yellow')}
                  style={{ background: '#fef9c3', border: '1px solid #fde047', borderRadius: '12px', padding: '8px 6px', fontSize: '11px', fontWeight: 600, color: '#854d0e', cursor: 'pointer' }}
                >
                  🍂 {isUrdu ? 'پیلا پتہ' : 'Yellow Leaf'}
                </button>
                <button
                  onClick={() => loadSample('spots')}
                  style={{ background: '#ffedd5', border: '1px solid #fed7aa', borderRadius: '12px', padding: '8px 6px', fontSize: '11px', fontWeight: 600, color: '#9a3412', cursor: 'pointer' }}
                >
                  🟤 {isUrdu ? 'بھورے دھبے' : 'Leaf Spots'}
                </button>
                <button
                  onClick={() => loadSample('healthy')}
                  style={{ background: '#dcfce7', border: '1px solid #bbf7d0', borderRadius: '12px', padding: '8px 6px', fontSize: '11px', fontWeight: 600, color: '#166534', cursor: 'pointer' }}
                >
                  🌿 {isUrdu ? 'صحت مند' : 'Healthy Leaf'}
                </button>
              </div>
            </div>
          )}
        </div>
      )}

      {/* Diagnostic Findings & Solution Section */}
      {diagnosis && (
        <div style={{ display: 'flex', flexDirection: 'column', gap: '14px', animation: 'fadeIn 0.5s ease' }}>
          {/* Analysis Engine Badge */}
          <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', flexWrap: 'wrap', gap: '8px' }}>
            <div style={{ display: 'inline-flex', alignItems: 'center', gap: '6px', background: '#ecfdf5', border: '1px solid #a7f3d0', padding: '5px 12px', borderRadius: '14px', fontSize: '11px', fontWeight: 700, color: '#065f46' }}>
              <Sparkles size={14} color="#059669" />
              <span>{isUrdu ? 'مقامی اے آئی ماڈل تجزیہ' : 'Local AI model analysis'}</span>
            </div>
            {diagnosis.diagnosisType === 'trained_model' && (
              <div style={{ display: 'inline-flex', alignItems: 'center', gap: '6px', background: '#eff6ff', border: '1px solid #bfdbfe', padding: '5px 12px', borderRadius: '14px', fontSize: '11px', fontWeight: 700, color: '#1e40af' }}>
                <ShieldCheck size={13} color="#2563eb" />
                <span>{isUrdu ? 'تربیت یافتہ بیماری ماڈل' : 'Trained disease model'}</span>
              </div>
            )}
            {diagnosis.diagnosisType === 'visual_estimate' && (
              <div style={{ display: 'inline-flex', alignItems: 'center', gap: '6px', background: '#fffbeb', border: '1px solid #fde68a', padding: '5px 12px', borderRadius: '14px', fontSize: '11px', fontWeight: 700, color: '#92400e' }}>
                <Zap size={13} color="#d97706" />
                <span>{isUrdu ? 'ظاہری اندازہ - تصدیق شدہ تشخیص نہیں' : 'Visual estimate - not a confirmed diagnosis'}</span>
              </div>
            )}

            {diagnosis.confidence != null && (
              <span style={{ fontSize: '11px', fontWeight: 700, color: '#56705c', background: '#f1f5f9', padding: '4px 10px', borderRadius: '12px' }}>
                {isUrdu ? 'اعتماد: ' : 'Confidence: '}
                <span style={{ color: diagnosis.confidenceLevel === 'high' ? '#16a34a' : diagnosis.confidenceLevel === 'medium' ? '#ca8a04' : '#64748b' }}>
                  {confidencePct()}{confidenceLevel() ? ` (${confidenceLevel()})` : ''}
                </span>
              </span>
            )}
          </div>
          {diagnosis.modelEngine && (
            <p style={{ fontSize: '10px', color: '#68846e', margin: '-8px 0 0' }}>{diagnosis.modelEngine}</p>
          )}

          {/* Identified Plant Species Banner */}
          {diagnosis.detectedSpecies && diagnosis.detectedSpecies !== 'Unknown' && diagnosis.detectedSpecies !== 'Non-plant object' && (
            <div style={{ background: '#f0fdf4', border: '1px solid #bbf7d0', borderRadius: '18px', padding: '10px 14px', display: 'flex', alignItems: 'center', gap: '10px' }}>
              <span style={{ fontSize: '18px' }}>🌱</span>
              <div>
                <span style={{ fontSize: '10px', fontWeight: 700, color: '#166534', textTransform: 'uppercase' }}>
                  {isUrdu ? 'شناخت شدہ پودا' : 'Identified Plant Species'}
                </span>
                <h4 style={{ fontSize: '14px', fontWeight: 800, color: '#14532d', margin: 0 }} className={isUrdu ? 'urdu-text' : ''}>
                  {isUrdu && diagnosis.plantNameUr ? diagnosis.plantNameUr : diagnosis.detectedSpecies}
                </h4>
                {diagnosis.scientificName && (
                  <p style={{ fontSize: '11px', color: '#166534', margin: '2px 0 0', fontStyle: 'italic' }}>{diagnosis.scientificName}</p>
                )}
              </div>
            </div>
          )}

          {/* Health Score & Status Badge */}
          <div style={{ background: '#fbf9f5', border: '1px solid #dde6dc', borderRadius: '20px', padding: '14px 16px', display: 'flex', alignItems: 'center', justifyContent: 'space-between' }}>
            <div style={{ display: 'flex', alignItems: 'center', gap: '10px' }}>
              <div style={{ width: '42px', height: '42px', borderRadius: '50%', background: isHealthyOrNonPlant() ? '#dcfce7' : isNotPlant() ? '#f1f5f9' : '#fee2e2', display: 'flex', alignItems: 'center', justifyContent: 'center', color: isHealthyOrNonPlant() ? '#16a34a' : isNotPlant() ? '#64748b' : '#dc2626' }}>
                {isHealthyOrNonPlant() ? <CheckCircle2 size={22} /> : isNotPlant() ? <HelpCircle size={22} /> : <AlertCircle size={22} />}
              </div>
              <div>
                <span style={{ fontSize: '11px', fontWeight: 700, color: '#56705c' }}>
                  {isUrdu ? 'تشخیص کا نتیجہ' : 'Diagnostic Finding'}
                </span>
                <h4 style={{ fontSize: '15px', fontWeight: 800, color: '#1b3b24' }} className={isUrdu ? 'urdu-text' : ''}>
                  {isUrdu ? diagnosis.problemUr : diagnosis.problemEn}
                </h4>
              </div>
            </div>
            <div style={{ textAlign: 'right' }}>
              <span style={{ fontSize: '18px', fontWeight: 800, color: isHealthyOrNonPlant() ? '#16a34a' : '#2a5434' }}>
                {confidencePct()}
              </span>
              <p style={{ fontSize: '10px', color: '#68846e' }}>{isUrdu ? 'اے آئی اعتماد' : 'AI confidence'}</p>
            </div>
          </div>

          {/* Explanation */}
          <div style={{ background: '#fffefa', border: '1px solid #dde6dc', borderRadius: '20px', padding: '14px 16px' }}>
            <h5 style={{ fontSize: '13px', fontWeight: 700, color: '#2a5434', marginBottom: '6px' }}>
              📋 {isUrdu ? 'تفصیلی وضاحت' : 'Botanical Explanation'}
            </h5>
            <p style={{ fontSize: '12px', color: '#2b3f2e', lineHeight: 1.6 }} className={isUrdu ? 'urdu-text' : ''}>
              {isUrdu ? diagnosis.explanationUr : diagnosis.explanationEn}
            </p>
          </div>

          {/* Likely Causes */}
          {((isUrdu ? diagnosis.causesUr : diagnosis.causesEn) || []).length > 0 && (
            <div style={{ background: '#fffefa', border: '1px solid #dde6dc', borderRadius: '20px', padding: '14px 16px' }}>
              <h5 style={{ fontSize: '13px', fontWeight: 700, color: '#b45309', marginBottom: '8px', display: 'flex', alignItems: 'center', gap: '6px' }}>
                <ShieldAlert size={15} /> {isUrdu ? 'ممکنہ وجوہات' : 'Probable Causes'}
              </h5>
              <ul style={{ paddingLeft: isUrdu ? '0' : '18px', paddingRight: isUrdu ? '18px' : '0', display: 'flex', flexDirection: 'column', gap: '6px', fontSize: '12px', color: '#2b3f2e' }} className={isUrdu ? 'urdu-text' : ''}>
                {(isUrdu ? diagnosis.causesUr : diagnosis.causesEn)?.map((c, i) => (
                  <li key={i}>{c}</li>
                ))}
              </ul>
            </div>
          )}

          {/* Step-by-Step Home Remedies & Safe Organic Medicine */}
          {((isUrdu ? diagnosis.remediesUr : diagnosis.remediesEn) || []).length > 0 && (
            <div style={{ background: '#f4fbf5', border: '1px solid #ccebd0', borderRadius: '20px', padding: '16px' }}>
              <h5 style={{ fontSize: '13px', fontWeight: 800, color: '#1b3b24', marginBottom: '10px', display: 'flex', alignItems: 'center', gap: '6px' }}>
                🏡 {isUrdu ? 'محفوظ نامیاتی علاج اور طریقہ کار' : 'Organic Remedies & Treatment'}
              </h5>
              <ul style={{ paddingLeft: isUrdu ? '0' : '18px', paddingRight: isUrdu ? '18px' : '0', display: 'flex', flexDirection: 'column', gap: '8px', fontSize: '12px', color: '#1e3822', lineHeight: 1.5 }} className={isUrdu ? 'urdu-text' : ''}>
                {(isUrdu ? diagnosis.remediesUr : diagnosis.remediesEn)?.map((r, i) => (
                  <li key={i}><b>{i + 1}.</b> {r}</li>
                ))}
              </ul>

              {/* Plant Medicine */}
              {((isUrdu ? diagnosis.medicinesUr : diagnosis.medicinesEn) || []).length > 0 && (
                <div style={{ marginTop: '12px', paddingTop: '10px', borderTop: '1px dashed #b5dfba' }}>
                  <span style={{ fontSize: '11px', fontWeight: 700, color: '#166534', display: 'flex', alignItems: 'center', gap: '5px' }}>
                    <ShieldCheck size={14} /> {isUrdu ? 'محفوظ نباتاتی دوا / نیم کا تیل:' : 'Safe Botanical Product / Neem Oil:'}
                  </span>
                  <p style={{ fontSize: '11px', color: '#2a5434', marginTop: '3px', lineHeight: 1.4 }} className={isUrdu ? 'urdu-text' : ''}>
                    {(isUrdu ? diagnosis.medicinesUr : diagnosis.medicinesEn)?.[0]}
                  </p>
                </div>
              )}
            </div>
          )}

          {/* Confidence Note & AI Disclaimer */}
          {(isUrdu ? diagnosis.confidenceNoteUr : diagnosis.confidenceNoteEn) && (
            <div style={{ background: '#f8fafc', border: '1px solid #e2e8f0', borderRadius: '16px', padding: '10px 14px', display: 'flex', alignItems: 'flex-start', gap: '8px' }}>
              <span style={{ fontSize: '13px', marginTop: '1px' }}>💡</span>
              <p style={{ fontSize: '11px', color: '#475569', margin: 0, lineHeight: 1.5 }} className={isUrdu ? 'urdu-text' : ''}>
                {isUrdu ? diagnosis.confidenceNoteUr : diagnosis.confidenceNoteEn}
              </p>
            </div>
          )}

          {/* Plant-Specific Care Graph directly underneath */}
          {selectedProfile && !isNotPlant() && (
            <div style={{ background: '#fffefa', border: '1px solid #dde6dc', borderRadius: '24px', padding: '16px' }}>
              <CareGauges profile={selectedProfile} isUrdu={isUrdu} />
            </div>
          )}
        </div>
      )}
    </div>
  );
}
