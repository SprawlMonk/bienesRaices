# Bienes Raíces - Plataforma de Gestión Inmobiliaria

Sistema integral de gestión de bienes raíces desarrollado en **Java 17** y **Spring Boot 3.5.16**. Proporciona una interfaz web reactiva basada en **Thymeleaf** y **Bootstrap 5**, complementada con una arquitectura de autenticación híbrida que soporta tanto navegación web tradicional como clientes de API REST mediante **JSON Web Tokens (JWT)** y **Refresh Tokens** persistentes.

---

## 🛠️ Tecnologías y Dependencias

- **Lenguaje / Runtime:** Java 17
- **Framework Principal:** Spring Boot 3.5.16 (Spring MVC, Spring Data JPA, Spring Security 6.2)
- **Seguridad & Tokens:** JJWT (`io.jsonwebtoken` 0.12.6), Spring Security Crypto (BCrypt)
- **Motor de Plantillas:** Thymeleaf
- **Estilos & UI:** Bootstrap 5, Iconos SVG y temas CSS personalizados
- **Bases de Datos:** MySQL Connector / H2 Database (entornos de pruebas y desarrollo)
- **Productividad:** Project Lombok, Spring Boot DevTools
- **Pruebas:** JUnit 5, Mockito, Spring Security Test, Spring Boot Test (MockMvc)

---

## 🏗️ Arquitectura del Sistema

El sistema implementa una arquitectura por capas desacoplada y modular:

```mermaid
graph TD
    Client[Cliente / Navegador / API REST] -->|HTTP / Cookies / Bearer| SecurityFilter[JwtAuthenticationFilter & SecurityFilterChain]
    SecurityFilter -->|Contexto Autenticado| Controllers[Controladores MVC / REST]
    
    subgraph Capa Web
        Controllers --> InicioController[InicioController / Dashboard]
        Controllers --> AuthController[AuthController / Login & Tokens]
        Controllers --> VentaController[VentaController]
        Controllers --> CompraController[CompraController / Transacciones]
        Controllers --> UsuarioController[UsuarioController]
        Controllers --> BusquedaController[BusquedaController]
        Controllers --> ReporteController[ReporteController]
    end

    subgraph Capa de Negocio / Servicios
        Controllers --> Services[Servicios]
        Services --> PropiedadService[PropiedadService]
        Services --> TransaccionService[TransaccionService]
        Services --> UsuarioService[UsuarioService]
        Services --> BusquedaService[BusquedaService]
        Services --> ReporteService[ReporteService]
        Services --> RefreshTokenService[RefreshTokenService]
        Services --> JwtService[JwtService]
        Services --> CookieService[CookieService]
    end

    subgraph Capa de Persistencia
        Services --> Repositories[Repositorios Spring Data JPA]
        Repositories --> DB[(Base de Datos MySQL / H2)]
    end
```

---

## 🔐 Flujo de Autenticación y Autorización (JWT + Refresh Token)

El sistema soporta autenticación dual: formularios web HTML y payloads JSON para APIs. En ambos casos se emiten cookies seguras (`HttpOnly`, `SameSite=Strict`/`Lax`) y se almacena el Refresh Token en la base de datos para control de sesiones activas.

```mermaid
sequenceDiagram
    autonumber
    actor Usuario
    participant AuthController
    participant AuthenticationManager
    participant JwtService
    participant RefreshTokenService
    participant CookieService
    participant DB as Base de Datos

    Usuario->>AuthController: POST /login (Credenciales: form o JSON)
    AuthController->>AuthenticationManager: authenticate(UsernamePasswordAuthenticationToken)
    AuthenticationManager-->>AuthController: Authentication exitoso (UserDetails)
    AuthController->>JwtService: generateAccessToken(UserDetails)
    JwtService-->>AuthController: accessToken (JWT)
    AuthController->>RefreshTokenService: createRefreshToken(username)
    RefreshTokenService->>DB: Guarda RefreshToken (UUID/Token, Expiración)
    RefreshTokenService-->>AuthController: RefreshToken
    AuthController->>CookieService: addAuthCookies(response, accessToken, refreshToken)
    CookieService-->>Usuario: Set-Cookie: ACCESS_TOKEN (HttpOnly) & REFRESH_TOKEN (HttpOnly)
    AuthController-->>Usuario: 302 Redirect a / (Web) o 200 OK AuthResponse (JSON)

    Note over Usuario,AuthController: Peticiones Posteriores Protegidas
    Usuario->>AuthController: GET /venta (con Cookie o Header Authorization)
    Note over AuthController: JwtAuthenticationFilter valida token y establece SecurityContext
    AuthController-->>Usuario: 200 OK (Vista Thymeleaf o Datos)

    Note over Usuario,AuthController: Renovación de Token (Refresh)
    Usuario->>AuthController: POST /auth/refresh (con Cookie REFRESH_TOKEN)
    AuthController->>RefreshTokenService: findByToken(token) & verifyExpiration()
    RefreshTokenService-->>AuthController: Token Válido
    AuthController->>JwtService: generateAccessToken(userDetails)
    AuthController->>CookieService: Set-Cookie: nuevo ACCESS_TOKEN
    AuthController-->>Usuario: 200 OK / Token renovado
```

