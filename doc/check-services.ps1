# Check Service Health Script for Mini School ERP
Write-Host "=====================================" -ForegroundColor Cyan
Write-Host "Checking Mini School ERP Service Health..." -ForegroundColor Cyan
Write-Host "=====================================" -ForegroundColor Cyan

$services = @(
    @{Name="API Gateway"; Port=8080; Path="/actuator/health"},
    @{Name="Student Service"; Port=8081; Path="/actuator/health"},
    @{Name="Course Service"; Port=8082; Path="/actuator/health"},
    @{Name="Enrollment Service"; Port=8083; Path="/actuator/health"},
    @{Name="Attendance Service"; Port=8084; Path="/actuator/health"}
)

$healthyCount = 0
$totalServices = $services.Count

foreach ($service in $services) {
    try {
        $response = Invoke-RestMethod -Uri "http://localhost:$($service.Port)$($service.Path)" -TimeoutSec 10 -ErrorAction Stop
        $status = $response.status
        if ($status -eq "UP") {
            Write-Host "[$($service.Name)] Port $($service.Port): HEALTHY" -ForegroundColor Green
            $healthyCount++
        } else {
            Write-Host "[$($service.Name)] Port $($service.Port): $status" -ForegroundColor Yellow
        }
    }
    catch {
        # Check if port is in use but service not responding
        $portInUse = Get-NetTCPConnection -LocalPort $service.Port -ErrorAction SilentlyContinue
        if ($portInUse) {
            Write-Host "[$($service.Name)] Port $($service.Port): STARTING (Port in use but not ready)" -ForegroundColor Yellow
        } else {
            Write-Host "[$($service.Name)] Port $($service.Port): DOWN" -ForegroundColor Red
        }
    }
}

Write-Host "=====================================" -ForegroundColor Cyan
Write-Host "Service Health Summary: $healthyCount/$totalServices services healthy" -ForegroundColor $(if ($healthyCount -eq $totalServices) { 'Green' } elseif ($healthyCount -gt 0) { 'Yellow' } else { 'Red' })
Write-Host "" -ForegroundColor White

if ($healthyCount -eq $totalServices) {
    Write-Host "All services are running!" -ForegroundColor Green
    Write-Host "API Gateway: http://localhost:8080" -ForegroundColor Cyan
    Write-Host "Swagger UI: http://localhost:8080/swagger-ui.html" -ForegroundColor Cyan
} elseif ($healthyCount -gt 0) {
    Write-Host "Some services are still starting. Please wait and check again." -ForegroundColor Yellow
} else {
    Write-Host "No services are responding. Try starting them with '.\start-all-services.ps1'" -ForegroundColor Red
}

Write-Host "=====================================" -ForegroundColor Cyan
