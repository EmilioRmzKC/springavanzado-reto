#!/bin/bash

# Script para detener la aplicación Spring Boot
# Uso: ./bin/stop.sh

BASE_DIR="$(cd "$(dirname "$0")/.." && pwd)"
PID_FILE="$BASE_DIR/bin/app.pid"

# Verificar si existe el archivo PID
if [ ! -f "$PID_FILE" ]; then
    echo "No se encontró archivo PID. Aplicación no está en ejecución."
    exit 1
fi

PID=$(cat "$PID_FILE")

# Verificar si el proceso existe
if ! kill -0 "$PID" 2>/dev/null; then
    echo "Proceso con PID $PID no está en ejecución. Limpiando archivo PID..."
    rm -f "$PID_FILE"
    exit 1
fi

echo "Deteniendo aplicación con PID: $PID"
kill "$PID"

# Esperar a que se termine (máximo 10 segundos)
COUNTER=0
while kill -0 "$PID" 2>/dev/null && [ $COUNTER -lt 10 ]; do
    echo "Esperando a que termine el proceso..."
    sleep 1
    COUNTER=$((COUNTER + 1))
done

# Si aún sigue ejecutándose, forzar terminación
if kill -0 "$PID" 2>/dev/null; then
    echo "Forzando terminación del proceso..."
    kill -9 "$PID"
fi

# Eliminar archivo PID
rm -f "$PID_FILE"

echo "Aplicación detenida."
