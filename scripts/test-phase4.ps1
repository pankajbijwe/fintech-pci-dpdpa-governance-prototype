$ErrorActionPreference = 'Stop'
$base = 'http://' + 'localhost:8184'
Write-Host 'Health:'
Invoke-RestMethod -Uri "$base/api/health" | Format-List
Write-Host 'Metrics:'
Invoke-RestMethod -Uri "$base/api/metrics" | Format-List
Write-Host 'Evidence:'
Invoke-RestMethod -Uri "$base/api/evidence" | Format-Table
Write-Host 'Recent events:'
Invoke-RestMethod -Uri "$base/api/events?limit=10" | Format-Table
Write-Host 'Dashboard address:' ($base + '/')