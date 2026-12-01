# Starts the Expo dev server for testing PlantCare on your Android phone with Expo Go.
# Also opens a web page with a big QR code (and the address to type in Expo Go), because some
# Windows terminals do not show Expo's own QR code.
$ErrorActionPreference = 'Continue'
Set-Location $PSScriptRoot
$Host.UI.RawUI.WindowTitle = 'PlantCare Mobile - keep this window open'
Remove-Item Env:CI -ErrorAction SilentlyContinue   # CI mode hides the QR code and disables reloads

# 1. PC Wi-Fi address (not the Hyper-V "vEthernet" adapter)
$wifi = Get-NetIPAddress -AddressFamily IPv4 -ErrorAction SilentlyContinue |
    Where-Object { $_.InterfaceAlias -match 'Wi-?Fi|Wireless|WLAN' -and $_.IPAddress -notmatch '^169\.254' } | Select-Object -First 1
if (-not $wifi) {
    $wifi = Get-NetIPAddress -AddressFamily IPv4 | Where-Object { $_.InterfaceAlias -match 'Ethernet' -and $_.InterfaceAlias -notmatch 'vEthernet' -and $_.IPAddress -notmatch '^169\.254' } | Select-Object -First 1
}
if (-not $wifi) { Write-Host "Could not find a Wi-Fi address - connect the PC to Wi-Fi and try again." -ForegroundColor Red; exit 1 }
$ip = $wifi.IPAddress
$env:REACT_NATIVE_PACKAGER_HOSTNAME = $ip
$url = "exp://${ip}:8081"

# 2. Backend check (Java :8080 + AI)
try { $ok = (Invoke-WebRequest -UseBasicParsing http://127.0.0.1:8080/api/profiles -TimeoutSec 5).StatusCode -eq 200 } catch { $ok = $false }
if (-not $ok) {
    Write-Host "PlantCare backend is not running - starting the 'PlantCare Servers' task..." -ForegroundColor Yellow
    Start-ScheduledTask -TaskName 'PlantCare Servers' -ErrorAction SilentlyContinue
}

# 3. Free port 8081 only if an old Expo/Metro (node) is still holding it
Get-NetTCPConnection -State Listen -LocalPort 8081 -ErrorAction SilentlyContinue | ForEach-Object {
    $p = Get-Process -Id $_.OwningProcess -ErrorAction SilentlyContinue
    if ($p -and $p.ProcessName -eq 'node') { & taskkill.exe /PID $p.Id /T /F | Out-Null; Write-Host "Stopped an old Expo server (PID $($p.Id))." }
}

if (-not (Test-Path node_modules)) { Write-Host "Installing app packages (first time only)..."; npm install }

# 4. QR page in the browser
$page = Join-Path $env:TEMP 'plantcare-expo-qr.html'
python -c "import qrcode" 2>$null
if ($LASTEXITCODE -ne 0) { python -m pip install --quiet qrcode | Out-Null }
python "$PSScriptRoot\tools\make_qr_page.py" $url $page | Out-Null
if (Test-Path $page) { Start-Process $page }

Write-Host ""
Write-Host "=============================================================" -ForegroundColor Green
Write-Host "  On your phone: open Expo Go and scan the QR code in your browser," -ForegroundColor Green
Write-Host "  or tap 'Enter URL manually' and type:" -ForegroundColor Green
Write-Host ""
Write-Host "        $url" -ForegroundColor Yellow
Write-Host ""
Write-Host "  Phone and PC must be on the same Wi-Fi. KEEP THIS WINDOW OPEN." -ForegroundColor Green
Write-Host "=============================================================" -ForegroundColor Green
Write-Host ""

# 5. Expo dev server (stays running in this window)
npx expo start --lan --port 8081
