from docx import Document
from datetime import datetime

report = Document()
report.add_heading('Informe de Análisis - Spring Avanzado Reto', 0)
report.add_paragraph(f'Fecha de generación: {datetime.now().strftime("%Y-%m-%d %H:%M:%S")}')
report.add_paragraph('Este documento integra el análisis del código fuente, la configuración, los endpoints, la seguridad y los tests del proyecto Spring Boot con facturación síncrona y asíncrona.')

report.add_heading('1. Resumen del Proyecto', level=1)
report.add_paragraph('El proyecto implementa un servicio de facturación con dos versiones de API y autenticación JWT. La versión v1 es síncrona y devuelve la factura completada en el mismo llamado; la versión v2 es asíncrona, devuelve un ID de solicitud e informa el estado de la factura por separado.')

report.add_heading('2. Componentes Principales', level=1)
report.add_heading('2.1. Spring Boot', level=2)
report.add_paragraph('La aplicación arranca mediante la clase principal `com.springavanzado.SpringAvanzadoRetoApplication` con la anotación `@SpringBootApplication`.')

report.add_heading('2.2. Facturación V1', level=2)
report.add_paragraph('La clase `FacturacionV1Controller` expone POST `/v1/factura` y utiliza `FacturaService.generarFactura(...)` para generar la factura de forma inmediata. Retorna HTTP 201 con la entidad `Factura` completada.')

report.add_heading('2.3. Facturación V2', level=2)
report.add_paragraph('La clase `FacturacionV2Controller` expone POST `/v2/factura` y GET `/v2/factura/{id}`. El POST genera una factura asíncrona con estado `PENDIENTE`, devuelve 202 Accepted y agrega headers `Location` y `X-Request-Id`. El GET retorna 204 si aún está pendiente, 200 si se completó y 500 si hubo error.')

report.add_heading('2.4. Servicio de Facturas', level=2)
report.add_paragraph('La clase `FacturaService` contiene dos métodos:')
report.add_paragraph('• `generarFactura(FacturaRequest req)` implementa la generación síncrona con validación de datos y simulación de latencia de 500 ms.', style='List Bullet')
report.add_paragraph('• `generarFacturaAsync(FacturaRequest req)` valida la solicitud, marca la factura como pendiente en `AsyncFacturaStore`, y envía la generación real a un hilo de ejecución del pool de 5 hilos.', style='List Bullet')

report.add_heading('2.5. Almacenamiento Asíncrono', level=2)
report.add_paragraph('`AsyncFacturaStore` usa `ConcurrentHashMap` para guardar estados y facturas. Provee métodos para marcar PENDIENTE, COMPLETADA, ERROR, y recuperar el estado o factura por ID.')

report.add_heading('2.6. Seguridad JWT', level=2)
report.add_paragraph('La autenticación JWT se maneja en `JwtTokenProvider` con configuración de secreto (`jwt.secret`) y expiración (`jwt.expiration`). El token se firma con HS512 y se valida en el filtro `JwtRequestFilter`.')

report.add_heading('2.7. Configuración de Seguridad', level=2)
report.add_paragraph('`GestionUsuariosConfig` define las reglas de seguridad:')
report.add_paragraph('• `/autenticar` y `/actuator/health` están permitidos sin autenticación.', style='List Bullet')
report.add_paragraph('• `/v1/**` y `/v2/**` requieren autenticación JWT.', style='List Bullet')
report.add_paragraph('• CSRF está deshabilitado y la aplicación es sin estado (`SessionCreationPolicy.STATELESS`).', style='List Bullet')

report.add_heading('2.8. Autenticación', level=2)
report.add_paragraph('`AuthController` expone POST `/autenticar`. Solo acepta credenciales fijas `developer` / `12345` y devuelve un token JWT con prefijo `Bearer` en `AuthResponse`.')

