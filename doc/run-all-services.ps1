# =============================================
# MINI SCHOOL ERP - RUN ALL SERVICES (PowerShell)
# =============================================

# Colors for output
$Colors = @{
    Red = "Red"
    Green = "Green"
    Yellow = "Yellow"
    Blue = "Blue"
    White = "White"
}

function Write-ColorOutput {
    param(
        [string]$Message,
        [string]$Color = "White"
    )
    Write-Host $Message -ForegroundColor $Colors[$Color]
}

# Service configurations
$Services = @{
    "gateway" = @{
        Dir = "api-gateway"
        Port = 8080
        Jar = "api-gateway-1.0.0.jar"
        Name = "API Gateway"
    }
    "student" = @{
        Dir = "student-service"
        Port = 8081
        Jar = "student-service-1.0.0.jar"
        Name = "Student Service"
    }
    "course" = @{
        Dir = "course-service"
        Port = 8082
        Jar = "course-service-1.0.0.jar"
        Name = "Course Service"
    }
    "enrollment" = @{
        Dir = "enrollment-service"
        Port = 8083
        Jar = "enrollment-service-1.0.0.jar"
        Name = "Enrollment Service"
    }
    "attendance" = @{
        Dir = "attendance-service"
        Port = 8084
        Jar = "attendance-service-1.0.0.jar"
        Name = "Attendance Service"
    }
}

# Function to check if port is in use
function Test-PortInUse {
    param([int]$Port)
    
    try {
        $connection = New-Object System.Net.Sockets.TcpClient
        $connection.Connect("localhost", $Port)
        $connection.Close()
        return $true
    }
    catch {
        return $false
    }
}

# Function to wait for service to start
function Wait-ForService {
    param(
        [int]$Port,
        [string]$ServiceName,
        [int]$MaxAttempts = 30
    )
    
    Write-ColorOutput "Waiting for $ServiceName to start on port $Port..." "Yellow"
    
    for ($attempt = 1; $attempt -le $MaxAttempts; $attempt++) {
        if (Test-PortInUse -Port $Port) {
            Write-ColorOutput "  $ServiceName started successfully!" "Green"
            return $true
        }
        Write-ColorOutput "  Attempt $attempt/$MaxAttempts..." "Yellow"
        Start-Sleep -Seconds 2
    }
    
    Write-ColorOutput "  $ServiceName failed to start within timeout period" "Red"
    return $false
}

# Function to start a service
function Start-ServiceInstance {
    param([string]$ServiceKey)
    
    $service = $Services[$ServiceKey]
    if (-not $service) {
        Write-ColorOutput "Unknown service: $ServiceKey" "Red"
        Write-ColorOutput "Available services: $($Services.Keys)" "Yellow"
        return $false
    }
    
    Write-ColorOutput "`nStarting $($service.Name)..." "Blue"
    
    # Check if service directory exists
    if (-not (Test-Path $service.Dir)) {
        Write-ColorOutput "Service directory $($service.Dir) not found!" "Red"
        return $false
    }
    
    # Check if JAR file exists
    $jarPath = "$($service.Dir)\target\$($service.Jar)"
    if (-not (Test-Path $jarPath)) {
        Write-ColorOutput "JAR file not found: $jarPath" "Red"
        Write-ColorOutput "Please build the service first: cd $($service.Dir) && mvn clean package -DskipTests" "Yellow"
        return $false
    }
    
    # Check if port is already in use
    if (Test-PortInUse -Port $service.Port) {
        Write-ColorOutput "Port $($service.Port) is already in use. Skipping $($service.Name)." "Yellow"
        return $true
    }
    
    # Create log directory
    $logDir = "$($service.Dir)\logs"
    if (-not (Test-Path $logDir)) {
        New-Item -ItemType Directory -Path $logDir -Force | Out-Null
    }
    
    # Start the service
    $originalLocation = Get-Location
    Set-Location $service.Dir
    
    $javaPath = "C:\Users\Admin\Downloads\Programs\jdk-17\jdk-17.0.13+11\bin\java.exe"
    if (-not (Test-Path $javaPath)) {
        Write-ColorOutput "  Java not found at $javaPath. Please update the path in the script." "Red"
        return $false
    }
    
    $process = Start-Process -FilePath $javaPath -ArgumentList "-jar", "target\$($service.Jar)" -PassThru -RedirectStandardOutput "$logDir\service.log" -RedirectStandardError "$logDir\error.log"
    
    $process.Id | Out-File "service.pid"
    Set-Location $originalLocation
    
    Write-ColorOutput "  $($service.Name) started with PID: $($process.Id)" "Green"
    
    # Wait for service to start
    if (Wait-ForService -Port $service.Port -ServiceName $service.Name) {
        return $true
    } else {
        Write-ColorOutput "  Failed to start $($service.Name)" "Red"
        return $false
    }
}

