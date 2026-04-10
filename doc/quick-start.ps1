# =============================================
# MINI SCHOOL ERP - QUICK START (PowerShell)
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

# Function to check if command exists
function Test-Command {
    param([string]$Command)
    try {
        Get-Command $Command -ErrorAction Stop | Out-Null
        return $true
    } catch {
        return $false
    }
}

# Function to check if PostgreSQL is running
function Test-PostgreSQL {
    $postgresProcess = Get-Process postgres -ErrorAction SilentlyContinue
    return $null -ne $postgresProcess
}

# Function to check if port is available
function Test-PortAvailable {
    param([int]$Port)
    
    try {
        $connection = New-Object System.Net.Sockets.TcpClient
        $connection.Connect("localhost", $Port)
        $connection.Close()
        return $false  # Port is in use
    }
    catch {
        return $true   # Port is available
    }
}

# Main script
Write-ColorOutput "========================================" "Blue"
Write-ColorOutput "Mini School ERP - Quick Start" "Blue"
Write-ColorOutput "========================================" "Blue"

# Step 1: Check prerequisites
Write-ColorOutput "`nStep 1: Checking prerequisites..." "Yellow"

if (-not (Test-Command "java")) {
    Write-ColorOutput "Java is not installed. Please install Java 11 or higher." "Red"
    exit 1
}

$javaVersion = & java -version 2>&1 | Select-Object -First 1
if ($javaVersion -match '"(\d+)\.') {
    $majorVersion = [int]$matches[1]
    if ($majorVersion -lt 11) {
        Write-ColorOutput "Java 11 or higher is required. Current version: $majorVersion" "Red"
        exit 1
    }
}
Write-ColorOutput "  Java: $javaVersion" "Green"

if (-not (Test-Command "mvn")) {
    Write-ColorOutput "Maven is not installed. Please install Maven 3.6+" "Red"
    exit 1
}
$mvnVersion = & mvn -version 2>&1 | Select-Object -First 1
Write-ColorOutput "  Maven: $mvnVersion" "Green"

if (-not (Test-PostgreSQL)) {
    Write-ColorOutput "PostgreSQL is not running. Please start PostgreSQL first." "Red"
    Write-ColorOutput "On Windows: net start postgresql-x64-13" "Yellow"
    exit 1
}
Write-ColorOutput "  PostgreSQL is running" "Green"

# Check if required ports are available
Write-ColorOutput "Checking port availability..." "Yellow"
$ports = @(8080, 8081, 8082, 8083, 8084)
foreach ($port in $ports) {
    if (Test-PortAvailable -Port $port) {
        Write-ColorOutput "  Port $port is available" "Green"
    } else {
        Write-ColorOutput "  Port $port is already in use" "Yellow"
    }
}

# Step 2: Build project
Write-ColorOutput "`nStep 2: Building project..." "Yellow"
Write-ColorOutput "This may take a few minutes..." "Blue"

$buildResult = & mvn clean install -DskipTests
if ($LASTEXITCODE -eq 0) {
    Write-ColorOutput "  Project built successfully!" "Green"
} else {
    Write-ColorOutput "  Build failed! Please check the error messages above." "Red"
    exit 1
}

# Step 3: Create log directories
Write-ColorOutput "`nStep 3: Setting up log directories..." "Yellow"
$logDirs = @("api-gateway\logs", "student-service\logs", "course-service\logs", "enrollment-service\logs", "attendance-service\logs")
foreach ($logDir in $logDirs) {
    if (-not (Test-Path $logDir)) {
        New-Item -ItemType Directory -Path $logDir -Force | Out-Null
    }
}
Write-ColorOutput "  Log directories created" "Green"

# Step 4: Start services
Write-ColorOutput "`nStep 4: Starting services..." "Yellow"

# Function to start service in background
function Start-ServiceBG {
    param(
        [string]$ServiceDir,
        [string]$ServiceName,
        [string]$JarName
    )
    
    Write-ColorOutput "  Starting $ServiceName..." "Yellow"
    $originalLocation = Get-Location
    
    try {
        Set-Location $ServiceDir
        $process = Start-Process -FilePath "java" -ArgumentList "-jar", "target\$JarName" -PassThru -RedirectStandardOutput "logs\service.log" -RedirectStandardError "logs\error.log"
        $process.Id | Out-File "service.pid"
        Set-Location $originalLocation
        Write-ColorOutput "    $ServiceName started (PID: $($process.Id))" "Green"
    } catch {
        Set-Location $originalLocation
        Write-ColorOutput "    Failed to start $ServiceName" "Red"
    }
}

