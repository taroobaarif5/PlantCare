# PlantCare server supervisor (run by Windows Task Scheduler - see service\install.ps1)
#
# Keeps the three PlantCare servers running independently of any terminal / Claude Desktop:
#   AI API (Python/FastAPI) :8000   Java backend :8080   React/Vite frontend :5173
# - single instance (named mutex): a second supervisor exits immediately
# - adopts servers that are already running and healthy instead of starting duplicates
# - health check every 10 s; restarts a server that exited or stays unhealthy (hung)
# - never kills a program it did not start; if a port is taken by something else it logs and waits
# - crash-loop protection: max 5 restarts per 10 minutes per server, then 5-minute pauses
# - logs: <project>\logs\supervisor.log and <project>\logs\<server>.out.log / .err.log
$ErrorActionPreference = 'Continue'
$Root = Split-Path -Parent $PSScriptRoot
$LogDir = Join-Path $Root 'logs'
New-Item -ItemType Directory -Force -Path $LogDir | Out-Null
$SupLog = Join-Path $LogDir 'supervisor.log'

function Log([string]$msg) {
    $line = '{0:yyyy-MM-dd HH:mm:ss} {1}' -f (Get-Date), $msg
    for ($i = 0; $i -lt 3; $i++) { try { Add-Content -Path $SupLog -Value $line -Encoding UTF8 -ErrorAction Stop; return } catch { Start-Sleep -Milliseconds 200 } }
}

$createdNew = $false
$mutex = New-Object System.Threading.Mutex($true, 'Local\PlantCareSupervisor', [ref]$createdNew)
if (-not $createdNew) { Log "Another supervisor is already running (mutex) - this instance exits."; exit 0 }

if ((Test-Path $SupLog) -and (Get-Item $SupLog).Length -gt 2MB) { Move-Item $SupLog "$SupLog.1" -Force }
Log "===== Supervisor started (PID $PID, user $env:USERNAME, parent PID $((Get-CimInstance Win32_Process -Filter "ProcessId=$PID").ParentProcessId), root $Root) ====="

function Resolve-Tool($name, [string[]]$fallbacks) {
    $c = Get-Command $name -ErrorAction SilentlyContinue
    if ($c) { return $c.Source }
    foreach ($f in $fallbacks) { if (Test-Path $f) { return $f } }
    return $null
}
$python = Resolve-Tool 'python' @("$env:LOCALAPPDATA\Programs\Python\Python311\python.exe")
$node   = Resolve-Tool 'node'   @("$env:ProgramFiles\nodejs\node.exe")
$java   = $null
$javaStub = Resolve-Tool 'java' @()
if ($javaStub) {
    # Use the real JDK java.exe (the Oracle "javapath" stub spawns a child, which breaks process tracking)
    $home_ = (& $javaStub -XshowSettings:properties -version 2>&1 | Select-String 'java.home' | Select-Object -First 1)
    if ($home_) { $cand = Join-Path ($home_.ToString().Split('=')[1].Trim()) 'bin\java.exe'; if (Test-Path $cand) { $java = $cand } }
    if (-not $java) { $java = $javaStub }
}
Log "Tools: python=$python | java=$java | node=$node"

$env:PYTHONUNBUFFERED = '1'
$env:PYTHONIOENCODING = 'utf-8'
$env:PYTHONWARNINGS = 'ignore'

$Servers = @(
    @{ Name = 'ai-api';   Port = 8000; Exe = $python; Dir = (Join-Path $Root 'PlantCare-API')
       Args = '-m uvicorn app.main:app --host 127.0.0.1 --port 8000'
       Health = 'http://127.0.0.1:8000/health'; Grace = 240 }
    @{ Name = 'backend';  Port = 8080; Exe = $java; Dir = (Join-Path $Root 'backend')
       Args = '--enable-native-access=ALL-UNNAMED -cp "bin;lib\*" com.plantcare.server.ApiServer'
       Health = 'http://127.0.0.1:8080/api/profiles'; Grace = 60 }
    @{ Name = 'frontend'; Port = 5173; Exe = $node; Dir = (Join-Path $Root 'frontend')
       Args = 'node_modules\vite\bin\vite.js --port 5173 --strictPort'
       Health = 'http://127.0.0.1:5173/'; Grace = 90 }
)
foreach ($s in $Servers) { $s.Proc = $null; $s.StartedAt = [datetime]::MinValue; $s.Fails = 0; $s.Restarts = New-Object System.Collections.ArrayList; $s.LastBusyLog = [datetime]::MinValue }

