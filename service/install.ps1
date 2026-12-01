# Registers (or re-points) the "PlantCare Servers" Windows Task Scheduler task to THIS project folder and starts it.
# - Trigger 1: at logon of the current user  -> servers start automatically after Windows login
# - Trigger 2: every 5 minutes (watchdog)    -> restarts the supervisor if it ever dies (no duplicates)
# - Runs as the current user (no admin needed), no time limit, keeps running on battery
# Usage:  powershell -ExecutionPolicy Bypass -File service\install.ps1
$ErrorActionPreference = 'Stop'
$TaskName = 'PlantCare Servers'
$Root = Split-Path -Parent $PSScriptRoot
$Sup = Join-Path $PSScriptRoot 'supervisor.ps1'
$User = "$env:USERDOMAIN\$env:USERNAME"

$action = New-ScheduledTaskAction -Execute 'powershell.exe' `
    -Argument "-NoProfile -NonInteractive -WindowStyle Hidden -ExecutionPolicy Bypass -File `"$Sup`"" -WorkingDirectory $Root
$trigger = New-ScheduledTaskTrigger -AtLogOn -User $User
$trigger.Delay = 'PT15S'
# Task Scheduler's "restart on failure" only covers a task that fails to START, so this repeating trigger
# is what brings the supervisor back if it dies. While it runs, repeats are ignored (IgnoreNew + mutex).
$watchdog = New-ScheduledTaskTrigger -Once -At (Get-Date).AddMinutes(1) -RepetitionInterval (New-TimeSpan -Minutes 5)
$settings = New-ScheduledTaskSettingsSet -AllowStartIfOnBatteries -DontStopIfGoingOnBatteries -StartWhenAvailable `
    -ExecutionTimeLimit ([TimeSpan]::Zero) -MultipleInstances IgnoreNew
$principal = New-ScheduledTaskPrincipal -UserId $User -LogonType Interactive -RunLevel Limited

Register-ScheduledTask -TaskName $TaskName -Action $action -Trigger @($trigger, $watchdog) -Settings $settings -Principal $principal `
    -Description "Keeps the PlantCare AI API (8000), Java backend (8080) and React frontend (5173) running. Logs: $Root\logs" -Force | Out-Null
Write-Host "Registered scheduled task '$TaskName' for $Root (runs at logon of $User + 5-minute watchdog)."
Start-ScheduledTask -TaskName $TaskName
Write-Host "Started. Servers come up within ~1 minute (AI models take longest). Check: service\status.ps1"
