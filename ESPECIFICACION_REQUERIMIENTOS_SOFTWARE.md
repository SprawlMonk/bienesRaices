# DOCUMENTO DE ESPECIFICACIÓN DE REQUERIMIENTOS DE SOFTWARE (SRS)
## Sistema de Gestión Inmobiliaria "Bienes Raíces"

---

### Control del Documento
- **Proyecto:** Sistema Integral de Bienes Raíces
- **Versión:** 1.0.0
- **Estado:** Aprobado / Final
- **Fecha:** Octubre 2026
- **Tecnologías Base:** Java 17, Spring Boot 3, Spring Security 6, Spring Data JPA, Thymeleaf, Bootstrap 5, MySQL / H2 Database, JSON Web Tokens (JWT).

---

## 1. INTRODUCCIÓN Y ALCANCE DEL PROYECTO

### 1.1 Propósito
El presente documento tiene como objetivo definir y formalizar la **Especificación de Requerimientos de Software (SRS)** para el proyecto final del **Sistema de Gestión Inmobiliaria "Bienes Raíces"**. Describe en detalle los requerimientos funcionales y no funcionales, el diseño arquitectónico, las políticas de seguridad implementadas, así como el modelado visual mediante diagramas Entidad-Relación (E-R), Casos de Uso, Secuencia y Componentes.

### 1.2 Alcance del Sistema
El sistema proporciona una plataforma web integral para la digitalización y automatización de los procesos operativos de una agencia de bienes raíces, permitiendo:
1. **Autenticación y Autorización Robusta:** Arquitectura híbrida (Web MVC + API REST) basada en tokens JWT con cookies HttpOnly y control de acceso basado en roles (RBAC: Administrador, Vendedor, Comprador, Usuario Estándar).
2. **Gestión Administrativa de Usuarios y Roles:** Administración del ciclo de vida de usuarios, credenciales cifradas y asignación de múltiples roles por usuario.
3. **Gestión del Catálogo Inmobiliario (Ventas / Inventario):** Registro, actualización, consulta y eliminación de propiedades con características detalladas (habitaciones, baños, área, metros construidos, precio y propietario asignado).
4. **Registro y Control de Transacciones de Compra/Venta:** Asignación formal de operaciones de compraventa vinculando la propiedad, el comprador y el vendedor con registro del precio final acordado.
5. **Módulo de Búsqueda y Filtros de Propiedades:** Búsqueda avanzada multicriterio (tipo de inmueble, rango de precios mínimo/máximo, ubicación geográfica) y persistencia del historial de búsquedas de los clientes.
6. **Módulo de Analítica y Reportes Especializados:** Generación en tiempo real de métricas comerciales clave:
   - Inmuebles más buscados y promedios de precios.
   - Inmuebles vendidos más rápido y margen de negociación de precio.
   - Inmuebles con mayor tiempo en inventario sin vender.
   - Inmuebles con mayor demanda en régimen de arrendamiento (renta).
7. **Gestión de Errores y Experiencia de Usuario:** Páginas personalizadas de error HTTP (403 Acceso Denegado, 404 No Encontrado, 500 Error Interno) con navegación contextual según el perfil de seguridad.

### 1.3 Definiciones, Acrónimos y Abreviaturas
- **SRS:** Software Requirements Specification (Especificación de Requerimientos de Software).
- **RBAC:** Role-Based Access Control (Control de Acceso Basado en Roles).
- **JWT:** JSON Web Token (Estándar RFC 7519 para transmisión segura de identidad).
- **CSRF:** Cross-Site Request Forgery (Falsificación de Petición en Sitios Cruzados).
- **XSS:** Cross-Site Scripting.
- **DAO / Repository:** Data Access Object / Capa de persistencia JPA.
- **DTO:** Data Transfer Object (Objeto de Transferencia de Datos).
- **CRUD:** Create, Read, Update, Delete (Operaciones fundamentales de persistencia).

---

## 2. LISTADO GENERAL DE REQUERIMIENTOS Y FUNCIONALIDADES IMPLEMENTADAS

