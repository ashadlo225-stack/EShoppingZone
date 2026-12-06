<#
.SYNOPSIS
  Starts every EShoppingZone service on this machine.

.DESCRIPTION
  Reads settings from .env (copy .env.example first), checks that MySQL and RabbitMQ are reachable,
  starts the services in dependency order and prints a status table.

.PARAMETER Build
  Build the jars first (mvnw package, tests skipped). Needed on the first run or after code changes.

.EXAMPLE
  .\start-all.ps1 -Build
#>
param([switch]$Build)

$ErrorActionPreference = 'Stop'
$root = $PSScriptRoot
Set-Location $root

# ---- settings ---------------------------------------------------------------
$envFile = Join-Path $root '.env'
if (-not (Test-Path $envFile)) {
    Write-Host "Missing .env. Run:  Copy-Item .env.example .env   then edit the values." -ForegroundColor Red
    exit 1
}
Get-Content $envFile | ForEach-Object {
    $line = $_.Trim()
    if ($line -and -not $line.StartsWith('#') -and $line.Contains('=')) {
        $k, $v = $line.Split('=', 2)
        [Environment]::SetEnvironmentVariable($k.Trim(), $v.Trim(), 'Process')
    }
}

# ---- java -------------------------------------------------------------------
$java = if ($env:JAVA_HOME -and (Test-Path "$env:JAVA_HOME\bin\java.exe")) { "$env:JAVA_HOME\bin\java.exe" } else { 'java' }
$javaOk = [bool](Get-Command $java -ErrorAction SilentlyContinue)
if (-not $javaOk) { Write-Host "Java 17 not found. Install JDK 17 or set JAVA_HOME." -ForegroundColor Red; exit 1 }

# ---- helpers ----------------------------------------------------------------
function Test-Port([int]$port) {
    $c = New-Object System.Net.Sockets.TcpClient
    try { $c.Connect('127.0.0.1', $port); return $true } catch { return $false } finally { $c.Close() }
}
function Wait-Port([int]$port, [int]$seconds) {
    $sw = [Diagnostics.Stopwatch]::StartNew()
    while ($sw.Elapsed.TotalSeconds -lt $seconds) {
        if (Test-Port $port) { return $true }
        Start-Sleep -Seconds 2
    }
    return $false
}

# ---- prerequisites ----------------------------------------------------------
$dbPort = if ($env:DB_PORT) { [int]$env:DB_PORT } else { 3306 }
$mqPort = if ($env:RABBITMQ_PORT) { [int]$env:RABBITMQ_PORT } else { 5672 }
$missing = $false
if (-not (Test-Port $dbPort)) { Write-Host "MySQL is not reachable on port $dbPort. Start MySQL first." -ForegroundColor Red; $missing = $true }
if (-not (Test-Port $mqPort)) { Write-Host "RabbitMQ is not reachable on port $mqPort. Start RabbitMQ first." -ForegroundColor Red; $missing = $true }
if ($missing) { exit 1 }

# ---- build ------------------------------------------------------------------
if ($Build) {
    Write-Host "Building all modules (tests skipped)..." -ForegroundColor Cyan
    & "$root\mvnw.cmd" -q -DskipTests package
    if ($LASTEXITCODE -ne 0) { Write-Host "Build failed." -ForegroundColor Red; exit 1 }
}

# ---- services (start order matters: order-service declares the RabbitMQ queues wallet-service listens on)
$services = @(
    @{ Name = 'discovery-server';    Port = 8761; Wait = 60 },
    @{ Name = 'profile-service';     Port = 8081; Wait = 0 },
    @{ Name = 'product-service';     Port = 8082; Wait = 0 },
    @{ Name = 'cart-service';        Port = 8083; Wait = 0 },
    @{ Name = 'order-service';       Port = 8084; Wait = 90 },
    @{ Name = 'wallet-service';      Port = 8085; Wait = 0 },
    @{ Name = 'notification-service';Port = 8086; Wait = 0 },
    @{ Name = 'review-service';      Port = 8087; Wait = 0 },
    @{ Name = 'coupon-service';      Port = 8088; Wait = 0 },
    @{ Name = 'support-service';     Port = 8089; Wait = 0 },
    @{ Name = 'wishlist-service';    Port = 8091; Wait = 0 },
    @{ Name = 'api-gateway';         Port = 8090; Wait = 0; Public = $true },
    @{ Name = 'website-controller';  Port = 8080; Wait = 0; Public = $true }
)

New-Item -ItemType Directory -Force "$root\logs" | Out-Null
New-Item -ItemType Directory -Force "$root\scratch" | Out-Null   # used by the scripts in scripts\verify

foreach ($s in $services) {
    $jar = "$root\$($s.Name)\target\$($s.Name)-1.0.0.jar"
    if (-not (Test-Path $jar)) { Write-Host "$($s.Name): jar not found. Run  .\start-all.ps1 -Build" -ForegroundColor Red; exit 1 }
    if (Test-Port $s.Port) { Write-Host "$($s.Name): port $($s.Port) already in use, skipping." -ForegroundColor Yellow; continue }

    # Only the website and the API gateway listen on the network; everything else is loopback-only.
    # Eureka must then advertise 127.0.0.1 or the gateway would route to an address the service does not listen on.
    if ($s.Public) {
        $env:SERVER_ADDRESS = $null; $env:EUREKA_INSTANCE_IPADDRESS = $null
    } else {
        $env:SERVER_ADDRESS = '127.0.0.1'; $env:EUREKA_INSTANCE_IPADDRESS = '127.0.0.1'
    }

    Write-Host ("Starting {0,-22} on {1}" -f $s.Name, $s.Port) -ForegroundColor White
    Start-Process -FilePath $java -ArgumentList '-Xmx256m', '-jar', $jar -WorkingDirectory $root `
        -RedirectStandardOutput "$root\logs\$($s.Name).out.log" -RedirectStandardError "$root\logs\$($s.Name).err.log" -WindowStyle Hidden
    if ($s.Wait -gt 0) {
        if (-not (Wait-Port $s.Port $s.Wait)) { Write-Host "$($s.Name) did not come up; see logs\$($s.Name).err.log" -ForegroundColor Red; exit 1 }
    } else {
        Start-Sleep -Seconds 2
    }
}

Write-Host "`nWaiting for the remaining services (up to 2 minutes)..." -ForegroundColor Yellow
$deadline = (Get-Date).AddSeconds(120)
do {
    $down = $services | Where-Object { -not (Test-Port $_.Port) }
    if (-not $down) { break }
    Start-Sleep -Seconds 3
} while ((Get-Date) -lt $deadline)

Write-Host "`n=== Status ===" -ForegroundColor Cyan
foreach ($s in $services) {
    if (Test-Port $s.Port) { Write-Host ("{0,-22} {1}  UP" -f $s.Name, $s.Port) -ForegroundColor Green }
    else { Write-Host ("{0,-22} {1}  DOWN (see logs\{2}.err.log)" -f $s.Name, $s.Port, $s.Name) -ForegroundColor Red }
}

Write-Host @"

Website      http://localhost:8080
API gateway  http://localhost:8090      Eureka  http://localhost:8761
Swagger      http://localhost:808x/swagger-ui.html   (per service)

Demo logins (see README)
  customer  customer1@example.com    / password123
  merchant  merchant@example.com     / merchant123
  delivery  delivery@example.com     / delivery123
  admin     admin@eshoppingzone.com  / admin123
"@ -ForegroundColor Cyan
