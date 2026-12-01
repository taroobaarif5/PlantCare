# OPTIONAL - run once, as Administrator, so your phone can reach PlantCare on this PC.
# Adds two inbound Windows Firewall rules, limited to PRIVATE networks (your home Wi-Fi), for:
#   TCP 8080 - PlantCare Java backend (scans, login, history)
#   TCP 8081 - Expo dev server (only needed while testing with Expo Go)
# Undo with:  Remove-NetFirewallRule -DisplayName 'PlantCare backend (8080)','PlantCare Expo dev server (8081)'
#Requires -RunAsAdministrator
foreach ($r in @(@('PlantCare backend (8080)', 8080), @('PlantCare Expo dev server (8081)', 8081))) {
    if (Get-NetFirewallRule -DisplayName $r[0] -ErrorAction SilentlyContinue) { "Rule '$($r[0])' already exists"; continue }
    New-NetFirewallRule -DisplayName $r[0] -Direction Inbound -Action Allow -Protocol TCP -LocalPort $r[1] -Profile Private | Out-Null
    "Added rule '$($r[0])' (Private networks only)"
}