| Código | Categoría | Nombre del Requerimiento / Funcionalidad | Descripción Resumida |
| :--- | :--- | :--- | :--- |
| **RF-01** | Autenticación | Login Híbrido Web y REST | Autenticación con usuario/correo y contraseña, compatible con formularios HTML y peticiones asíncronas JSON. |
| **RF-02** | Autenticación | Emisión y Validación de JWT | Generación de Access Token firmado con HMAC-SHA256 almacenado en cookie HttpOnly segura. |
| **RF-03** | Autenticación | Renovación de Token (Refresh Token) | Renovación de tokens de acceso mediante refresh tokens persistidos en base de datos con control de revocación. |
| **RF-04** | Autenticación | Cierre de Sesión Seguro (Logout) | Invalidación de cookies de sesión, limpieza del contexto de Spring Security y eliminación de refresh tokens. |
| **RF-05** | Seguridad / RBAC | Control de Acceso por Perfiles | Restricción jerárquica de URLs y vistas según roles: `ADMIN`, `VENDEDOR`, `COMPRADOR`, `USER`. |
| **RF-06** | Seguridad / UI | Renderizado Dinámico de Vistas | Ocultamiento y visualización condicional de menús, botones y tarjetas en Thymeleaf usando `sec:authorize`. |
| **RF-07** | Usuarios | Listado y Búsqueda de Usuarios | Consulta tabular de usuarios registrados con opción de filtrado por nombre. |
| **RF-08** | Usuarios | Registro de Nuevos Usuarios | Formulario con validación de datos, formato de correo y encriptación de contraseña con BCrypt. |
| **RF-09** | Usuarios | Edición de Datos de Usuario | Modificación de nombre, correo y actualización opcional de contraseña. |
| **RF-10** | Usuarios | Eliminación de Usuarios | Baja de usuarios con control de integridad referencial. |
| **RF-11** | Propiedades | Catálogo y Listado de Inmuebles | Consulta de propiedades disponibles con filtrado por título/tipo y visualización de detalles técnicos. |
| **RF-12** | Propiedades | Alta de Propiedades | Registro de inmuebles especificando tipo, título, descripción, precio, ubicación y propietario asociado. |
| **RF-13** | Propiedades | Edición de Propiedades | Actualización de especificaciones comerciales y físicas del inmueble. |
| **RF-14** | Propiedades | Eliminación de Inmuebles | Eliminación de propiedades con eliminación en cascada de sus detalles estructurales asociados. |
| **RF-15** | Transacciones | Registro de Compraventa | Formalización de operaciones de compraventa vinculando propiedad, comprador, vendedor y precio final pactado. |
| **RF-16** | Transacciones | Listado y Auditoría de Compras | Consulta y búsqueda de transacciones realizadas con detalle de montos y actores participantes. |
| **RF-17** | Transacciones | Edición y Anulación de Transacciones | Mantenimiento de registros de compraventa con persistencia transaccional. |
| **RF-18** | Búsquedas | Búsqueda Multicriterio de Inmuebles | Consulta de inmuebles filtrando por tipo de propiedad, rango de precio mínimo/máximo y ubicación. |
| **RF-19** | Búsquedas | Persistencia de Intereses de Clientes | Almacenamiento histórico de los criterios de búsqueda asociados al perfil del cliente para analítica de mercado. |
| **RF-20** | Reportes | Reporte de Propiedades Más Buscadas | Estadísticas agregadas de volumen de búsquedas por categoría y cálculo de rangos de precio promedio demandados. |
| **RF-21** | Reportes | Reporte de Propiedades Vendidas Rápido | Análisis de transacciones cerradas, calculando diferencia y porcentaje de descuento/negociación sobre precio de lista. |
| **RF-22** | Reportes | Reporte de Inmuebles con Más Tiempo | Monitoreo del inventario estancado sin vender y estimación de días en el mercado inmobiliario. |
| **RF-23** | Reportes | Reporte de Demanda en Renta | Consolidación de preferencias de búsqueda para casas, departamentos, oficinas y locales en modalidad arrendamiento. |
| **RF-24** | Manejo de Errores | Intercepción y Páginas de Error | Controladores y plantillas específicas para errores 403 (Acceso Denegado), 404 (Recurso no encontrado) y 500. |
| **RF-25** | Configuración | Inicialización Determinista de Datos | Carga automática y segura de usuarios y roles predeterminados (`vendedor`, `comprador`, `admin`) vía `DataInitializer`. |

---

## 3. ESPECIFICACIÓN DE REQUERIMIENTOS FUNCIONALES (RF)

### 3.1 Módulo 1: Autenticación, Sesión y Autorización

#### RF-01: Autenticación de Usuarios (Login Híbrido)
- **Descripción:** El sistema debe permitir a los usuarios autenticarse mediante credenciales (`username`/`email` y `password`). Debe admitir tanto envíos tradicionales de formularios HTML (x-www-form-urlencoded) como peticiones asíncronas JSON (application/json) para integraciones API.
- **Entradas:** `username` (o correo electrónico), `password`.
- **Proceso:** 
  1. El `AuthController` o `DaoAuthenticationProvider` procesa las credenciales.
  2. Valida la contraseña comparando el hash BCrypt con la base de datos.
  3. Carga los roles asignados desde `UsuarioRol` y `Rol`.
  4. Si las credenciales son válidas, emite un token JWT y un Refresh Token.
- **Salidas:** En modo Web: Redirección a la página de inicio `/` con cookie HttpOnly configurada. En modo API: Objeto JSON `AuthResponse` con `accessToken`, `refreshToken`, `tokenType` y `expiresIn`.
- **Reglas de Negocio:** Contraseñas incorrectas redirigen a `/login?error=true` con mensaje amigable o código HTTP 401 Unauthorized.

