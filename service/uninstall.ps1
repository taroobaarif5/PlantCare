# Stops PlantCare servers and removes the "PlantCare Servers" scheduled task (project files, logs and the
# SQLite database are not touched).
& (Join-Path $PSScriptRoot 'stop.ps1')
Unregister-ScheduledTask -TaskName 'PlantCare Servers' -Confirm:$false -ErrorAction SilentlyContinue
"Scheduled task removed. Servers will no longer start at login."
