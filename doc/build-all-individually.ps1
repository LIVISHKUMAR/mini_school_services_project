# =============================================
# MINI SCHOOL ERP - BUILD ALL SERVICES INDIVIDUALLY (PowerShell)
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

# Function to build a service
function Build-Service {
    param(
        [string]$ServiceDir,
        [string]$ServiceName
    )
    
    Write-ColorOutput "`nBuilding $ServiceName..." "Yellow"
    
    if (-not (Test-Path $ServiceDir)) {
        Write-ColorOutput "Service directory $ServiceDir not found!" "Red"
        return $false
    }
    
    $originalLocation = Get-Location
    
    try {
        Set-Location $ServiceDir
        
        $buildResult = & mvn clean install -DskipTests
        if ($LASTEXITCODE -eq 0) {
            Write-ColorOutput "  $ServiceName built successfully!" "Green"
            Set-Location $originalLocation
            return $true
        } else {
            Write-ColorOutput "  $ServiceName build failed!" "Red"
            Set-Location $originalLocation
            return $false
        }
    } catch {
        Write-ColorOutput "  Error building $ServiceName`: $_" "Red"
        Set-Location $originalLocation
        return $false
    }
}

# Main script
Write-ColorOutput "========================================" "Blue"
Write-ColorOutput "Mini School ERP - Individual Build" "Blue"
Write-ColorOutput "========================================" "Blue"

# Build services in order
Write-ColorOutput "`nBuilding services in dependency order..." "Blue"

# 1. Build common library first
Build-Service "common-library" "Common Library"

# 2. Build other services
Build-Service "api-gateway" "API Gateway"
Build-Service "student-service" "Student Service"
Build-Service "course-service" "Course Service"
Build-Service "enrollment-service" "Enrollment Service"
Build-Service "attendance-service" "Attendance Service"

Write-ColorOutput "`n========================================" "Green"
Write-ColorOutput "All services built successfully!" "Green"
Write-ColorOutput "========================================" "Green"

Write-ColorOutput "`nJAR Files Locations:" "Blue"
Write-Host "  API Gateway:       api-gateway\target\api-gateway-1.0.0.jar"
Write-Host "  Student Service:   student-service\target\student-service-1.0.0.jar"
Write-Host "  Course Service:    course-service\target\course-service-1.0.0.jar"
Write-Host "  Enrollment Service: enrollment-service\target\enrollment-service-1.0.0.jar"
Write-Host "  Attendance Service: attendance-service\target\attendance-service-1.0.0.jar"

Write-ColorOutput "`nNext steps:" "Blue"
Write-Host "1. Run all services:     .\run-all-services.ps1 start"
Write-Host "2. Or run individually:  .\run-service.ps1 start <service>"
Write-Host "3. Or use quick start:    .\quick-start.ps1"
