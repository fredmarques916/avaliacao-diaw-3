$ErrorActionPreference = "Stop"

$RootDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$BackendDir = Join-Path $RootDir "backend\api"
$FrontendDir = Join-Path $RootDir "frontend\interface"
$EnvFile = Join-Path $BackendDir ".env"

Write-Host "============================================================" -ForegroundColor Cyan
Write-Host "  Sistema de Matriculas Universitario - DIAW (PUC Minas)" -ForegroundColor Cyan
Write-Host "============================================================" -ForegroundColor Cyan
Write-Host ""

if (-not (Test-Path $EnvFile)) {
    Write-Host "[AVISO] Arquivo backend/api/.env nao encontrado!" -ForegroundColor Yellow
    Write-Host "Copie backend/api/.env.example para backend/api/.env e configure sua MONGODB_URI." -ForegroundColor Yellow
    Write-Host ""
}

if (-not (Test-Path (Join-Path $FrontendDir "node_modules"))) {
    Write-Host "[Front-end] Instalando dependencias (npm install)..." -ForegroundColor Yellow
    Push-Location $FrontendDir
    try {
        npm install
    } finally {
        Pop-Location
    }
}

Write-Host "[1/2] Iniciando Back-end (Spring Boot na porta 8080)..." -ForegroundColor Green
$backendCmd = "Set-Location '$BackendDir'; `$Host.UI.RawUI.WindowTitle = 'Back-end - Spring Boot API (8080)'; .\mvnw.cmd spring-boot:run"
Start-Process powershell -ArgumentList "-NoExit", "-ExecutionPolicy", "Bypass", "-Command", $backendCmd | Out-Null

Write-Host "[2/2] Iniciando Front-end (React + Vite na porta 5173)..." -ForegroundColor Green
$frontendCmd = "Set-Location '$FrontendDir'; `$Host.UI.RawUI.WindowTitle = 'Front-end - React + Vite (5173)'; npm run dev"
Start-Process powershell -ArgumentList "-NoExit", "-ExecutionPolicy", "Bypass", "-Command", $frontendCmd | Out-Null

Write-Host ""
Write-Host "Aguardando a API responder em http://localhost:8080/api/health ..." -ForegroundColor Cyan

$apiReady = $false
for ($i = 0; $i -lt 45; $i++) {
    try {
        $resp = Invoke-RestMethod -Uri "http://localhost:8080/api/health" -TimeoutSec 2
        if ($resp.status -eq "UP") {
            $apiReady = $true
            break
        }
    } catch {
        Start-Sleep -Seconds 2
    }
}

if ($apiReady) {
    Write-Host "[OK] Back-end online em http://localhost:8080/api" -ForegroundColor Green
} else {
    Write-Host "[INFO] O Back-end ainda esta inicializando. Acompanhe a janela 'Back-end - Spring Boot API (8080)'." -ForegroundColor Yellow
}

Write-Host "[OK] Front-end disponivel em http://localhost:5173" -ForegroundColor Green
Write-Host ""
Write-Host "Usuarios de teste (Seed):" -ForegroundColor Cyan
Write-Host "  - Secretaria : secretaria    / secretaria123"
Write-Host "  - Aluno      : aluno.lucas   / aluno123"
Write-Host "  - Professor  : prof.claudia  / professor123"
Write-Host ""

Start-Process "http://localhost:5173"
