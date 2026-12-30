# NEXAR Support API

**Sistema REST para la gestión y seguimiento de solicitudes de soporte técnico (Help Desk).**

NEXAR Support es una API backend desarrollada con Java y Spring Boot, diseñada para administrar tickets de soporte técnico, usuarios, asignaciones, prioridades e historial de atención mediante una arquitectura basada en servicios REST.

El sistema incorpora autenticación mediante JWT y control de acceso basado en roles, permitiendo gestionar las operaciones de acuerdo con los permisos de cada usuario.

## Tecnologías utilizadas

| Tecnología | Uso |
|---|---|
| Java 21 | Lenguaje de programación |
| Spring Boot 4.2.1 | Framework backend |
| Spring Security | Seguridad y autorización |
| Spring Data JPA | Persistencia de datos |
| Hibernate | ORM |
| MySQL 9.3 | Base de datos |
| JSON Web Token (JWT) | Autenticación |
| Maven | Gestión de dependencias |
| Swagger / OpenAPI | Documentación de API |
| JUnit y Mockito | Pruebas automatizadas |
| Git y GitHub | Control de versiones |

## Funcionalidades principales

### Autenticación y seguridad
- Inicio de sesión mediante credenciales.
- Generación y validación de tokens JWT.
- Protección de endpoints mediante Spring Security.
- Arquitectura de seguridad sin estado (stateless).
- Control de acceso basado en roles.
- Respuestas centralizadas para errores de autenticación y autorización.

### Gestión de usuarios
- Registro de usuarios.
- Consulta de usuarios.
- Actualización de información.
- Activación y desactivación de cuentas.
- Asignación automática del rol EMPLEADO durante el registro.
- Protección de operaciones administrativas.

### Gestión de tickets
- Creación de tickets de soporte.
- Consulta y actualización de solicitudes.
- Asignación de técnicos.
- Cambio controlado de estados.
- Clasificación por prioridad.
- Búsqueda y filtros.
- Paginación de resultados.
- Eliminación lógica de tickets.

### Historial de atención
- Registro de eventos relacionados con los tickets.
- Seguimiento de cambios de estado.
- Registro de asignaciones.
- Consulta del historial de cada solicitud.

### Estadísticas
- Servicio de estadísticas para consultar información general de los tickets.
- Acceso restringido al rol ADMIN.

## Roles y permisos

| Rol | Responsabilidades |
|---|---|
| ADMIN | Administración general de usuarios, tickets y estadísticas. |
| TECNICO | Consulta de tickets asignados y actualización de su atención. |
| EMPLEADO | Creación y consulta de sus propias solicitudes. |

## Flujo de estados de los tickets

Los tickets manejan los siguientes estados:

- `ABIERTO`
- `ASIGNADO`
- `EN_PROCESO`
- `RESUELTO`
- `CERRADO`

Las transiciones se encuentran controladas por reglas de negocio para evitar cambios de estado no permitidos.

## Prioridades

- `BAJA`
- `MEDIA`
- `ALTA`
- `CRITICA`

## Endpoints principales

| Método | Endpoint | Descripción |
|---|---|---|
| POST | `/api/auth/login` | Inicio de sesión |
| POST | `/api/usuarios` | Registro de usuario |
| GET | `/api/usuarios` | Consulta de usuarios |
| GET | `/api/usuarios/{id}` | Consulta de usuario |
| PUT | `/api/usuarios/{id}` | Actualización de usuario |
| GET | `/api/tickets` | Consulta de tickets |
| POST | `/api/tickets` | Creación de ticket |
| GET | `/api/tickets/{id}` | Consulta de ticket |
| PUT | `/api/tickets/{id}` | Actualización de ticket |
| PATCH | `/api/tickets/{id}/asignar` | Asignación de técnico |
| PATCH | `/api/tickets/{id}/estado` | Cambio de estado |
| GET | `/api/tickets/{id}/historial` | Historial de atención |
| GET | `/api/estadisticas` | Estadísticas generales |

Los endpoints protegidos requieren un token JWT válido y los permisos correspondientes.

## Arquitectura del proyecto