#### RF-02: Gestión de Sesión basada en JWT y Cookies Seguras
- **Descripción:** La sesión de usuario debe gestionarse mediante tokens JWT (`accessToken`) generados con algoritmo HMAC-SHA256 con tiempo de expiración configurable.
- **Detalle Técnico:** 
  - El token se transporta preferentemente en una cookie HTTP-Only con bandera `SameSite=Lax` para mitigar ataques XSS y CSRF.
  - El filtro `JwtAuthenticationFilter` intercepta cada petición HTTP, extrae el token de la cabecera `Authorization: Bearer <token>` o de la cookie `accessToken`, valida la firma criptográfica y establece el `SecurityContextHolder`.

#### RF-03: Renovación de Token (Refresh Token)
- **Descripción:** Soporte para extender la sesión del usuario sin solicitar credenciales nuevamente mediante la rotación de un token de actualización persistido en la tabla `refresh_token`.
- **Entradas:** Token de refresco recibido por cabecera, cookie o cuerpo JSON.
- **Proceso:** Verifica que el token exista en base de datos, no esté expirado ni marcado como `revoked = true`. Emite un nuevo `accessToken`.

#### RF-04: Cierre de Sesión (Logout)
- **Descripción:** Permite al usuario finalizar su sesión activa en cualquier momento.
- **Proceso:** Limpia las cookies `accessToken` y `refreshToken` estableciendo su tiempo de vida en 0, invalida la sesión HTTP en el servidor, revoca los tokens en BD y redirige a `/login?logout=true`.

---

### 3.2 Módulo 2: Administración de Usuarios y Roles

#### RF-07 / RF-08 / RF-09 / RF-10: CRUD de Usuarios y Asignación de Roles
- **Descripción:** Gestión integral de los usuarios de la plataforma por parte de los administradores.
- **Roles Autorizados:** Exclusivo para el rol `ADMIN` (`ROLE_ADMIN`).
- **Funcionalidades:**
  - **Listar/Buscar:** Visualizar la lista completa de usuarios o filtrar por coincidencia de nombre.
  - **Crear:** Formulario para registrar nombre, email y contraseña. La contraseña se hashea automáticamente con `BCryptPasswordEncoder`.
  - **Editar:** Modificación de datos personales. Permite mantener la contraseña existente si el campo se deja vacío.
  - **Eliminar:** Supresión del registro con validación de dependencias asociadas.
- **Validaciones:** Formato de correo válido (`chk_email_format`), obligatoriedad de campos nombre y correo.

---

### 3.3 Módulo 3: Gestión de Propiedades e Inventario (Venta)

#### RF-11 / RF-12 / RF-13 / RF-14: Catálogo y Mantenimiento de Propiedades
- **Descripción:** Administración del inventario de bienes inmuebles en venta o renta.
- **Roles Autorizados:** `ADMIN`, `VENDEDOR`, `USER`. (Acceso denegado a `COMPRADOR`).
- **Funcionalidades:**
  - **Catálogo:** Visualización de fichas de propiedades incluyendo título, descripción, precio, ubicación, tipo y propietario asignado.
  - **Alta de Inmueble:** Registro con validación de precio positivo (`precio > 0`) y selección del usuario propietario.
  - **Detalle Estructural:** Gestión asociada de habitaciones, baños, metros cuadrados de terreno (`area > 0`) y metros construidos (`construidos`).
  - **Edición y Baja:** Actualización de datos comerciales y eliminación segura con cascada en `propiedad_detalle`.

---

### 3.4 Módulo 4: Gestión de Transacciones de Compra/Venta

#### RF-15 / RF-16 / RF-17: Registro y Control de Compraventa
- **Descripción:** Registro de transacciones formales de compra/venta entre clientes y vendedores.
- **Roles Autorizados:** `ADMIN`, `VENDEDOR`, `USER`.
- **Funcionalidades:**
  - **Registro de Venta:** Selección de la propiedad vendida, selección del comprador (`id_comprador`), vendedor asignado (`id_vendedor`) y precio final pactado (`precio_final`).
  - **Búsqueda y Auditoría:** Búsqueda dinámica por título de propiedad, nombre del comprador o vendedor.
  - **Edición y Anulación:** Modificación del precio o anulación de la transacción garantizando atomicidad transaccional `@Transactional`.

---

### 3.5 Módulo 5: Registro y Filtrado de Búsquedas

#### RF-18 / RF-19: Búsquedas de Inmuebles e Historial de Preferencias
- **Descripción:** Consulta dinámica de propiedades de acuerdo a parámetros específicos y almacenamiento de las preferencias de búsqueda.
- **Roles Autorizados:** `ADMIN`, `VENDEDOR`, `COMPRADOR`, `USER`.
- **Criterios de Filtrado:**
  - Tipo de propiedad (ej. Casa, Departamento, Local, Terreno, Oficina).
  - Rango de precios (`precioMin` y `precioMax`).
  - Ubicación geográfica / Zona (búsqueda textual con `LIKE %...%`).
