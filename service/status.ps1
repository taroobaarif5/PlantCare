# Shows PlantCare task, supervisor and server status.  Usage: powershell -ExecutionPolicy Bypass -File service\status.ps1
$Root = Split-Path -Parent $PSScriptRoot
$t = Get-ScheduledTask -TaskName 'PlantCare Servers' -ErrorAction SilentlyContinue
if ($t) { $i = $t | Get-ScheduledTaskInfo; "Task 'PlantCare Servers': $($t.State)  (last run $($i.LastRunTime), result $($i.LastTaskResult))"; "  runs: $($t.Actions[0].Arguments)" }
else { "Task 'PlantCare Servers': NOT INSTALLED (run service\install.ps1)" }
$sup = Get-CimInstance Win32_Process -Filter "Name='powershell.exe'" | Where-Object { $_.CommandLine -like '*supervisor.ps1*' }
"Supervisor: " + $(if ($sup) { "running, PID " + (($sup | ForEach-Object ProcessId) -join ', ') } else { 'not running' })
foreach ($s in @(@('Frontend', 5173, 'http://127.0.0.1:5173/'), @('Java backend', 8080, 'http://127.0.0.1:8080/api/profiles'), @('AI API', 8000, 'http://127.0.0.1:8000/health'))) {
    $c = Get-NetTCPConnection -State Listen -LocalPort $s[1] -ErrorAction SilentlyContinue | Select-Object -First 1
    $p = if ($c) { Get-Process -Id $c.OwningProcess -ErrorAction SilentlyContinue }
    try { $code = (Invoke-WebRequest -UseBasicParsing $s[2] -TimeoutSec 8).StatusCode } catch { $code = 'DOWN' }
    "{0,-13} port {1}: HTTP {2}  {3}" -f $s[0], $s[1], $code, $(if ($p) { "PID $($p.Id) $($p.ProcessName)" } else { 'no listener' })
}
"Logs: $Root\logs"