---

## 🗄️ Modelo de Datos (Diagrama Entidad-Relación)

```mermaid
erDiagram
    USUARIO ||--o{ PROPIEDAD : "publica / es dueño"
    USUARIO ||--o{ BUSQUEDA : "registra criterios"
    USUARIO ||--o{ USUARIO_ROL : "posee"
    ROL ||--o{ USUARIO_ROL : "asignado a"
    USUARIO ||--o{ REFRESH_TOKEN : "sesiones activas"
    USUARIO ||--o{ TRANSACCION : "participa como comprador/vendedor"
    PROPIEDAD ||--o| PROPIEDAD_DETALLE : "especificaciones"
    PROPIEDAD ||--o| TRANSACCION : "vendida en"

    USUARIO {
        int id_usuario PK
        string nombre
        string email
        string password
    }

    ROL {
        int id_rol PK
        string nombre
    }

    USUARIO_ROL {
        int id_usuario PK,FK
        int id_rol PK,FK
    }

    REFRESH_TOKEN {
        int id PK
        string token UK
        string username
        timestamp expiry_date
        boolean revoked
        int id_usuario FK
    }

    PROPIEDAD {
        int id_propiedad PK
        string tipo
        string titulo
        string descripcion
        double precio
        string ubicacion
        int id_usuario FK
    }

    PROPIEDAD_DETALLE {
        int propiedad_detalle_id PK
        int id_propiedad FK
        int habitaciones
        int banos
        int area
        int construidos
    }

    TRANSACCION {
        int id_transaccion PK
        int id_propiedad FK
        int id_comprador FK
        int id_vendedor FK
        double precio_final
    }

    BUSQUEDA {
        int id_busqueda PK
        string tipo_propiedad
        double precio_min
        double precio_max
        string ubicacion
        int id_usuario FK
    }
```

---

## 📋 Catálogo Completo de Endpoints

### 1. Autenticación y Seguridad

| Método | Endpoint | Roles Requeridos | Consumes / Tipo | Descripción |
| :--- | :--- | :--- | :--- | :--- |
| `GET` | `/login` | Público | N/A | Renderiza la pantalla de inicio de sesión Thymeleaf. |
| `POST` | `/login`, `/auth/login` | Público | `application/x-www-form-urlencoded` | Inicia sesión vía formulario web. Redirige a `/` en éxito o `/login?error=true`. |
| `POST` | `/login`, `/auth/login` | Público | `application/json` | Inicia sesión vía JSON REST. Retorna `AuthResponse` con roles y estado. |
| `POST` | `/auth/refresh` | Público | `application/json` o Form / Cookie | Renueva el `ACCESS_TOKEN` a partir de un `REFRESH_TOKEN` válido. |
| `GET`/`POST` | `/auth/logout`, `/logout` | Autenticado | N/A o `application/json` | Invalida sesión, revoca el Refresh Token en BD y limpia cookies. |

### 2. Panel Principal (Dashboard)

| Método | Endpoint | Roles Requeridos | Descripción |
| :--- | :--- | :--- | :--- |
| `GET` | `/` | Autenticado | Muestra el dashboard con conteos de usuarios, propiedades, transacciones y búsquedas. |

### 3. Módulo de Propiedades en Venta (`/venta`)

| Método | Endpoint | Roles Requeridos | Descripción |
| :--- | :--- | :--- | :--- |
| `GET` | `/venta` | `USER`, `ADMIN`, `COMPRADOR`, `VENDEDOR` | Lista las propiedades activas con soporte para filtro `?buscar=`. |
| `GET` | `/venta/nuevo` | `USER`, `ADMIN`, `COMPRADOR`, `VENDEDOR` | Redirige al formulario de alta de propiedad. |
| `GET` | `/venta/editar/{id}` | `USER`, `ADMIN`, `COMPRADOR`, `VENDEDOR` | Carga los datos de una propiedad para su edición. |
| `POST` | `/venta/guardar` | `USER`, `ADMIN`, `COMPRADOR`, `VENDEDOR` | Crea o actualiza una propiedad validando los campos (`PropiedadDTO`). |
| `GET` | `/venta/eliminar/{id}` | `USER`, `ADMIN`, `COMPRADOR`, `VENDEDOR` | Elimina una propiedad del catálogo. |

### 4. Módulo de Transacciones / Compras (`/compra`)

| Método | Endpoint | Roles Requeridos | Descripción |
| :--- | :--- | :--- | :--- |
| `GET` | `/compra` | `USER`, `ADMIN`, `COMPRADOR`, `VENDEDOR` | Lista las transacciones con soporte de filtro `?buscar=`. |
| `GET` | `/compra/editar/{id}` | `USER`, `ADMIN`, `COMPRADOR`, `VENDEDOR` | Carga el formulario con los datos de una transacción existente. |
| `POST` | `/compra/guardar` | `USER`, `ADMIN`, `COMPRADOR`, `VENDEDOR` | Registra o actualiza una transacción (`TransaccionDTO`). |
| `GET` | `/compra/eliminar/{id}` | `USER`, `ADMIN`, `COMPRADOR`, `VENDEDOR` | Elimina un registro de transacción. |

