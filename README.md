# PlantCare — A Cute, Smart & Professional Botanical Plant Care Application

[![Java Version](https://img.shields.io/badge/Java-17%20%2F%2021%20%2F%2027-4CAF50.svg)](https://adoptium.net/)
[![Frontend](https://img.shields.io/badge/Frontend-React%2018%20%2B%20Vite%20(Vertical%20Mobile%20UI)-61DAFB.svg)]()
[![Backend](https://img.shields.io/badge/Backend-Java%20REST%20%2B%20SQLite%20JDBC-003B57.svg)]()
[![Platform](https://img.shields.io/badge/Platform-Windows-0078D6.svg)]()
[![Bilingual](https://img.shields.io/badge/Languages-English%20%7C%20اردو-E27E78.svg)]()

> A calming, modern, and professional botanical application with an authentic **Vertical Mobile Frame UI**, **Google Gemini AI Vision-Based Scanner (Webcam + Photo Analysis)** with **Offline Rule-Based Fallback**, interactive **Plant Care Gauges**, **SVG Growth Curves**, and a robust **Java + SQLite backend** with PBKDF2 cryptography.

---

### 🔑 Google Gemini AI Vision Setup (Optional but Recommended)

PlantCare features real vision-based plant diagnosis and species identification powered by the **Google Gemini Flash API** (`gemini-2.5-flash`), with a seamless **offline rule-based botanical fallback**.

To enable real AI vision scanning, set your Gemini API key in your terminal before launching:

#### In Windows PowerShell:
```powershell
$env:GEMINI_API_KEY="your_actual_gemini_api_key_here"
.\run_modern.ps1
```

#### In Windows Command Prompt (CMD):
```cmd
set GEMINI_API_KEY=your_actual_gemini_api_key_here
run_modern.bat
```

> [!NOTE]
> **Offline Fallback**: If `GEMINI_API_KEY` is not set, or if internet/quota issues occur, PlantCare automatically falls back to its built-in rule-based botanical diagnostic engine. The UI displays an "Offline basic analysis" badge indicating why fallback was used.
> **Security**: The API key is read solely by the backend Java server from the environment variable. It is NEVER exposed to the frontend or committed to source control. A template is provided in `.env.example`.

---

### 🚀 Quick Start (Single-Click Launch)

To launch the modern vertical application:
```cmd
run_modern.bat
```
*(Or in PowerShell: `./run_modern.ps1`)*

This starts:
1. **Java SQLite REST Backend** at `http://localhost:8080/api`
2. **React Vertical Aesthetic UI** at `http://localhost:5173`
3. Automatically opens the application in your default browser window!

---

## 🌿 Overview & Botanical Aesthetic

PlantCare is crafted with a soft, soothing botanical aesthetic:
- **Soft Sage Green** (`#6B8F71`, `#E8F1E7`) & **Forest Green** (`#1B3B24`, `#2A5434`)
- **Cream & Warm Ivory** (`#FAF9F5`, `#FFFEFA`) card surfaces
- **Subtle Floral Pink Accents** (`#E27E78`, `#FCEAE8`)
- **Dark Green Text** (`#1B3120`) for high contrast and readability
- Rounded cards, pill buttons, smooth hover transitions, and clean typography
- Crisp Java 2D vector icons (leaf, flower, sun, droplet, microscope, thermometer, growth chart)
- **Zero external asset dependencies**: All vector icons and visual charts render cleanly on high-DPI displays without missing image files or blurry scaling.

---

## ✨ Key Features

### 1. 🔐 Secure Account Registration & Login
- User registration with **Full Name**, **Email Address**, **Password**, and **Confirm Password**.
- Input validation: Real-time email syntax verification, password length rules, and duplicate email prevention.
- Cryptographic security: Passwords hashed using **PBKDF2WithHmacSHA256** with 65,536 iterations and cryptographically secure random salts. Zero plaintext credentials.
- **Strict User Privacy & Isolation**: Every scan, plant record, growth measurement, and activity log is tied to the authenticated user ID. One user can never view another user's private data.
- Personalized greeting on dashboard displaying the user's actual saved account name (e.g. *"Hello, Tarooba! 🌸"*).

### 2. 🏠 Personalized Botanical Home Dashboard
- Welcome banner personalized with the authenticated user's name.
- **100% Authentic Live Database Metrics**:
  - Total Plant Scans
  - Registered Plants
  - Growth Measurements Logged
  - Total Activities Recorded
- Quick-action shortcuts directly into Scanner, Care Graphs, Growth Tracker, and Troubleshoot.
- **Plant Care Tip of the Day** with practical horticultural guidance.
- **Recent Activity Feed** showing latest timestamped events.

### 3. 🔍 Plant & Flower Health Scanner
- Select any plant photo from your computer (`.jpg`, `.jpeg`, `.png`, `.bmp`, `.gif`).
- Image preview card with automated pixel resolution and color metric inspection.
- Includes convenient built-in sample leaf images for instant testing without browsing files.
- **Transparent Botanical Diagnostic Engine**:
  - Gathers real image color balance: Green foliage vigor ratio, chlorosis yellowing shift, and necrotic browning patches.
  - Cross-references user-confirmed physical symptoms (Yellow leaves, Leaf spots, Wilting, Root odor, White powdery mildew, Bugs/webbing, Dry crispy edges, Pale growth).
  - Honestly and transparently explains diagnostic limitations (disclosing that an ordinary camera cannot measure subsurface soil moisture or bacterial root rot).
  - Automatically records scan timestamp and persists results in SQLite.

### 4. 🌐 Complete Bilingual Results (English & اردو Urdu)
Every diagnostic result and treatment plan is provided in full bilingual detail:
- **Problem Name**: English & Urdu (e.g., *Yellowing Leaves (Chlorosis)* / *پتے پیلے ہونا (کلوروسس)*)
- **Scientific Explanation**: English & Urdu
- **Possible Causes**: Detailed bullet points in English & Urdu
- **Symptoms**: Observed indicators in English & Urdu
- **Step-by-Step Home Remedies**: Practical care steps in English & Urdu
- **Safe Plant Medicine**: Organic, safe treatments (e.g., Neem oil, potassium bicarbonate, diluted hydrogen peroxide) with proper warnings against chemical overuse
- **Prevention Tips**: English & Urdu
- **Language Switcher**: Toggle between **Bilingual Side-by-Side**, **English Only**, or **اردو Only** at any moment. Includes font fallback and Right-to-Left (RTL) layout support.

### 5. 📊 Plant-Specific Care Graph (Core Feature)
Directly below the diagnosis and in a dedicated explorer, PlantCare renders species-specific care requirements for supported botanical species:
1. **Sunlight Gauge**: Daily photoperiod hours (0–12 hrs) + light classification (*Full Sun*, *Bright Indirect*, *Partial Shade*, *Low Light*).
2. **Watering Meter**: Watering interval schedule (days) + hydration guidance.
3. **Soil Moisture & Drainage**: Specific soil substrate rules (*Well-draining chunky aroid mix*, *Fast-draining cactus mix*, etc.).
4. **Temperature Thermometer**: Optimal min-max temperature range (°C).
5. **Humidity Ring/Meter**: Recommended relative humidity percentage (RH%).
6. **Care Difficulty & Botanical Profile**: Documented horticultural overview.
- Clearly distinguishes documented species requirements from measured environmental conditions.

### 6. 📈 Growth Progress Tracking (Authentic Growth Curve)
- Register personal plants and log height measurements over time in centimeters.
- Records date, plant nickname, height, health status (*Healthy*, *New Shoots*, *Recovering*), and notes.
- **Interactive 2D Growth Trajectory Chart**:
  - Plots actual recorded measurements over time using smooth curves, data points, value callouts, and clean gridlines.
  - Displays summary statistics: Current Height, Net Growth (e.g. `+6.0 cm`), and Total Entries.
  - Strictly plots saved data: Never generates fake or random growth curves.
  - Full history table with ability to delete erroneous records.

### 7. 🕒 Persistent Daily Usage & Care History
- Automatically records application events:
  - Account `LOGIN` and `LOGOUT`
  - Plant health `SCAN` and diagnoses
  - Plant registration (`PLANT_ADDED`)
  - Height measurements (`GROWTH_LOGGED`)
- Search by keyword and filter by event category (`SCAN`, `LOGIN`, `GROWTH_LOGGED`, etc.).
- Modal viewer to inspect past scans with complete bilingual diagnoses and treatments.
- Persists reliably across application restarts in local SQLite database.

### 8. 🩺 Care Troubleshoot & About
- **Troubleshoot Assistant**: Searchable, bilingual encyclopedia addressing common plant issues (Yellow leaves, Limp drooping foliage, Crispy leaf tips, Indoor bugs/pests, Sunburn).
- **About**: Explains the application architecture, university DSA project features, and scientific integrity pledge.

---

## 🛠️ Technology Stack & Zero-Cost Architecture

- **Programming Language**: Java (JDK 17, 21, or 27 compatible).
- **GUI Toolkit**: Java Swing with FlatLaf botanical styling and custom Java 2D vector graphics.
- **Database**: SQLite 3 via `sqlite-jdbc` (Zero-configuration local file: `plantcare.db`).
- **Security**: PBKDF2WithHmacSHA256 with SecureRandom salt generation (Java standard library).
- **Zero Paid Dependencies**: 100% free, open-source, runs completely offline on Windows without subscriptions, web servers, Python, or Node.js.

---

## 🚀 How to Build & Run on Windows

### Prerequisites
- Windows 10 or 11
- Java Development Kit (JDK 17 or higher installed). Verify by running:
  ```powershell
  java -version
  javac -version
  ```

### Option A: One-Click PowerShell Launcher (Recommended)
Simply open PowerShell in the project directory and run:
```powershell
.\run.ps1
```
*(If PowerShell restricts script execution, run with `-ExecutionPolicy Bypass`:)*
```powershell
powershell -ExecutionPolicy Bypass -File .\run.ps1
```

### Option B: Windows Command Prompt (Batch file)
Double-click `run.bat` in Windows Explorer or run from CMD:
```cmd
run.bat
```

### Option C: Manual Compilation & Run
```powershell
# 1. Compile source files into bin/
javac -encoding UTF-8 -cp "lib\*" -d bin (Get-ChildItem -Path src\main\java -Filter *.java -Recurse | Select-Object -ExpandProperty FullName)

# 2. Run PlantCare Main
java -cp "bin;lib\*" com.plantcare.Main
```

### Option D: Maven (If Maven is installed)
```bash
mvn clean compile exec:java
```

---

## 🧪 Automated Test Suite Verification

PlantCare includes a comprehensive automated test suite verifying all 8 critical subsystems:
```powershell
# Compile and run test suite
javac -encoding UTF-8 -cp "bin;lib\*" -d bin src\test\java\com\plantcare\PlantCareComprehensiveTest.java
java -cp "bin;lib\*" com.plantcare.PlantCareComprehensiveTest
```

### Test Results
```
=================================================================
🌿 PLANTCARE COMPREHENSIVE AUTOMATED TEST SUITE 🌿
=================================================================

▶ Testing Database Initialization... PASSED ✓
▶ Testing PBKDF2 Password Hashing & Security... PASSED ✓
▶ Testing Duplicate Email Prevention & Validation... PASSED ✓
▶ Testing User Data Isolation (Strict Privacy)... PASSED ✓
▶ Testing Botanical Knowledge Base & Care Profiles... PASSED ✓
▶ Testing Transparent Diagnostic Engine & Bilingual Output... PASSED ✓
▶ Testing Daily Usage Activity Logging & Persistence... PASSED ✓
▶ Testing Growth Tracking & Trend Calculation... PASSED ✓

=================================================================
🏁 TEST SUMMARY: 8 / 8 TESTS PASSED SUCCESSFULLY!
=================================================================
```

---

## 📁 Project Directory Structure

```
e:\3RD SEM\plantcare antigrvity\
├── run_modern.bat                               # Main 1-click launcher (starts Backend + Frontend + Browser)
├── run_modern.ps1                               # Main PowerShell launcher
├── run.bat                                      # Quick root launcher
├── run.ps1                                      # Quick PowerShell launcher
├── build.bat                                    # Root build script (builds both backend and frontend)
├── build.ps1                                    # Root PowerShell build script
├── README.md                                    # Complete project documentation
│
├── backend\                                     # 🌿 JAVA + SQLITE BACKEND
│   ├── pom.xml                                  # Maven build specification
│   ├── plantcare.db                             # Persistent SQLite database (auto-managed)
│   ├── run_server.bat                           # Launch Java REST API Server (Port 8080)
│   ├── run_server.ps1                           # PowerShell REST API Launcher
│   ├── run.bat                                  # Legacy Swing Desktop GUI launcher
│   ├── run.ps1                                  # Legacy Swing PowerShell launcher
│   ├── build.bat                                # Backend Java compiler script
│   ├── build.ps1                                # Backend PowerShell build script
│   ├── lib\                                     # Zero-dependency local libraries
│   │   ├── sqlite-jdbc-3.46.1.3.jar             # SQLite JDBC driver
│   │   └── flatlaf-3.5.4.jar                    # FlatLaf styling engine
│   ├── bin\                                     # Compiled bytecode (.class)
│   └── src\
│       ├── main\
│       │   ├── java\com\plantcare\
│       │   │   ├── server\ApiServer.java        # Embedded zero-dependency REST HTTP Server (Port 8080)
│       │   │   ├── db\DatabaseManager.java      # SQLite connection & schema lifecycle
│       │   │   ├── db\*.java                    # UserDao, PlantDao, ScanDao, GrowthDao, ActivityDao
│       │   │   ├── model\*.java                 # User, Plant, PlantProfile, ScanRecord, GrowthRecord
│       │   │   ├── service\*.java               # AuthService, DiagnosticEngine, BotanicalKnowledgeBase
│       │   │   ├── ui\*.java                    # Java Swing Views & Components
│       │   │   └── Main.java                    # Application bootstrap
│       │   └── resources\samples\               # Built-in leaf sample images
│       └── test\java\com\plantcare\             # 8/8 Automated JUnit-style test suite
│
└── frontend\                                    # 📱 MODERN REACT (VITE) VERTICAL UI
    ├── package.json                             # Frontend dependencies & scripts
    ├── vite.config.js                           # Vite configuration (Port 5173, host enabled)
    ├── index.html                               # Mobile viewport HTML template
    ├── public\                                  # Static icons and assets
    └── src\
        ├── main.jsx                             # React bootstrap
        ├── App.jsx                              # Root view switcher & language controller
        ├── App.css / index.css                  # Modern vertical mobile frame & laser scanner animations
        ├── api.js                               # REST API client connecting to Java Backend (Port 8080)
        └── components\
            ├── Header.jsx                       # Botanical logo & English/Urdu switch
            ├── BottomNav.jsx                    # Mobile bottom navigation tabs
            ├── ScannerView.jsx                  # Authentic Physical Scanner (Webcam + Upload + Laser HUD)
            ├── CareGauges.jsx                   # Interactive Sunlight, Water, Temp & Humidity meters
            ├── CareGraphView.jsx                # Dedicated 14-species care profile explorer
            ├── GrowthTracker.jsx                # Height measurement form & SVG growth curve
            ├── DashboardView.jsx                # Real-time stats & personalized greeting
            ├── HistorySection.jsx               # Searchable activity & scan audit trail
            ├── TroubleshootSection.jsx          # Bilingual accordion problem catalog
            └── AuthModal.jsx                    # Login / registration modal with quick demo login
```

---

## 💡 Pre-seeded Demo Credentials (Optional)

You can create any new account via the **Create Account** button. For instant evaluation, a pre-seeded account is also available:
- **Email**: `tarooba@plantcare.local`
- **Password**: `plant123`

---

## 📜 Academic Integrity & Honest Diagnostic Disclosure

PlantCare follows strict software engineering and horticultural ethics:
1. **No Simulated Black Boxes**: The diagnostic assistant combines real pixel color metric sampling with documented botanical symptom matching. It never claims to have a cloud neural network or black-box magic.
2. **Environmental Measurement Disclosure**: An ordinary camera image cannot reliably measure soil moisture, room humidity, or bacterial root presence. The application explicitly informs the user that these are recommendations and encourages physical soil inspection.
3. **Real Data Integrity**: Growth curves and dashboard statistics reflect only authentic user-recorded data.