- **Persistencia de Interés:** Cada consulta puede almacenarse en la tabla `busqueda` vinculada al usuario para alimentar el motor de reportes comerciales.

---

### 3.6 Módulo 6: Analítica y Reportes Comerciales

#### RF-20 a RF-23: Módulo de Reportes Estadísticos Especializados
- **Descripción:** Pantalla centralizada de métricas e inteligencia de negocio con 4 reportes estratégicos:
- **Roles Autorizados:** `ADMIN`, `VENDEDOR`, `USER`.
- **Detalle de los Reportes:**
  1. **Propiedades más buscadas (`ReporteMasBuscadasDTO`):** Agrupa el historial de búsquedas por tipo de inmueble, calcula el promedio de precio mínimo y máximo demandado, y lista las propiedades actualmente disponibles que satisfacen esa demanda.
  2. **Propiedades vendidas más rápido (`ReporteVendidasRapidoDTO`):** Analiza transacciones cerradas comparando el precio de lista original versus el precio final de venta, determinando la diferencia monetaria y el porcentaje de negociación logrado.
  3. **Propiedades con más tiempo en base de datos (`ReporteMasTiempoDTO`):** Detecta las propiedades registradas que aún no han sido vendidas, calculando su antigüedad y ordenándolas por prioridad de comercialización.
  4. **Propiedades más buscadas en renta (`ReporteRentaDTO`):** Analiza específicamente la demanda de alquiler para categorías clave (departamentos, oficinas, locales, casas) y sugiere inmuebles compatibles.

---

## 4. REQUERIMIENTOS NO FUNCIONALES (RNF)

### 4.1 Rendimiento y Escalabilidad (RNF-01)
- El sistema debe responder a las consultas estándar de catálogo y búsqueda en menos de 500 ms bajo condiciones normales de carga.
- La base de datos utiliza índices primarios y foráneos en todas las relaciones (`id_usuario`, `id_propiedad`, `id_rol`).
- La autenticación stateless mediante JWT minimiza el consumo de memoria en el servidor al evitar sesiones pesadas en la JVM.

### 4.2 Usabilidad y Diseño de Interfaz (RNF-02)
- Interfaz gráfica basada en **Bootstrap 5**, componentes responsivos, iconografía de **Bootstrap Icons** y hojas de estilo optimizadas (`mitema.css`).
- Compatibilidad garantizada para dispositivos móviles, tabletas y computadoras de escritorio.
- Integración de directivas Thymeleaf Security (`sec:authorize`) que adaptan la interfaz ocultando enlaces y botones a los que el usuario no tiene privilegios, previniendo frustración en el usuario.

### 4.3 Disponibilidad y Confiabilidad (RNF-03)
- Manejo transaccional `@Transactional` en las capas de servicio (`TransaccionService`, `PropiedadService`, `UsuarioService`) para asegurar atomicidad y consistencia (ACID).
- Puesta en marcha con mecanismos de inicialización segura `DataInitializer` y compatibilidad con bases de datos MySQL en producción y H2 en memoria para pruebas automáticas.

### 4.4 Mantenibilidad y Calidad de Código (RNF-04)
- Arquitectura desacoplada en 4 capas: **Controlador (Web/REST)** $\rightarrow$ **Servicio (Lógica de Negocio)** $\rightarrow$ **Repositorio (Spring Data JPA)** $\rightarrow$ **Modelo (Entidades / DTOs)**.
- Cobertura de pruebas unitarias y de integración automatizadas con **JUnit 5**, **Mockito** y **MockMvc** (74 pruebas ejecutadas con éxito: suites de autenticación, control de acceso por roles, repositorios y servicios).

---

## 5. APARTADO ESPECIAL DE SEGURIDAD Y FUNCIONALIDAD ALCANZADA

El sistema incorpora un robusto marco de seguridad de nivel empresarial basado en **Spring Security 6**, configurado de forma personalizada para cubrir tanto navegación web interactiva como consumo de servicios REST.

```
+-----------------------------------------------------------------------------------+
|                           ARQUITECTURA DE SEGURIDAD                               |
|                                                                                   |
|  [ Petición HTTP ] ---> [ JwtAuthenticationFilter ] ---> [ SecurityFilterChain ]  |
|                                |                                   |              |
|                     (Extrae Bearer / Cookie)               (Evalúa URL & Roles)   |
|                                |                                   |              |
|                     [ JwtService Validar ]                         |              |
|                                |                                   v              |
|                     [ SecurityContextHolder ]           [ Autorizado: Controller] |
|                                                                    |              |
|                                                         [ Denegado: CustomHandler]|
|                                                                    v              |
|                                                         [ Vista /error/403 ]      |
+-----------------------------------------------------------------------------------+
```

### 5.1 Matriz de Control de Acceso Basado en Roles (RBAC)

La siguiente matriz detalla de forma explícita los privilegios alcanzados por cada rol en el sistema:

