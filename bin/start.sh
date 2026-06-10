#!/bin/bash

# Script para iniciar la aplicación Spring Boot
# Uso: ./bin/start.sh

BASE_DIR="$(cd "$(dirname "$0")/.." && pwd)"
APP_DIR="$BASE_DIR"
PID_FILE="$APP_DIR/bin/app.pid"
LOG_FILE="$APP_DIR/logs/app.log"
JAR_FILE=$(ls "$APP_DIR/target"/*.jar 2>/dev/null | head -1)

# Crear directorio logs si no existe
mkdir -p "$APP_DIR/logs"

# Verificar si JAR existe
if [ ! -f "$JAR_FILE" ]; then
    echo "Error: No se encontró archivo JAR en $APP_DIR/target/"
    echo "Ejecute 'mvn clean package' primero."
    exit 1
fi

# Verificar si ya está en ejecución
if [ -f "$PID_FILE" ]; then
    OLD_PID=$(cat "$PID_FILE")
    if kill -0 "$OLD_PID" 2>/dev/null; then
        echo "La aplicación ya está en ejecución con PID: $OLD_PID"
        exit 1
    fi
fi

echo "Iniciando aplicación desde: $JAR_FILE"
echo "Log: $LOG_FILE"
echo "PID file: $PID_FILE"

# Iniciar en background
nohup java -jar "$JAR_FILE" > "$LOG_FILE" 2>&1 &
NEW_PID=$!

# Guardar PID
echo $NEW_PID > "$PID_FILE"

echo "Aplicación iniciada con PID: $NEW_PID"
echo "Ver logs: tail -f $LOG_FILE"
