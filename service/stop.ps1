# Stops the PlantCare supervisor and its three servers (they start again at next login, or with
# service\install.ps1 / run_modern.bat). Only stops processes on ports 8000/8080/5173 that are python/java/node.
Stop-ScheduledTask -TaskName 'PlantCare Servers' -ErrorAction SilentlyContinue
Get-CimInstance Win32_Process -Filter "Name='powershell.exe'" | Where-Object { $_.CommandLine -like '*supervisor.ps1*' } |
    ForEach-Object { Stop-Process -Id $_.ProcessId -Force -ErrorAction SilentlyContinue; "Stopped supervisor PID $($_.ProcessId)" }
foreach ($port in 8000, 8080, 5173) {
    Get-NetTCPConnection -State Listen -LocalPort $port -ErrorAction SilentlyContinue | Select-Object -Unique OwningProcess | ForEach-Object {
        $p = Get-Process -Id $_.OwningProcess -ErrorAction SilentlyContinue
        if ($p -and $p.ProcessName -in 'python', 'java', 'node') { & taskkill.exe /PID $p.Id /T /F | Out-Null; "Stopped $($p.ProcessName) PID $($p.Id) on port $port" }
        elseif ($p) { "Port $port is used by $($p.ProcessName) PID $($p.Id) - not a PlantCare server, left alone" }
    }
}
