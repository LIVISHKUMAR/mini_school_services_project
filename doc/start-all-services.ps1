# Start All Services Script for Mini School ERP
Write-Host "=====================================" -ForegroundColor Cyan
Write-Host "Starting Mini School ERP Services..." -ForegroundColor Green
Write-Host "=====================================" -ForegroundColor Cyan

$services = @(
    @{Name="API Gateway"; Path="api-gateway"; Port=8080},
    @{Name="Student Service"; Path="student-service"; Port=8081},
    @{Name="Course Service"; Path="course-service"; Port=8082},
    @{Name="Enrollment Service"; Path="enrollment-service"; Port=8083},
    @{Name="Attendance Service"; Path="attendance-service"; Port=8084}
)

foreach ($service in $services) {
    Write-Host "Starting $($service.Name) on port $($service.Port)..." -ForegroundColor Yellow
    
    # Check if port is already in use
    $portInUse = Get-NetTCPConnection -LocalPort $service.Port -ErrorAction SilentlyContinue
    if ($portInUse) {
        Write-Host "Port $($service.Port) is already in use. Skipping $($service.Name)." -ForegroundColor Red
        continue
    }
    
    # Start the service in a new window
    Start-Process cmd -ArgumentList "/k", "cd /d `"$($service.Path)`" && mvn spring-boot:run" -WorkingDirectory $PSScriptRoot
    Start-Sleep -Seconds 15  # Give each service time to start
}

Write-Host "=====================================" -ForegroundColor Cyan
Write-Host "All services started!" -ForegroundColor Green
Write-Host "Please wait 2-3 minutes for full initialization." -ForegroundColor Yellow
Write-Host "" -ForegroundColor White
Write-Host "API Gateway: http://localhost:8080" -ForegroundColor Cyan
Write-Host "Swagger UI: http://localhost:8080/swagger-ui.html" -ForegroundColor Cyan
Write-Host "=====================================" -ForegroundColor Cyan
Write-Host "Run '.\check-services.ps1' to verify all services are running." -ForegroundColor White
