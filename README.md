# Spring Avanzado Reto - Facturación v1 y v2 Asíncrono

Proyecto Spring Boot con generación de facturas en versión síncrona (v1) y asíncrona (v2), autenticación JWT, y tests unitarios completos.

## Características

- **API v1 (Síncrona)**: Generación de facturas sincrónica con respuesta inmediata.
- **API v2 (Asíncrona)**: Generación de facturas asíncrona con estado PENDIENTE/COMPLETADA.
- **Autenticación JWT**: Protección de endpoints con tokens JWT.
- **Tests Unitarios**: Cobertura completa con JUnit 5, Mockito y Awaitility.
- **Scripts de inicio/parada**: `start.sh` y `stop.sh` para gestión de procesos.

## Requisitos

- Java 17+
- Maven 3.8+
- (Opcional) Git Bash o WSL para ejecutar scripts .sh en Windows

## Build

```bash
mvn clean package
```

Esto generará el archivo JAR en `target/springavanzado-reto-1.0.0.jar`.

## Ejecución

### Opción 1: Scripts (Linux/macOS/WSL/Git Bash)

```bash
./bin/start.sh
tail -f logs/app.log
./bin/stop.sh
```

### Opción 2: PowerShell (Windows)

```powershell
.\bin\start.ps1
Get-Content -Wait logs/app.log
.\bin\stop.ps1
```

### Opción 3: Directamente con Java

```bash
java -jar target/springavanzado-reto-1.0.0.jar
```

La aplicación estará disponible en `http://localhost:8080`.

## Tests

```bash
mvn test
```

## Endpoints

### Autenticación (Pública)

```bash
curl -s -X POST http://localhost:8080/autenticar \
  -H "Content-Type: application/json" \
  -d '{"username":"developer","password":"12345"}'
```

**Respuesta:**
```json
{
  "token": "Bearer eyJhbGciOiJIUzUxMiJ9..."
}
```

### API v1 - Generación Síncrona

```bash
TOKEN="Bearer <tu_token_jwt>"

curl -i -X POST http://localhost:8080/v1/factura \
  -H "Authorization: $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"cliente":"Cliente A","monto":100.0,"concepto":"Servicio"}'
```

**Respuesta (201 Created):**
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "cliente": "Cliente A",
  "monto": 100.0,
  "concepto": "Servicio",
  "fechaGeneracion": "2024-01-15T10:30:00",
  "estado": "COMPLETADA"
}
```

### API v2 - Generación Asíncrona

#### 1. Crear factura (devuelve ID)

```bash
TOKEN="Bearer <tu_token_jwt>"

curl -i -X POST http://localhost:8080/v2/factura \
  -H "Authorization: $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"cliente":"Cliente B","monto":200.0,"concepto":"Consultoría"}'
```

**Respuesta (202 Accepted):**
```
HTTP/1.1 202 Accepted
Location: /v2/factura/550e8400-e29b-41d4-a716-446655440001
X-Request-Id: 550e8400-e29b-41d4-a716-446655440001

{
  "id": "550e8400-e29b-41d4-a716-446655440001"
}
```

#### 2. Consultar estado (Pendiente)

```bash
TOKEN="Bearer <tu_token_jwt>"
FACTURA_ID="550e8400-e29b-41d4-a716-446655440001"

curl -i http://localhost:8080/v2/factura/$FACTURA_ID \
  -H "Authorization: $TOKEN"
```

**Respuesta (204 No Content)** si está PENDIENTE.

#### 3. Consultar resultado (Completada)

```bash
# Esperar unos segundos y repetir...
curl -i http://localhost:8080/v2/factura/$FACTURA_ID \
  -H "Authorization: $TOKEN"
```

**Respuesta (200 OK):**
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440001",
  "cliente": "Cliente B",
  "monto": 200.0,
  "concepto": "Consultoría",
  "fechaGeneracion": "2024-01-15T10:30:15",
  "estado": "COMPLETADA"
}
```

### Health Check (Pública)

```bash
curl http://localhost:8080/actuator/health
```

## Códigos de Estado HTTP

| Endpoint | Método | Estado | Descripción |
|----------|--------|--------|-------------|
| `/autenticar` | POST | 200, 401 | Genera token JWT |
| `/actuator/health` | GET | 200 | Health check |
| `/v1/factura` | POST | 201, 400, 401 | Crea factura síncrona |
| `/v2/factura` | POST | 202, 400, 401 | Crea factura asíncrona |
| `/v2/factura/{id}` | GET | 200, 204, 404, 401 | Obtiene estado/resultado |

## Seguridad

- Endpoints `/autenticar` y `/actuator/health` son **públicos** (sin autenticación).
- Endpoints `/v1/**` y `/v2/**` requieren token JWT válido en header `Authorization: Bearer <token>`.
- Credenciales por defecto: `developer` / `12345` (cambiar en producción).
- Secreto JWT: configurar variable de entorno `JWT_SECRET` (mínimo 32 caracteres).

## Configuración

Ver `src/main/resources/application.yml`:

```yaml
jwt:
  secret: ${JWT_SECRET:my-super-secret-key-that-is-at-least-32-characters-long}
  expiration: ${JWT_EXPIRATION:86400000}  # 24 horas en ms
```

Para cambiar valores en producción, usar variables de entorno:

```bash
export JWT_SECRET="tu-secreto-muy-largo-y-seguro"
export JWT_EXPIRATION="3600000"  # 1 hora
java -jar target/springavanzado-reto-1.0.0.jar
```

## Estructura del Proyecto

```
springavanzado-reto/
├── src/
│   ├── main/java/com/springavanzado/
│   │   ├── SpringAvanzadoRetoApplication.java
│   │   ├── facturacion/
│   │   │   ├── Factura.java
│   │   │   ├── FacturaRequest.java
│   │   │   ├── FacturaStatus.java
│   │   │   ├── FacturaService.java
│   │   │   ├── AsyncFacturaStore.java
│   │   │   ├── FacturacionV1Controller.java
│   │   │   └── FacturacionV2Controller.java
│   │   ├── auth/
│   │   │   ├── AuthRequest.java
│   │   │   ├── AuthResponse.java
│   │   │   ├── AuthController.java
│   │   │   └── JwtTokenProvider.java
│   │   └── seguridad/
│   │       ├── JwtRequestFilter.java
│   │       └── GestionUsuariosConfig.java
│   ├── main/resources/
│   │   └── application.yml
│   └── test/java/com/springavanzado/
│       ├── facturacion/FacturaServiceTest.java
│       ├── facturacion/FacturacionV2ControllerTest.java
│       └── seguridad/AuthControllerTest.java
├── bin/
│   ├── start.sh
│   ├── stop.sh
│   ├── start.ps1
│   └── stop.ps1
├── logs/
├── pom.xml
├── .gitignore
└── README.md
```

## Dependencias Principales

- Spring Boot 3.2.0
- Spring Security
- Spring Data (si se añade base de datos)
- JJWT 0.12.5 (JWT)
- JUnit 5
- Mockito
- Awaitility

## Notas de Seguridad

1. **Nunca** guardar secretos en el código fuente.
2. Cambiar credenciales por defecto (`developer/12345`) en producción.
3. Usar variables de entorno o vault para `JWT_SECRET`.
4. HTTPS obligatorio en producción.
5. Implementar rate limiting para endpoints públicos.
6. Auditar accesos a `/v1/**` y `/v2/**`.

## Licencia

MIT

## Autor

Generado automáticamente por asistente de Spring Boot avanzado.