| Módulo / Ruta | Descripción del Recurso | ADMIN | VENDEDOR | COMPRADOR | USER (General) | Anónimo |
| :--- | :--- | :---: | :---: | :---: | :---: | :---: |
| `/login`, `/auth/**` | Inicio de sesión y autenticación | ✅ Acceso | ✅ Acceso | ✅ Acceso | ✅ Acceso | ✅ Acceso |
| `/` (Inicio / Dashboard) | Tablero principal y resumen del sistema | ✅ Acceso | ✅ Acceso | ✅ Acceso | ✅ Acceso | ❌ Redirige Login |
| `/usuarios/**` | Gestión de usuarios (CRUD y roles) | ✅ **Total** | ❌ **403 Denegado** | ❌ **403 Denegado** | ❌ **403 Denegado** | ❌ Redirige Login |
| `/venta/**` | Catálogo y registro de propiedades | ✅ Acceso | ✅ **Acceso Total** | ❌ **403 Denegado** | ✅ Acceso | ❌ Redirige Login |
| `/compra/**` | Registro de transacciones comerciales | ✅ Acceso | ✅ **Acceso Total** | ❌ **403 Denegado** | ✅ Acceso | ❌ Redirige Login |
| `/busqueda/**` | Búsqueda y filtros avanzados | ✅ Acceso | ✅ Acceso | ✅ **Acceso Total** | ✅ Acceso | ❌ Redirige Login |
| `/reportes/**` | Analítica y métricas de mercado | ✅ Acceso | ✅ **Acceso Total** | ❌ **403 Denegado** | ✅ Acceso | ❌ Redirige Login |
| `/error/**` | Páginas de error 403, 404, 500 | ✅ Acceso | ✅ Acceso | ✅ Acceso | ✅ Acceso | ✅ Acceso |

### 5.2 Componentes de Seguridad Implementados

1. **`SecurityConfig`:**
   - Define el `SecurityFilterChain` con política `SessionCreationPolicy.STATELESS`.
   - Reglas de autorización granulares con `.requestMatchers()`, aplicando `hasRole("ADMIN")` y `hasAnyRole(...)`.
   - Protección CSRF configurada con repositorio de tokens en cookie (`CookieCsrfTokenRepository.withHttpOnlyFalse()`).
   - Deshabilitación de formularios nativos y Basic Auth para control total vía JWT y controladores propios.

2. **`JwtService` & `JwtAuthenticationFilter`:**
   - Creación y verificación de tokens JWT firmados con clave secreta criptográfica (algoritmo HMAC-SHA256).
   - Inyección automática de Claims de identidad, usuario y lista de autoridades/roles (`ROLE_ADMIN`, `ROLE_VENDEDOR`, `ROLE_COMPRADOR`).
   - Interceptación transparente de peticiones con extracción dual (Header `Authorization` o Cookie `accessToken`).

3. **`CustomPasswordEncoder`:**
   - Empleo de `BCryptPasswordEncoder` con factor de trabajo robusto, garantizando que ninguna contraseña se almacene en texto plano en la base de datos.

4. **`CustomAccessDeniedHandler`:**
   - Intercepta los intentos de violación de privilegios (HTTP 403 Forbidden).
   - Distingue el origen de la petición: para navegadores web realiza una redirección contextual a la vista `/error/403` con mensaje informativo, y para peticiones REST retorna una respuesta JSON estructurada con código 403.

5. **`CustomAuthenticationEntryPoint`:**
   - Controla peticiones no autenticadas (HTTP 401 Unauthorized), redirigiendo al formulario de `/login` o devolviendo JSON de error.

6. **`RefreshTokenService` & `RefreshTokenRepository`:**
   - Almacenamiento seguro de tokens de actualización con fecha de caducidad y marca de revocación para mitigar riesgos por robo de tokens.

7. **`DataInitializer`:**
   - Garantiza que al arrancar la aplicación existan siempre los roles estándar (`admin`, `vendedor`, `comprador`) y usuarios de prueba con contraseñas correctamente encriptadas.

---

## 6. MODELADO Y DIAGRAMAS DEL SISTEMA

### 6.1 Diagrama Entidad-Relación (E-R)

A continuación se presenta el modelo Entidad-Relación del sistema inmobiliario que describe las tablas, campos, tipos de datos, llaves primarias (PK), foráneas (FK) y cardinalidades:

