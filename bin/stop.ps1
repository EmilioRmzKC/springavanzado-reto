# Script para detener la aplicación Spring Boot en Windows (PowerShell)
# Uso: .\bin\stop.ps1

$BASE_DIR = Split-Path -Parent (Split-Path -Parent $MyInvocation.MyCommand.Path)
$PID_FILE = "$BASE_DIR\bin\app.pid"

# Verificar si existe el archivo PID
if (-not (Test-Path $PID_FILE)) {
    Write-Host "No se encontró archivo PID. Aplicación no está en ejecución."
    exit 1
}

$APP_PID = Get-Content $PID_FILE

# Verificar si el proceso existe
try {
    $process = Get-Process -Id $APP_PID -ErrorAction Stop
} catch {
    Write-Host "Proceso con PID $APP_PID no está en ejecución. Limpiando archivo PID..."
    Remove-Item -Path $PID_FILE -Force -ErrorAction SilentlyContinue
    exit 1
}

Write-Host "Deteniendo aplicación con PID: $APP_PID"
$process | Stop-Process -ErrorAction SilentlyContinue

# Esperar a que se termine (máximo 10 segundos)
$counter = 0
while ((Get-Process -Id $APP_PID -ErrorAction SilentlyContinue) -and $counter -lt 10) {
    Write-Host "Esperando a que termine el proceso..."
    Start-Sleep -Seconds 1
    $counter++
}

# Si aún sigue ejecutándose, forzar terminación
$process = Get-Process -Id $APP_PID -ErrorAction SilentlyContinue
if ($process) {
    Write-Host "Forzando terminación del proceso..."
    $process | Stop-Process -Force -ErrorAction SilentlyContinue
}

# Eliminar archivo PID
Remove-Item -Path $PID_FILE -Force -ErrorAction SilentlyContinue

Write-Host "Aplicación detenida."
