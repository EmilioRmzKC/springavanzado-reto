# Script para iniciar la aplicación Spring Boot en Windows (PowerShell)
# Uso: .\bin\start.ps1

$BASE_DIR = Split-Path -Parent (Split-Path -Parent $MyInvocation.MyCommand.Path)
$PID_FILE = "$BASE_DIR\bin\app.pid"
$LOG_DIR = "$BASE_DIR\logs"
$STDOUT_FILE = "$LOG_DIR\app.stdout.log"
$STDERR_FILE = "$LOG_DIR\app.stderr.log"
$JAR_FILE = Get-ChildItem "$BASE_DIR\target\*.jar" | Select-Object -First 1

# Crear directorio logs si no existe
New-Item -ItemType Directory -Force -Path "$LOG_DIR" | Out-Null

# Verificar si JAR existe
if (-not $JAR_FILE) {
    Write-Host "Error: No se encontró archivo JAR en $BASE_DIR\target\"
    Write-Host "Ejecute 'mvn clean package' primero."
    exit 1
}

# Verificar si ya está en ejecución
if (Test-Path $PID_FILE) {
    $OLD_PID = Get-Content $PID_FILE
    try {
        $process = Get-Process -Id $OLD_PID -ErrorAction Stop
        Write-Host "La aplicación ya está en ejecución con PID: $OLD_PID"
        exit 1
    } catch {
        # Proceso no existe, continuar
    }
}

Write-Host "Iniciando aplicación desde: $($JAR_FILE.FullName)"
Write-Host "Log stdout: $STDOUT_FILE"
Write-Host "Log stderr: $STDERR_FILE"
Write-Host "PID file: $PID_FILE"

# Iniciar en background
$process = Start-Process -FilePath "java" -ArgumentList "-jar", $JAR_FILE.FullName -RedirectStandardOutput $STDOUT_FILE -RedirectStandardError $STDERR_FILE -PassThru -WindowStyle Hidden

# Guardar PID
$process.Id | Out-File -FilePath $PID_FILE -NoNewline

Write-Host "Aplicación iniciada con PID: $($process.Id)"
Write-Host "Ver logs: Get-Content -Wait $STDOUT_FILE"