```mermaid
erDiagram
    USUARIO ||--o{ USUARIO_ROL : "tiene asignados"
    ROL ||--o{ USUARIO_ROL : "pertenece a"
    USUARIO ||--o{ PROPIEDAD : "es propietario de"
    PROPIEDAD ||--|| PROPIEDAD_DETALLE : "posee características"
    PROPIEDAD ||--o{ TRANSACCION : "es objeto de"
    USUARIO ||--o{ TRANSACCION : "participa como comprador"
    USUARIO ||--o{ TRANSACCION : "participa como vendedor"
    USUARIO ||--o{ BUSQUEDA : "registra criterios de"
    USUARIO ||--o{ REFRESH_TOKEN : "posee tokens activos"

    USUARIO {
        int id_usuario PK
        varchar nombre
        varchar email
        varchar password
    }

    ROL {
        int id_rol PK
        varchar nombre
    }

    USUARIO_ROL {
        int id_usuario PK,FK
        int id_rol PK,FK
    }

    PROPIEDAD {
        int id_propiedad PK
        varchar tipo
        text titulo
        text descripcion
        decimal precio
        text ubicacion
        int id_usuario FK
    }

    PROPIEDAD_DETALLE {
        int id_propiedad_detalle PK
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
        decimal precio_final
    }

    BUSQUEDA {
        int id_busqueda PK
        int id_usuario FK
        varchar tipo_propiedad
        decimal precio_min
        decimal precio_max
        text ubicacion
    }

    REFRESH_TOKEN {
        bigint id PK
        varchar token
        int id_usuario FK
        varchar username
        timestamp expiry_date
        boolean revoked
    }
```

---

### 6.2 Diagrama de Casos de Uso del Sistema

El diagrama ilustra las interacciones de los distintos actores del sistema con los módulos funcionales:

```mermaid
flowchart LR
    %% Actores
    Admin((Administrador))
    Vendedor((Vendedor))
    Comprador((Comprador))
    Anonimo((Usuario No Autenticado))

    %% Casos de Uso - Autenticacion
    subgraph Seguridad [Módulo de Seguridad y Sesión]
        UC_Login([Iniciar Sesión / Login])
        UC_Logout([Cerrar Sesión / Logout])
        UC_Refresh([Renovar Token JWT])
    end

    %% Casos de Uso - Usuarios
    subgraph AdminUsuarios [Gestión de Usuarios]
        UC_CrudUsuarios([Administrar Usuarios y Roles])
    end

    %% Casos de Uso - Propiedades
    subgraph Inmuebles [Gestión Inmobiliaria]
        UC_CrudPropiedades([Publicar / Editar Inmueble])
        UC_ListarPropiedades([Consultar Catálogo de Venta])
    end

    %% Casos de Uso - Transacciones
    subgraph Ventas [Transacciones Comerciales]
        UC_RegistrarVenta([Registrar Transacción de Compra/Venta])
        UC_ConsultarCompras([Consultar Historial de Compras])
    end

    %% Casos de Uso - Busqueda
    subgraph Busquedas [Búsqueda y Exploración]
        UC_BuscarPropiedades([Búsqueda Avanzada Multicriterio])
        UC_GuardarBusqueda([Guardar Criterios de Interés])
    end

    %% Casos de Uso - Reportes
    subgraph Analitica [Analítica y Reportes]
        UC_VerReportes([Consultar Reportes Estadísticos])
    end

    %% Relaciones Anonimo
    Anonimo --> UC_Login

    %% Relaciones Comprador
    Comprador --> UC_Login
    Comprador --> UC_Logout
    Comprador --> UC_BuscarPropiedades
    Comprador --> UC_GuardarBusqueda

    %% Relaciones Vendedor
    Vendedor --> UC_Login
    Vendedor --> UC_Logout
    Vendedor --> UC_CrudPropiedades
    Vendedor --> UC_ListarPropiedades
    Vendedor --> UC_RegistrarVenta
    Vendedor --> UC_ConsultarCompras
    Vendedor --> UC_BuscarPropiedades
    Vendedor --> UC_VerReportes

    %% Relaciones Administrador
    Admin --> UC_Login
    Admin --> UC_Logout
    Admin --> UC_CrudUsuarios
    Admin --> UC_CrudPropiedades
    Admin --> UC_ListarPropiedades
    Admin --> UC_RegistrarVenta
    Admin --> UC_ConsultarCompras
    Admin --> UC_BuscarPropiedades
    Admin --> UC_VerReportes
```

---

### 6.3 Diagramas de Secuencia

#### Diagrama de Secuencia 1: Flujo de Autenticación Híbrida (Login)
Describe el proceso de autenticación, generación de JWT, almacenamiento en cookie y redirección al inicio:

```mermaid
sequenceDiagram
    autonumber
    actor Cliente as Usuario / Navegador
    participant AuthCtrl as AuthController
    participant AuthMgr as AuthenticationManager
    participant UserDetails as CustomUserDetailsService
    participant JwtSvc as JwtService
    participant CookieSvc as CookieService
    participant DB as Base de Datos

    Cliente->>AuthCtrl: POST /login (username, password)
    AuthCtrl->>AuthMgr: authenticate(UsernamePasswordAuthenticationToken)
    AuthMgr->>UserDetails: loadUserByUsername(username)
    UserDetails->>DB: findByNombre(username)
    DB-->>UserDetails: Retorna Usuario + Roles
    UserDetails-->>AuthMgr: UserDetails (con roles y hash BCrypt)
    AuthMgr-->>AuthCtrl: Authentication exitosa
    AuthCtrl->>JwtSvc: generateToken(UserDetails)
    JwtSvc-->>AuthCtrl: Token JWT firmado (HMAC-256)
    AuthCtrl->>CookieSvc: createAccessTokenCookie(jwtToken)
    CookieSvc-->>AuthCtrl: Set-Cookie: accessToken=...; HttpOnly; Path=/
    AuthCtrl-->>Cliente: HTTP 302 Redirección a "/" (con Cookie)
```