# Start services
Start-ServiceBG "api-gateway" "API Gateway" "api-gateway-1.0.0.jar"
Start-Sleep -Seconds 5

Start-ServiceBG "student-service" "Student Service" "student-service-1.0.0.jar"
Start-Sleep -Seconds 3

# Check if other services exist before starting
if (Test-Path "course-service\target\course-service-1.0.0.jar") {
    Start-ServiceBG "course-service" "Course Service" "course-service-1.0.0.jar"
    Start-Sleep -Seconds 3
}

if (Test-Path "enrollment-service\target\enrollment-service-1.0.0.jar") {
    Start-ServiceBG "enrollment-service" "Enrollment Service" "enrollment-service-1.0.0.jar"
    Start-Sleep -Seconds 3
}

if (Test-Path "attendance-service\target\attendance-service-1.0.0.jar") {
    Start-ServiceBG "attendance-service" "Attendance Service" "attendance-service-1.0.0.jar"
    Start-Sleep -Seconds 3
}

# Step 5: Verify services are running
Write-ColorOutput "`nStep 5: Verifying services..." "Yellow"
Start-Sleep -Seconds 10

Write-ColorOutput "Service Status:" "Blue"
Write-ColorOutput "==============" "Blue"

$services = @(
    @{Dir="api-gateway"; Port=8080; Name="API Gateway"},
    @{Dir="student-service"; Port=8081; Name="Student Service"}
)

if (Test-Path "course-service\target\course-service-1.0.0.jar") {
    $services += @{Dir="course-service"; Port=8082; Name="Course Service"}
}
if (Test-Path "enrollment-service\target\enrollment-service-1.0.0.jar") {
    $services += @{Dir="enrollment-service"; Port=8083; Name="Enrollment Service"}
}
if (Test-Path "attendance-service\target\attendance-service-1.0.0.jar") {
    $services += @{Dir="attendance-service"; Port=8084; Name="Attendance Service"}
}

$allRunning = $true
foreach ($service in $services) {
    if (-not (Test-PortAvailable -Port $service.Port)) {
        Write-ColorOutput "  $($service.Name): RUNNING (http://localhost:$($service.Port))" "Green"
    } else {
        Write-ColorOutput "  $($service.Name): FAILED (Port: $($service.Port))" "Red"
        $allRunning = $false
    }
}

# Step 6: Display success message
Write-ColorOutput "`n========================================" "Green"
Write-ColorOutput "Quick Start Complete!" "Green"
Write-ColorOutput "========================================" "Green"

if ($allRunning) {
    Write-ColorOutput "All services are running successfully!" "Blue"
} else {
    Write-ColorOutput "Some services may have failed to start. Check the logs." "Yellow"
}

Write-ColorOutput "`nService URLs:" "Blue"
Write-Host "  API Gateway:       http://localhost:8080"
Write-Host "  Student Service:   http://localhost:8081/swagger-ui.html"
if (Test-Path "course-service\target\course-service-1.0.0.jar") {
    Write-Host "  Course Service:    http://localhost:8082/swagger-ui.html"
}
if (Test-Path "enrollment-service\target\enrollment-service-1.0.0.jar") {
    Write-Host "  Enrollment Service: http://localhost:8083/swagger-ui.html"
}
if (Test-Path "attendance-service\target\attendance-service-1.0.0.jar") {
    Write-Host "  Attendance Service: http://localhost:8084/swagger-ui.html"
}

Write-ColorOutput "`nUseful Commands:" "Blue"
Write-Host "  Check status:       .\run-all-services.ps1 status"
Write-Host "  Stop services:     .\run-all-services.ps1 stop"
Write-Host "  View logs:         .\run-all-services.ps1 logs <service>"
Write-Host "  Restart services:  .\run-all-services.ps1 restart"
Write-Host "  Individual service: .\run-service.ps1 <start|stop|restart> <service>"

Write-ColorOutput "`nAPI Examples:" "Blue"
Write-Host "  Get all students:  curl http://localhost:8080/api/students"
Write-Host "  Health check:      curl http://localhost:8080/actuator/health"

Write-ColorOutput "`nHappy Coding!" "Green"