### 5. Módulo de Criterios de Búsqueda (`/busqueda`)

| Método | Endpoint | Roles Requeridos | Descripción |
| :--- | :--- | :--- | :--- |
| `GET` | `/busqueda` | `USER`, `ADMIN`, `COMPRADOR`, `VENDEDOR` | Lista las búsquedas y prospectos con filtro `?buscar=`. |
| `GET` | `/busqueda/editar/{id}` | `USER`, `ADMIN`, `COMPRADOR`, `VENDEDOR` | Carga el formulario para editar un criterio de búsqueda. |
| `POST` | `/busqueda/guardar` | `USER`, `ADMIN`, `COMPRADOR`, `VENDEDOR` | Guarda o actualiza un criterio de búsqueda (`BusquedaDTO`). |
| `GET` | `/busqueda/eliminar/{id}` | `USER`, `ADMIN`, `COMPRADOR`, `VENDEDOR` | Elimina un criterio de búsqueda registrado. |

### 6. Módulo de Usuarios (`/usuarios`)

| Método | Endpoint | Roles Requeridos | Descripción |
| :--- | :--- | :--- | :--- |
| `GET` | `/usuarios` | `ROLE_ADMIN` | Lista los usuarios del sistema. |
| `GET` | `/usuarios/editar/{id}` | `ROLE_ADMIN` | Carga los datos de un usuario para su modificación. |
| `POST` | `/usuarios/guardar` | `ROLE_ADMIN` | Crea o edita un usuario con encriptación de contraseña (`UsuarioDTO`). |
| `GET` | `/usuarios/eliminar/{id}` | `ROLE_ADMIN` | Elimina un usuario del sistema. |

### 7. Módulo de Reportes Analíticos (`/reportes`)

| Método | Endpoint | Roles Requeridos | Descripción |
| :--- | :--- | :--- | :--- |
| `GET` | `/reportes` | `USER`, `ADMIN`, `COMPRADOR`, `VENDEDOR` | Renderiza los 4 reportes estratégicos inmobiliarios del sistema. |

---

## 🚀 Manual de Instalación y Ejecución

### Prerrequisitos

- **Java Development Kit (JDK):** Versión 17 o superior.
- **Maven:** Versión 3.8+ (incluido wrapper `./mvnw`).
- **MySQL Server (Opcional para producción):** Puerto 3306.

### Configuración de Propiedades (`application.yml`)

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/bienes_raices?useSSL=false&serverTimezone=UTC
    username: root
    password: tu_password
  jpa:
    hibernate:
      ddl-auto: update
    show-sql: false

jwt:
  secret: 404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970
  access-token-expiration: 900000       # 15 minutos en ms
  refresh-token-expiration: 604800000   # 7 días en ms
  access-cookie-name: ACCESS_TOKEN
  refresh-cookie-name: REFRESH_TOKEN
  cookie-secure: false                  # Activar en true para HTTPS
  cookie-same-site: Lax
```

### Ejecución Local

1. **Compilar el proyecto:**
   ```bash
   ./mvnw clean compile
   ```

2. **Iniciar la aplicación:**
   ```bash
   ./mvnw spring-boot:run
   ```

3. **Acceder a la aplicación:**
   - URL Web: `http://localhost:8080/`
   - Credenciales de prueba por defecto:
     - **Usuario:** `user` o `admin`
     - **Contraseña:** `password`

---

## 🧪 Suite de Pruebas Automatizadas

El proyecto incluye una batería exhaustiva de **67 pruebas unitarias y de integración** que validan la seguridad, persistencia, reglas de negocio y controladores:

### Ejecutar todas las pruebas

```bash
./mvnw test
```

### Cobertura de Pruebas Implementada

- `JwtServiceTest`: Generación y validación de tokens JWT, claims de roles, expiración y firma criptográfica HMAC-SHA256.
- `RefreshTokenServiceTest`: Creación, persistencia, verificación de expiración y revocación de Refresh Tokens.
- `CookieServiceTest`: Creación, configuración de atributos de seguridad (`HttpOnly`, `SameSite`, expiración) y extracción desde headers/cookies.
- `CustomPasswordEncoderTest`: Compatibilidad y verificación con BCrypt, `{noop}`, `{bcrypt}` y texto plano.
- `AuthIntegrationTest`: Suite de integración completa que prueba login vía formulario, login REST JSON, acceso autorizado/no autorizado a recursos protegidos, renovación de tokens mediante `/auth/refresh` y revocación en `/auth/logout`.
- `PropiedadServiceTest`, `UsuarioServiceTest`, `TransaccionServiceTest`, `ReporteServiceTest`: Cobertura completa de la lógica de negocio y cálculos de reportes analíticos.
- `*ControllerTest` y `*RepositoryTest`: Pruebas de integración de la capa web MVC y persistencia Spring Data JPA.