---

#### Diagrama de Secuencia 2: Flujo de Control de Acceso RBAC (Acceso Denegado 403)
Describe cómo el sistema protege una ruta reservada cuando un usuario con rol insuficiente (ej. `comprador` intentando ingresar a `/venta` o `/usuarios`) es interceptado:

```mermaid
sequenceDiagram
    autonumber
    actor Comprador as Usuario Comprador
    participant JwtFilter as JwtAuthenticationFilter
    participant SecChain as SecurityFilterChain
    participant DeniedHandler as CustomAccessDeniedHandler
    participant ErrorCtrl as CustomErrorController
    participant View as Vista 403.html

    Comprador->>SecChain: GET /venta (con Cookie JWT: Rol COMPRADOR)
    SecChain->>JwtFilter: Intercepta petición
    JwtFilter->>JwtFilter: Valida JWT y extrae rol 'COMPRADOR'
    JwtFilter->>SecChain: Establece SecurityContext (ROLE_COMPRADOR)
    SecChain->>SecChain: Evalúa regla: /venta/** requiere ADMIN o VENDEDOR
    SecChain->>DeniedHandler: AccessDeniedException (Permiso Insuficiente)
    DeniedHandler-->>Comprador: HTTP 302 Redirección a "/error/403"
    Comprador->>ErrorCtrl: GET /error/403
    ErrorCtrl-->>View: Renderiza plantilla de Acceso Denegado
    View-->>Comprador: Muestra interfaz 403 con alerta y botón de retorno
```

---

#### Diagrama de Secuencia 3: Flujo de Registro de Transacción de Compra
Describe la creación y guardado de una transacción de compraventa con validación de entidades:

```mermaid
sequenceDiagram
    autonumber
    actor Vendedor as Usuario Vendedor
    participant CompraCtrl as CompraController
    participant TransSvc as TransaccionService
    participant PropRepo as PropiedadRepository
    participant UserRepo as UsuarioRepository
    participant TransRepo as TransaccionRepository
    participant DB as Base de Datos

    Vendedor->>CompraCtrl: POST /compra/guardar (TransaccionDTO)
    CompraCtrl->>TransSvc: crear(transaccionDTO)
    TransSvc->>PropRepo: findById(propiedadId)
    PropRepo-->>TransSvc: Propiedad encontrada
    TransSvc->>UserRepo: findById(compradorId)
    UserRepo-->>TransSvc: Usuario Comprador encontrado
    TransSvc->>TransRepo: save(Transaccion)
    TransRepo->>DB: INSERT INTO transaccion (...)
    DB-->>TransRepo: Transacción guardada con ID
    TransRepo-->>TransSvc: Entidad Transaccion
    TransSvc-->>CompraCtrl: Confirmación de éxito
    CompraCtrl-->>Vendedor: HTTP 302 Redirige a /compra con FlashMessage
```

---

#### Diagrama de Secuencia 4: Flujo de Generación de Reportes y Analítica
Describe la consolidación de métricas en memoria / base de datos para la presentación del reporte estadístico:

```mermaid
sequenceDiagram
    autonumber
    actor Usuario as Administrador / Vendedor
    participant ReporteCtrl as ReporteController
    participant ReporteSvc as ReporteService
    participant BusqRepo as BusquedaRepository
    participant PropRepo as PropiedadRepository
    participant TransRepo as TransaccionRepository
    participant View as Vista reportes.html

    Usuario->>ReporteCtrl: GET /reportes?tipo=mas-buscadas
    ReporteCtrl->>ReporteSvc: obtenerPropiedadesMasBuscadas()
    ReporteSvc->>BusqRepo: findAll()
    ReporteSvc->>PropRepo: findAll()
    ReporteSvc->>ReporteSvc: Agrupa por tipo, promedia precios y asocia inmuebles
    ReporteCtrl->>ReporteSvc: obtenerVendidasMasRapido()
    ReporteSvc->>TransRepo: findAll()
    ReporteSvc->>ReporteSvc: Calcula diferencias de precio y % negociado
    ReporteCtrl->>ReporteSvc: obtenerMasTiempoEnBaseDatos()
    ReporteCtrl->>ReporteSvc: obtenerMasBuscadasEnRenta()
    ReporteCtrl-->>View: Envía modelos (masBuscadas, vendidasRapido, masTiempo, masRenta)
    View-->>Usuario: Despliega dashboards con tablas y pestañas interactivas
```

---

### 6.4 Diagrama de Arquitectura de Capas y Componentes

