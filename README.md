# Autonomous Sentinel

Sistema de gestión de sensores IoT empresarial construido con Spring Boot 3.3.1 y Java 21.

## 🚀 Características

- **Arquitectura en capas**: Separación clara entre Controller, Service, Repository y DTOs
- **API REST completa**: Endpoints CRUD, búsqueda, filtrado y paginación
- **Validación de datos**: Validación automática con Jakarta Validation
- **Manejo de excepciones**: Manejo global de errores con respuestas estructuradas
- **Auditoría**: JPA Auditing para rastreo de cambios en entidades
- **Documentación API**: OpenAPI/Swagger UI integrada
- **Monitoreo**: Spring Actuator con métricas y health checks
- **Seguridad**: Spring Security con autenticación básica
- **Testing**: Tests unitarios y de integración con JUnit 5 y Mockito
- **Perfiles de configuración**: Configuración separada para desarrollo y producción
- **Base de datos**: H2 para desarrollo, PostgreSQL para producción
- **Migraciones**: Flyway para versionado de esquema de base de datos
- **Logging**: Logging estructurado con SLF4J
- **CORS**: Configuración de CORS para acceso desde diferentes orígenes

## 📋 Requisitos

- Java 21
- Maven 3.8+
- PostgreSQL 14+ (para producción)

## 🛠️ Instalación

1. Clonar el repositorio:
```bash
git clone <repository-url>
cd Autonomous-Sentinel
```

2. Compilar el proyecto:
```bash
mvn clean install
```

3. Ejecutar la aplicación:
```bash
mvn spring-boot:run
```

La aplicación estará disponible en `http://localhost:8081`

## 🏗️ Arquitectura del Proyecto

```
src/main/java/com/alkaport/sentinel/
├── config/              # Configuraciones (Security, OpenAPI, JPA Auditing, CORS)
├── controller/          # Controladores REST
├── dto/                 # Data Transfer Objects (Request/Response)
├── exception/           # Manejo de excepciones
├── mapper/              # Mapeo entre entidades y DTOs (MapStruct)
├── model/               # Entidades JPA
├── repository/          # Repositorios JPA
└── service/             # Lógica de negocio
```

## 📡 API Endpoints

### Sensores

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| GET | `/api/sensores` | Obtener todos los sensores |
| GET | `/api/sensores/paginados` | Obtener sensores con paginación |
| GET | `/api/sensores/{id}` | Obtener sensor por ID |
| GET | `/api/sensores/nombre/{nombre}` | Obtener sensor por nombre |
| GET | `/api/sensores/tipo/{tipo}` | Obtener sensores por tipo |
| GET | `/api/sensores/ubicacion/{ubicacion}` | Obtener sensores por ubicación |
| GET | `/api/sensores/estado/{estado}` | Obtener sensores por estado |
| GET | `/api/sensores/activos` | Obtener sensores activos |
| GET | `/api/sensores/buscar` | Buscar sensores por keyword |
| GET | `/api/sensores/rango` | Obtener sensores por rango de valores |
| GET | `/api/sensores/fuera-rango` | Obtener sensores fuera de rango |
| POST | `/api/sensores` | Crear nuevo sensor |
| PUT | `/api/sensores/{id}` | Actualizar sensor completo |
| PATCH | `/api/sensores/{id}` | Actualización parcial |
| DELETE | `/api/sensores/{id}` | Eliminar sensor |
| PATCH | `/api/sensores/{id}/activar` | Activar sensor |
| PATCH | `/api/sensores/{id}/desactivar` | Desactivar sensor |
| PATCH | `/api/sensores/{id}/valor` | Actualizar valor del sensor |
| GET | `/api/sensores/estadisticas/activos` | Contar sensores activos |

### Monitoreo

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| GET | `/actuator/health` | Health check |
| GET | `/actuator/info` | Información de la aplicación |
| GET | `/actuator/metrics` | Métricas de la aplicación |

### Documentación

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| GET | `/swagger-ui.html` | Swagger UI |
| GET | `/api-docs` | OpenAPI JSON |

