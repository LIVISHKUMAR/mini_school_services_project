# Stop All Services Script for Mini School ERP
Write-Host "=====================================" -ForegroundColor Red
Write-Host "Stopping Mini School ERP Services..." -ForegroundColor Red
Write-Host "=====================================" -ForegroundColor Red

$ports = @(8080, 8081, 8082, 8083, 8084)
$stoppedCount = 0

foreach ($port in $ports) {
    try {
        $connections = Get-NetTCPConnection -LocalPort $port -ErrorAction SilentlyContinue
        if ($connections) {
            foreach ($connection in $connections) {
                $processId = $connection.OwningProcess
                $process = Get-Process -Id $processId -ErrorAction SilentlyContinue
                if ($process) {
                    Write-Host "Stopping process on port $port (PID: $processId, $($process.ProcessName))..." -ForegroundColor Yellow
                    Stop-Process -Id $processId -Force
                    $stoppedCount++
                    Start-Sleep -Seconds 2
                }
            }
        } else {
            Write-Host "No process found on port $port" -ForegroundColor Gray
        }
    }
    catch {
        Write-Host "Error checking port $port: $_" -ForegroundColor Red
    }
}

Write-Host "=====================================" -ForegroundColor Red
Write-Host "Stopped $stoppedCount service processes." -ForegroundColor Green
Write-Host "All services should be stopped now." -ForegroundColor Green
Write-Host "=====================================" -ForegroundColor Red