El proyecto está organizado por módulos y responsabilidades:

```text
src/
├── main/
│   ├── java/com/nexar/nexar/
│   │   ├── auth/
│   │   │   ├── controller/
│   │   │   ├── dto/
│   │   │   └── service/
│   │   ├── config/
│   │   ├── estadisticas/
│   │   │   ├── controller/
│   │   │   ├── dto/
│   │   │   └── service/
│   │   ├── exception/
│   │   ├── historial/
│   │   │   ├── controller/
│   │   │   ├── dto/
│   │   │   ├── model/
│   │   │   ├── repository/
│   │   │   └── service/
│   │   ├── ticket/
│   │   │   ├── controller/
│   │   │   ├── dto/
│   │   │   ├── model/
│   │   │   ├── repository/
│   │   │   └── service/
│   │   └── usuario/
│   │       ├── controller/
│   │       ├── dto/
│   │       ├── model/
│   │       ├── repository/
│   │       └── service/
│   └── resources/
└── test/
    └── java/com/nexar/nexar/
```

Se utiliza una separación de responsabilidades entre controladores, servicios, repositorios, entidades y DTOs.

## Requisitos para ejecutar el proyecto

- Java JDK 21.
- MySQL 9.x.
- Git.
- Conexión a internet para descargar dependencias Maven.

## Instalación y configuración

### 1. Clonar el repositorio

```bash
git clone https://github.com/4N63L2235/nexar-support.git
cd nexar-support
```

### 2. Crear la base de datos

En MySQL ejecuta:

```sql
CREATE DATABASE nexar_db;
```

### 3. Configurar variables de entorno

El proyecto utiliza variables de entorno para evitar almacenar credenciales directamente en el repositorio.

Configura las siguientes variables en PowerShell:

```powershell
$env:DB_URL="jdbc:mysql://localhost:3306/nexar_db?useSSL=false&serverTimezone=America/Mexico_City"
$env:DB_USERNAME="root"
$env:DB_PASSWORD="TU_PASSWORD_MYSQL"
$env:JWT_SECRET="TU_SECRETO_JWT_BASE64"
$env:JWT_EXPIRATION="3600000"
```

El secreto JWT debe ser una clave Base64 segura, con al menos 256 bits de material criptográfico para HS256.

### 4. Ejecutar la aplicación

```powershell
.\mvnw.cmd spring-boot:run
```

La API estará disponible en:

```text
http://localhost:8080
```

### 5. Acceder a Swagger

La documentación interactiva está disponible en:

```text
http://localhost:8080/swagger-ui/index.html
```

Desde Swagger es posible consultar los endpoints y realizar solicitudes HTTP.

## Pruebas automatizadas

El proyecto incluye pruebas con JUnit y Mockito para verificar la lógica de negocio y los servicios principales.

Para ejecutar todas las pruebas:

```powershell
.\mvnw.cmd clean test
```

**Resultado de la última ejecución registrada durante el desarrollo:**

- 16 pruebas ejecutadas.
- 0 fallos.
- 0 errores.
- BUILD SUCCESS.

## Seguridad

- Autenticación basada en JWT.
- Autorización mediante roles.
- Contraseñas gestionadas mediante mecanismos de codificación segura.
- Protección de rutas.
- Validación de permisos en operaciones sensibles.
- Configuración de credenciales mediante variables de entorno.
- Exclusión de archivos de configuración local del control de versiones.

## Estado del proyecto

**En desarrollo.**

La API backend cuenta con los módulos principales de autenticación, usuarios, tickets, historial y estadísticas. Se contempla continuar con la documentación, validación integral, despliegue y desarrollo de una interfaz web.

## Autor

Desarrollado como proyecto de portafolio profesional para demostrar conocimientos de:

- Desarrollo backend con Java.
- Programación orientada a objetos.
- Diseño de API REST.
- Spring Boot y Spring Security.
- Bases de datos relacionales.
- Autenticación y autorización JWT.
- Pruebas automatizadas.
- Control de versiones con Git.

**Repositorio:** https://github.com/4N63L2235/nexar-support

---

*NEXAR Support API — Backend Help Desk System.*