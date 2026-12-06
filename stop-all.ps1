# Stops every EShoppingZone service (anything listening on the service ports).
$ports = @(8761) + (8080..8091)
foreach ($port in $ports) {
    $conns = Get-NetTCPConnection -LocalPort $port -State Listen -ErrorAction SilentlyContinue
    foreach ($procId in ($conns.OwningProcess | Select-Object -Unique)) {
        if ($procId -gt 0) {
            Stop-Process -Id $procId -Force -ErrorAction SilentlyContinue
            Write-Host "Stopped process $procId on port $port"
        }
    }
}
Write-Host "All EShoppingZone services have been stopped."