# Function to stop all services
function Stop-AllServices {
    Write-ColorOutput "`nStopping all services..." "Yellow"
    
    foreach ($serviceKey in $Services.Keys) {
        $service = $Services[$serviceKey]
        $pidFile = "$($service.Dir)\service.pid"
        
        if (Test-Path $pidFile) {
            $pid = Get-Content $pidFile
            $process = Get-Process -Id $pid -ErrorAction SilentlyContinue
            
            if ($process) {
                Write-ColorOutput "  Stopping $($service.Name) (PID: $pid)..." "Yellow"
                Stop-Process -Id $pid -Force
                Remove-Item $pidFile -Force
            } else {
                Write-ColorOutput "  Process $pid not found for $($service.Name)" "Yellow"
                Remove-Item $pidFile -Force
            }
        }
    }
    
    # Also stop any remaining Java processes
    $javaProcesses = Get-Process | Where-Object {$_.ProcessName -eq "java"}
    if ($javaProcesses) {
        Write-ColorOutput "  Stopping remaining Java processes..." "Yellow"
        $javaProcesses | Stop-Process -Force
    }
    
    Write-ColorOutput "All services stopped!" "Green"
}

# Function to show service status
function Show-ServiceStatus {
    Write-ColorOutput "`nService Status:" "Blue"
    Write-ColorOutput "================" "Blue"
    
    foreach ($serviceKey in $Services.Keys) {
        $service = $Services[$serviceKey]
        
        if (Test-PortInUse -Port $service.Port) {
            Write-ColorOutput "  $($service.Name): RUNNING (Port: $($service.Port))" "Green"
        } else {
            Write-ColorOutput "  $($service.Name): STOPPED (Port: $($service.Port))" "Red"
        }
    }
}

# Function to show logs
function Show-ServiceLogs {
    param([string]$ServiceKey)
    
    if (-not $ServiceKey) {
        Write-ColorOutput "`nAvailable services:" "Blue"
        foreach ($key in $Services.Keys) {
            Write-Host "  $key"
        }
        Write-ColorOutput "`nUsage: .\run-all-services.ps1 logs <service-name>" "Yellow"
        return
    }
    
    $service = $Services[$ServiceKey]
    if (-not $service) {
        Write-ColorOutput "Unknown service: $ServiceKey" "Red"
        return
    }
    
    $logFile = "$($service.Dir)\logs\service.log"
    if (Test-Path $logFile) {
        Write-ColorOutput "`nShowing logs for $($service.Name):" "Blue"
        Write-ColorOutput "Press Ctrl+C to exit" "Yellow"
        Get-Content $logFile -Wait -Tail 20
    } else {
        Write-ColorOutput "Log file not found for $($service.Name)" "Red"
    }
}

# Main script logic
$command = if ($args.Count -gt 0) { $args[0] } else { "start" }

switch ($command) {
    "start" {
        Write-ColorOutput "Starting all services..." "Blue"
        
        # Start services in order
        Start-ServiceInstance "gateway"
        Start-ServiceInstance "student"
        Start-ServiceInstance "course"
        Start-ServiceInstance "enrollment"
        Start-ServiceInstance "attendance"
        
        Write-ColorOutput "`n========================================" "Green"
        Write-ColorOutput "All services started successfully!" "Green"
        Write-ColorOutput "========================================" "Green"
        Write-ColorOutput "Service URLs:" "Blue"
        Write-Host "  API Gateway:       http://localhost:8080"
        Write-Host "  Student Service:   http://localhost:8081/swagger-ui.html"
        Write-Host "  Course Service:    http://localhost:8082/swagger-ui.html"
        Write-Host "  Enrollment Service: http://localhost:8083/swagger-ui.html"
        Write-Host "  Attendance Service: http://localhost:8084/swagger-ui.html"
        Write-ColorOutput "`nCommands:" "Blue"
        Write-Host "  .\run-all-services.ps1 status    - Show service status"
        Write-Host "  .\run-all-services.ps1 logs      - Show logs for a service"
        Write-Host "  .\run-all-services.ps1 stop     - Stop all services"
    }
    
    "stop" {
        Stop-AllServices
    }
    
    "restart" {
        Stop-AllServices
        Start-Sleep -Seconds 3
        Write-ColorOutput "Restarting all services..." "Blue"
        & $MyInvocation.MyCommand.Path "start"
    }
    
    "status" {
        Show-ServiceStatus
    }
    
    "logs" {
        $serviceName = if ($args.Count -gt 1) { $args[1] } else { "" }
        Show-ServiceLogs -ServiceKey $serviceName
    }
    
    "help" {
        Write-ColorOutput "Mini School ERP - Service Runner" "Blue"
        Write-ColorOutput "================================" "Blue"
        Write-Host "Usage: .\run-all-services.ps1 [command] [options]"
        Write-Host ""
        Write-Host "Commands:"
        Write-Host "  start           Start all services (default)"
        Write-Host "  stop            Stop all services"
        Write-Host "  restart         Restart all services"
        Write-Host "  status          Show service status"
        Write-Host "  logs <service>  Show logs for specific service"
        Write-Host "  help            Show this help message"
        Write-Host ""
        Write-Host "Examples:"
        Write-Host "  .\run-all-services.ps1 start"
        Write-Host "  .\run-all-services.ps1 status"
        Write-Host "  .\run-all-services.ps1 logs student"
        Write-Host "  .\run-all-services.ps1 stop"
    }
    
    default {
        Write-ColorOutput "Unknown command: $command" "Red"
        Write-ColorOutput "Use '.\run-all-services.ps1 help' for available commands" "Yellow"
        exit 1
    }
}
