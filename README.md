# 🛡️ Spring IP Gatekeeper

Zero-Trust IP Whitelist & Security Gateway desarrollado con **Spring Boot (Java 8)** y **Clean Architecture**.

Provee filtrado de seguridad por lista blanca de direcciones IP (estáticas y dinámicas), autenticación fallback con **JWT**, control de tráfico por **Rate Limiting (Bucket4j)** y un panel exclusivo de administración sin botones públicos.

---

## 🚀 Características Principales

1. **Clean Architecture & Clean Code:**
   * **Domain:** Reglas de negocio puras, modelos y contratos de puertos (`IpAccessValidatorPort`, `IpManagementPort`, `TokenProviderPort`, `RateLimiterPort`, `UserRepositoryPort`).
   * **Application:** Casos de uso desacoplados (`GreetUserUseCase`, `RequestAccessUseCase`, `AdminIpManagementUseCase`, `AdminUserManagementUseCase`).
   * **Infrastructure:** Filtros Spring Security, adaptadores de infraestructura (`Bucket4j`, `JJWT`, `ConcurrentHashMap`) y controladores REST.

2. **Control Perimetral por IP (Zero-Trust):**
   * Configuración de IPs permitidas fijas y rangos CIDR en `application.properties`.
   * **Gestión Dinámica:** El administrador puede otorgar pases temporales (1 hora, 8 horas, 1 día, 1 semana) o permanentes en caliente sin reiniciar la aplicación.
   * **Bloqueo directo:** Capacidad de bloquear IPs sospechosas al instante.

3. **Flujo Inteligente para el Usuario (`/`):**
   * **IP Reconocida:** Acceso inmediato al portal sin necesidad de inicio de sesión.
   * **IP No Reconocida (Gatekeeper):** Presenta una ventana previa con dos opciones:
     1. **Solicitar Acceso al Admin:** Envía nombre y justificación. Aplica protección contra spam con un **cooldown de 5 minutos** entre solicitudes por IP.
     2. **Entrar por Login:** Si ya tiene credenciales en el sistema, puede autenticarse con usuario y contraseña (emite token JWT y desbloquea el portal).

4. **Panel Exclusivo de Administración (`/admin`):**
   * **Sin enlaces visibles:** No existe ningún botón público para acceder a la consola. Solo se accede por URL directa.
   * **Protección Estricta por IP:** Solo las IPs listadas en `security.admin.allowed-ips` pueden visualizar o interactuar con el panel (`HTTP 403 Forbidden` para cualquier otra IP).
   * **Monitoreo en Tiempo Real:** Auditoría de IPs conectadas, historial de rutas visitadas y timestamps.
   * **Gestión de Tokens JWT:** Listado de tokens emitidos por usuario con opción de revocación inmediata (individual o por usuario).
   * **Alta de Usuarios:** Creación dinámica de nuevos usuarios y asignación de roles (`ROLE_USER`, `ROLE_ADMIN`).

5. **Rate Limiting con Bucket4j:**
   * Límite de peticiones configurable por ventana de tiempo en `application.properties`.
   * Expone cabeceras HTTP estándar: `X-Rate-Limit-Limit`, `X-Rate-Limit-Remaining` y `Retry-After`.
   * Retorna `HTTP 429 Too Many Requests` cuando se excede la cuota.

6. **Frontend Modular con Bootstrap 5 & jQuery:**
   * Código organizado mediante **ES Modules** (`import` / `export`), separando la capa de llamadas a la red (`*-api.js`) y la capa visual de interfaz (`*-ui.js`).

---

## 🛠️ Tecnologías Empleadas

* **Java:** 8 (1.8)
* **Framework:** Spring Boot 2.7.18
* **Seguridad:** Spring Security
* **Tokens:** JJWT (Java JWT 0.11.5)
* **Rate Limiting:** Bucket4j 7.6.0
* **Frontend:** HTML5, CSS3, Bootstrap 5.3, Bootstrap Icons, jQuery 3.7 (ES Modules)
* **Testing:** JUnit 5, MockMvc

---

## ⚙️ Configuración (`application.properties`)

```properties
server.port=8080

# 1. IP Whitelist General
security.ip-whitelist.enabled=true
security.ip-whitelist.allowed-ips=127.0.0.1,0:0:0:0:0:0:0:1,::1,192.168.1.100
security.ip-whitelist.protected-paths=/api/protected/**,/api/greeting/**
security.ip-whitelist.trust-forwarded-header=true

# 2. Panel de Administración
security.admin.allowed-ips=127.0.0.1,0:0:0:0:0:0:0:1,::1
security.admin.path-pattern=/admin/**,/api/admin/**
security.admin.access-request-cooldown-minutes=5

# 3. JWT
security.jwt.secret=MiClaveSecretaSuperSeguraParaGroogy2026ConMasDe32Caracteres!
security.jwt.expiration-ms=3600000

# 4. Rate Limiting
security.rate-limit.enabled=true
security.rate-limit.capacity=5
security.rate-limit.refill-tokens=5
security.rate-limit.refill-period-seconds=60
security.rate-limit.protected-paths=/api/protected/**,/api/greeting/**
```

---

## 📦 Ejecución del Proyecto

### Requisitos
* JDK 8 (o superior configurado con compatibilidad 1.8)
* Maven 3.6+

### Comandos

```bash
# Clonar el repositorio
git clone https://github.com/Nestor-DS/spring-ip-gatekeeper.git
cd spring-ip-gatekeeper

# Compilar y ejecutar
./mvnw clean spring-boot:run
```

---

## 🧪 Credenciales Demo de Prueba

| Usuario | Contraseña | Roles |
| :--- | :--- | :--- |
| `admin` | `admin123` | `ROLE_ADMIN`, `ROLE_USER` |
| `developer` | `dev123` | `ROLE_USER` |

---

## 🌐 URLs de Acceso

* **Portal de Usuario:** [http://localhost:8080/](http://localhost:8080/)
* **Consola de Administración:** [http://localhost:8080/admin](http://localhost:8080/admin) *(Solo visible desde IPs autorizadas para admin)*

---

## 📄 Licencia

Este proyecto está bajo la Licencia MIT.