function Test-Health($url) {
    try { $r = Invoke-WebRequest -UseBasicParsing -Uri $url -TimeoutSec 8; return ($r.StatusCode -eq 200) } catch { return $false }
}
function Get-PortOwner($port) {
    $c = Get-NetTCPConnection -State Listen -LocalPort $port -ErrorAction SilentlyContinue | Select-Object -First 1
    if ($c) { return Get-Process -Id $c.OwningProcess -ErrorAction SilentlyContinue }
    return $null
}
function Stop-Tree($procId) { & taskkill.exe /PID $procId /T /F 2>&1 | Out-Null }

function Start-Server($s) {
    if (-not $s.Exe) { Log "[$($s.Name)] cannot start: executable not found"; return }
    if (-not (Test-Path $s.Dir)) { Log "[$($s.Name)] cannot start: folder $($s.Dir) not found"; return }
    $out = Join-Path $LogDir "$($s.Name).out.log"; $err = Join-Path $LogDir "$($s.Name).err.log"
    foreach ($f in $out, $err) { if (Test-Path $f) { Move-Item $f ($f -replace '\.log$', '.prev.log') -Force -ErrorAction SilentlyContinue } }
    try {
        $p = Start-Process -FilePath $s.Exe -ArgumentList $s.Args -WorkingDirectory $s.Dir -WindowStyle Hidden `
             -RedirectStandardOutput $out -RedirectStandardError $err -PassThru -ErrorAction Stop
        $null = $p.Handle  # cache the handle so ExitCode is available after the process exits
        $s.Proc = $p; $s.StartedAt = Get-Date; $s.Fails = 0; [void]$s.Restarts.Add((Get-Date))
        Log "[$($s.Name)] started PID $($p.Id): $($s.Exe) $($s.Args)"
    } catch { Log "[$($s.Name)] start FAILED: $($_.Exception.Message)" }
}

function Check-Server($s) {
    $alive = $s.Proc -and -not $s.Proc.HasExited
    if (Test-Health $s.Health) {
        if ($s.Fails -gt 0) { Log "[$($s.Name)] healthy again" }
        $s.Fails = 0
        if (-not $alive) {
            $owner = Get-PortOwner $s.Port
            if ($owner -and ($s.Proc -eq $null -or $s.Proc.Id -ne $owner.Id)) {
                $s.Proc = $owner; $s.StartedAt = Get-Date
                Log "[$($s.Name)] adopted already-running healthy server PID $($owner.Id) ($($owner.ProcessName)) - not starting a duplicate"
            }
        }
        return
    }
    if ($alive -and ((Get-Date) - $s.StartedAt).TotalSeconds -lt $s.Grace) { return }
    $s.Fails++
    if ($alive -and $s.Fails -lt 3) { Log "[$($s.Name)] health check failed ($($s.Fails)/3)"; return }
    if ($alive) {
        Log "[$($s.Name)] unhealthy for 3 checks - restarting hung process PID $($s.Proc.Id)"
        Stop-Tree $s.Proc.Id; Start-Sleep -Seconds 2
    } elseif ($s.Proc) {
        $code = $s.Proc.ExitCode; if ($null -eq $code) { $code = 'n/a (adopted process)' }
        Log "[$($s.Name)] process PID $($s.Proc.Id) exited (code $code) - see logs\$($s.Name).err.log"
    }
    $s.Proc = $null
    $owner = Get-PortOwner $s.Port
    if ($owner) {
        if (((Get-Date) - $s.LastBusyLog).TotalMinutes -ge 5) {
            Log "[$($s.Name)] port $($s.Port) is held by $($owner.ProcessName) PID $($owner.Id) that is not answering health checks - not starting a duplicate"
            $s.LastBusyLog = Get-Date
        }
        return
    }
    $cutoff = (Get-Date).AddMinutes(-10)
    $recent = @($s.Restarts | Where-Object { $_ -gt $cutoff })
    if ($recent.Count -ge 5) {
        $last = ($s.Restarts | Measure-Object -Maximum).Maximum
        if (((Get-Date) - $last).TotalMinutes -lt 5) { return }
        Log "[$($s.Name)] crash loop detected ($($recent.Count) restarts in 10 min) - retrying after pause"
    }
    Start-Server $s
}

try {
    while ($true) {
        foreach ($s in $Servers) { try { Check-Server $s } catch { Log "[$($s.Name)] check error: $($_.Exception.Message)" } }
        Start-Sleep -Seconds 10
    }
} finally {
    Log "Supervisor stopping (servers keep running; next supervisor will adopt them)"
    $mutex.ReleaseMutex()
}