report.add_heading('3. Configuración', level=1)
report.add_paragraph('La configuración se encuentra en `src/main/resources/application.yml` y define:')
report.add_paragraph('• Nombre de la aplicación y puerto 8080.', style='List Bullet')
report.add_paragraph('• Credenciales de seguridad para Spring (aunque el filtrado JWT es el principal mecanismo de autorización).', style='List Bullet')
report.add_paragraph('• Gestión de endpoints de Actuator con health e info expuestos.', style='List Bullet')
report.add_paragraph('• Niveles de logging para `com.springavanzado` en DEBUG.', style='List Bullet')

report.add_heading('4. Dependencias y Entorno', level=1)
report.add_paragraph('El proyecto usa Spring Boot 3.2.0 y Java 17. Dependencias clave: spring-boot-starter-web, spring-boot-starter-security, spring-boot-starter-actuator, jjwt, awaitility, y Mockito para tests.')

report.add_heading('5. Tests y Cobertura de Componentes', level=1)
report.add_paragraph('Se crearon tests unitarios para los servicios y controladores principales:')
report.add_paragraph('• `FacturaServiceTest` valida el correcto comportamiento de la factura síncrona y asíncrona, la validación de datos y el almacenamiento de estado.', style='List Bullet')
report.add_paragraph('• `FacturacionV2ControllerTest` comprueba respuestas 202, headers, 404, 204, 200 y 500 según el estado de la factura.', style='List Bullet')
report.add_paragraph('• `AuthControllerTest` verifica autenticación exitosa y rechazos 401 para credenciales incorrectas.', style='List Bullet')

report.add_heading('6. Resultados de Ejecución', level=1)
report.add_paragraph('Se intentó ejecutar `mvnw.cmd test`, pero el entorno actual no cuenta con `JAVA_HOME` ni `java` en el PATH, por lo que la ejecución falló antes de iniciar Maven. El análisis del código y los tests se realizó sobre el contenido fuente del repositorio.')
report.add_paragraph('El mensaje de error fue:')
report.add_paragraph('`Error: JAVA_HOME is not set and no \'java\' command could be found in your PATH.`', style='List Bullet')

report.add_heading('7. Puntos de Mejora Identificados', level=1)
report.add_paragraph('• El uso de credenciales fijas en `AuthController` es funcional para pruebas, pero no adecuado para producción.', style='List Bullet')
report.add_paragraph('• El método asíncrono reusa `generarFactura(...)`, lo que significa que cualquier excepción del proceso o latencia se maneja dentro del mismo pool de hilos; no hay reintentos ni persistencia de errores más allá del estado `ERROR`.', style='List Bullet')
report.add_paragraph('• `FacturaServiceTest` usa `Awaitility` para esperar la finalización asíncrona, lo cual es una buena práctica para validar flujos no bloqueantes.', style='List Bullet')
report.add_paragraph('• El reporte de resultados puede ampliarse con pruebas de integración e `actuator` en el futuro.', style='List Bullet')

report.add_heading('8. Anexos', level=1)
report.add_paragraph('A continuación se listan los anexos utilizados para este análisis:')
report.add_paragraph('• Anexo A: Código fuente de controladores y servicios.', style='List Bullet')
report.add_paragraph('• Anexo B: Configuración del proyecto (`pom.xml`, `application.yml`).', style='List Bullet')
report.add_paragraph('• Anexo C: Tests unitarios (`FacturaServiceTest`, `FacturacionV2ControllerTest`, `AuthControllerTest`).', style='List Bullet')
report.add_paragraph('• Anexo D: Resultados de ejecución y observaciones del entorno de ejecución.', style='List Bullet')

report.add_heading('9. Conclusión', level=1)
report.add_paragraph('El proyecto implementa correctamente una API de facturación con versiones síncrona y asíncrona, segura con JWT y soportada por tests unitarios. El único impedimento para la ejecución completa en este entorno fue la falta de configuración de Java, pero el análisis del código confirma la estructura y el flujo previstos.')

report.save('Análisis-Proyecto-SpringAvanzado.docx')
print('Documento generado: Análisis-Proyecto-SpringAvanzado.docx')