```mermaid
flowchart TD
    subgraph Frontend [Capa de Presentación - Web / UI]
        HTML[Plantillas Thymeleaf HTML5]
        CSS[Bootstrap 5 + mitema.css]
        SecTags[Thymeleaf Security sec:authorize]
    end

    subgraph SecurityLayer [Capa de Filtros y Seguridad]
        JwtFilter[JwtAuthenticationFilter]
        SecConfig[SecurityFilterChain & RBAC Rules]
        Denied[CustomAccessDeniedHandler]
        Entry[CustomAuthenticationEntryPoint]
    end

    subgraph Controllers [Capa de Controladores Spring MVC / REST]
        C_Auth[AuthController]
        C_User[UsuarioController]
        C_Venta[VentaController]
        C_Compra[CompraController]
        C_Busq[BusquedaController]
        C_Repo[ReporteController]
        C_Error[CustomErrorController]
    end

    subgraph Services [Capa de Lógica de Negocio]
        S_User[UsuarioService]
        S_Prop[PropiedadService]
        S_Trans[TransaccionService]
        S_Busq[BusquedaService]
        S_Repo[ReporteService]
        S_Jwt[JwtService / RefreshTokenService]
    end

    subgraph Repositories [Capa de Persistencia Spring Data JPA]
        R_User[UsuarioRepository / RolRepository]
        R_UserRol[UsuarioRolRepository]
        R_Prop[PropiedadRepository / PropiedadDetalleRepository]
        R_Trans[TransaccionRepository]
        R_Busq[BusquedaRepository]
        R_Token[RefreshTokenRepository]
    end

    subgraph Database [Capa de Datos Relacional]
        MySQL[(MySQL / H2 Database)]
    end

    Frontend --> SecurityLayer
    SecurityLayer --> Controllers
    Controllers --> Services
    Services --> Repositories
    Repositories --> Database
```

---

## 7. MATRIZ DE TRAZABILIDAD DE REQUERIMIENTOS

| ID Requerimiento | Componente Controlador | Servicio Asociado | Repositorio JPA | Vista HTML / Endpoint | Suite de Prueba Asociada |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **RF-01, RF-02, RF-04** | `AuthController` | `JwtService`, `CustomUserDetailsService` | `UsuarioRepository`, `RolRepository` | `login.html`, `/auth/**` | `SecurityLoginTest`, `AuthIntegrationTest` |
| **RF-03** | `AuthController` | `RefreshTokenService` | `RefreshTokenRepository` | `/auth/refresh` | `RefreshTokenServiceTest` |
| **RF-05, RF-06** | `SecurityConfig` | Spring Security Filter Chain | `UsuarioRolRepository` | `plantilla.html`, `inicio.html` | `UserRoleAuthorizationTest` |
| **RF-07 a RF-10** | `UsuarioController` | `UsuarioService` | `UsuarioRepository`, `RolRepository` | `usuarios.html` | `UsuarioServiceTest` |
| **RF-11 a RF-14** | `VentaController` | `PropiedadService` | `PropiedadRepository`, `PropiedadDetalleRepository` | `venta.html` | `PropiedadServiceTest` |
| **RF-15 a RF-17** | `CompraController` | `TransaccionService` | `TransaccionRepository` | `compra.html` | `TransaccionServiceTest` |
| **RF-18, RF-19** | `BusquedaController`| `BusquedaService` | `BusquedaRepository` | `busqueda.html` | `BienesRaicesApplicationTests` |
| **RF-20 a RF-23** | `ReporteController` | `ReporteService` | `PropiedadRepository`, `BusquedaRepository`, `TransaccionRepository` | `reportes.html` | `ReporteServiceTest` |
| **RF-24** | `CustomErrorController`| `CustomAccessDeniedHandler` | N/A | `403.html`, `404.html`, `500.html` | `UserRoleAuthorizationTest` |
| **RF-25** | `DataInitializer` | `CommandLineRunner` | `UsuarioRepository`, `RolRepository` | Configuración al arranque | `UserRoleAuthorizationTest` |

---

## 8. CONCLUSIONES Y VALIDACIÓN FINAL

El documento de especificación formaliza todas las capacidades desarrolladas para el **Sistema de Gestión Inmobiliaria "Bienes Raíces"**. La arquitectura resultante es modular, escalable y robusta, cumpliendo rigurosamente los estándares de la ingeniería de software:
1. **Separación de Responsabilidades:** Arquitectura limpia en capas con DTOs, validaciones con Bean Validation y servicios desacoplados.
2. **Seguridad Avanzada:** Esquema RBAC estricto que restringe el acceso de usuarios según su perfil de negocio (`ADMIN`, `VENDEDOR`, `COMPRADOR`), soportado por JWT y cookies seguras.
3. **Calidad Verificada:** 74 pruebas automatizadas con JUnit 5 garantizan el correcto funcionamiento de cada componente y la integridad del sistema ante modificaciones futuras.
