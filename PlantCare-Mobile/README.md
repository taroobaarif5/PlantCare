# PlantCare Mobile (Android · React Native · Expo SDK 58)

A native Android app for PlantCare. It talks to the **existing PlantCare Java backend** (port 8080), which
forwards each photo to the local AI (`PlantCare-API`, PlantVillage MobileNetV2 + CLIP) and saves the
scan history in the same SQLite database used by the web app. No paid APIs.

```
Phone (Expo app) --Wi-Fi--> Java backend :8080 --localhost--> PlantCare-API :8000 (AI)
                                  |
                                  +--> SQLite (users, scan history)
```

## Screens
Welcome · Sign up · Log in · Home dashboard ("Hello, name") · Scanner (camera / gallery) · Diagnosis result
(English ⇄ Urdu) · Scan history + details · Care tips · About & server settings.

## Test on your Android phone with Expo Go

1. **Backend running on the PC** - it starts automatically at login (scheduled task "PlantCare Servers").
   Check: `powershell -ExecutionPolicy Bypass -File ..\service\status.ps1`
2. **Allow the phone through Windows Firewall (one time, as Administrator):**
   right-click `allow-phone-access.ps1` → *Run with PowerShell* (as admin). It opens ports 8080 and 8081
   on **Private** networks only. Your Wi-Fi must be set to *Private* in Windows network settings.
3. Install **Expo Go** from the Google Play Store on the phone.
4. Phone and PC on the **same Wi-Fi**.
5. Double-click `start_mobile.bat`. A QR code appears in the window.
6. Open Expo Go → *Scan QR code* → scan it. PlantCare opens on the phone.
7. In the app: *About PlantCare → Server connection → Save & test connection* should say *Connected*.
   (In Expo Go the server address is detected automatically from the PC that served the app.)

If the phone cannot connect: check the firewall step, that both devices use the same Wi-Fi (not guest Wi-Fi
with client isolation), and that `http://<PC-Wi-Fi-IP>:8080/api/profiles` opens in the phone's browser.

## Build a standalone APK (free) with EAS

Double-click **`build_apk.bat`** (asks you to log in to your free Expo account the first time).
It uploads **only this folder** to EAS: `EAS_NO_VCS=1` + `EAS_PROJECT_ROOT` stop EAS from uploading the whole
git repository (which contains `backend/plantcare.db`), and `.easignore` skips `node_modules`, `tools`, etc.
To check what would be uploaded without building:
```
set EAS_NO_VCS=1
set EAS_PROJECT_ROOT=%CD%
npx eas-cli@latest build:inspect -p android --profile preview --stage archive --output %TEMP%\eas-archive
```

The build runs in the Expo cloud; when it finishes, open the download link on the phone, allow
"install unknown apps" for your browser, and install the APK. The signing keystore is stored on Expo's servers.

Notes:
- Expo project: `@tarooba/plantcare`. Free plan: limited Android builds per month, builds may wait in a queue.
- The APK has no Expo dev server. It uses `extra.apiBaseUrl` from `app.json` (currently
  `http://192.168.1.51:8080`). If the PC gets another Wi-Fi address, change it in the app under
  **Server settings** (on the login screen) - no rebuild needed. Plain HTTP is allowed via
  `expo-build-properties` (`usesCleartextTraffic`) because the backend runs on your local network.
- The PC must be on, with the PlantCare servers running and the firewall rules from `allow-phone-access.ps1`.
- `production` profile builds an `.aab` for the Play Store.

## Development
```
npm install
npx expo start            # Expo Go / web (press w)
npx tsc --noEmit          # type-check
npx expo lint             # lint
```