## 🔧 Configuración

### Perfiles

- **dev**: Perfil de desarrollo (H2 en memoria, logging detallado)
- **prod**: Perfil de producción (PostgreSQL, logging optimizado)

### Variables de Entorno (Producción)

```bash
DB_USERNAME=postgres
DB_PASSWORD=your_password
SPRING_PROFILES_ACTIVE=prod
```

## 🧪 Testing

Ejecutar tests unitarios:
```bash
mvn test
```

Ejecutar tests de integración:
```bash
mvn verify
```

## 📊 Modelo de Datos

### Sensor

| Campo | Tipo | Descripción |
|-------|------|-------------|
| id | Long | Identificador único |
| nombre | String | Nombre del sensor (obligatorio) |
| tipo | String | Tipo de sensor |
| ubicacion | String | Ubicación física |
| valor | Double | Valor actual del sensor |
| unidad | String | Unidad de medida |
| estado | String | Estado del sensor |
| descripcion | String | Descripción detallada |
| valorMinimo | Double | Valor mínimo permitido |
| valorMaximo | Double | Valor máximo permitido |
| frecuenciaLecturaSegundos | Integer | Frecuencia de lectura en segundos |
| activo | Boolean | Indica si el sensor está activo |
| fechaCreacion | LocalDateTime | Fecha de creación |
| fechaActualizacion | LocalDateTime | Fecha de última actualización |
| creadoPor | String | Usuario que creó el registro |
| actualizadoPor | String | Usuario que actualizó el registro |
| version | Long | Versión para control de concurrencia |

## 🔒 Seguridad

### Perfil de Desarrollo
- Sin autenticación requerida
- H2 Console habilitada

### Perfil de Producción
- Autenticación básica HTTP
- Endpoints de actuator protegidos
- Swagger UI deshabilitado

## 📝 Ejemplos de Uso

### Crear un Sensor

```bash
curl -X POST http://localhost:8081/api/sensores \
  -H "Content-Type: application/json" \
  -d '{
    "nombre": "Sensor-Temperatura-001",
    "tipo": "TEMPERATURA",
    "ubicacion": "Planta-Baja",
    "valor": 25.5,
    "unidad": "°C",
    "estado": "ACTIVO",
    "activo": true
  }'
```

### Obtener Todos los Sensores

```bash
curl http://localhost:8081/api/sensores
```

### Actualizar Valor de un Sensor

```bash
curl -X PATCH "http://localhost:8081/api/sensores/1/valor?valor=28.5"
```

## 📚 Documentación Interactiva

Accede a la documentación interactiva de la API en:
- Swagger UI: `http://localhost:8081/swagger-ui.html`
- OpenAPI Docs: `http://localhost:8081/api-docs`

## 🔄 Agente Autónomo

El sistema incluye un agente autónomo que ejecuta tareas programadas:

- **Ciclo de monitoreo**: Cada 10 segundos, cuenta los sensores en la base de datos
- **Verificación de rangos**: Cada 30 segundos, verifica sensores fuera de rango y genera alertas

## 🛠️ Tecnologías Utilizadas

- **Java 21**: Última versión LTS de Java
- **Spring Boot 3.3.1**: Framework principal
- **Spring Data JPA**: Acceso a datos
- **Spring Security**: Seguridad
- **Spring Actuator**: Monitoreo
- **H2 Database**: Base de datos en memoria (desarrollo)
- **PostgreSQL**: Base de datos relacional (producción)
- **Flyway**: Migraciones de base de datos
- **Lombok**: Reducción de código repetitivo
- **MapStruct**: Mapeo entre DTOs y entidades
- **OpenAPI/Swagger**: Documentación de API
- **JUnit 5**: Testing
- **Mockito**: Mocking para tests
- **Testcontainers**: Tests de integración con contenedores
- **SLF4J/Logback**: Logging

## 📄 Licencia

MIT License

## 👥 Autores

Alkaport Team

## 📞 Soporte

Para soporte técnico, contacta a: support@alkaport.com
