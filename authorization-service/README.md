# Authorization Service

Microservicio de autenticación y autorización construido con **Java 21 + Spring Boot 3.3 + PostgreSQL 14 + Apache Kafka**, siguiendo los principios de **Arquitectura Hexagonal y Clean Architecture**.

---

## 📐 Arquitectura

```
authorization-service/
├── common/
│   ├── common-domain          # Entidades base, Value Objects, DomainEvent (sin Spring)
│   └── common-application     # ErrorDTO, GlobalExceptionHandler
│
├── infrastructure/
│   ├── docker-compose/        # PostgreSQL + Zookeeper + Kafka
│   ├── kafka/
│   │   ├── kafka-config-data  # KafkaConfigData, KafkaProducerConfigData, KafkaConsumerConfigData
│   │   ├── kafka-producer     # KafkaProducerConfig + KafkaProducer<K,V>
│   │   └── kafka-consumer     # KafkaConsumerConfig (estructura base)
│   ├── outbox/                # OutboxStatus enum, OutboxScheduler interface
│   └── saga/                  # SagaStatus enum, SagaStep<T>, SagaConstants
│
├── authorization-domain/
│   ├── authorization-domain-core          # Entidades, Eventos, Value Objects, DomainService
│   └── authorization-application-service # Puertos I/O, DTOs, Mapper, Outbox, Schedulers
│
├── authorization-dataaccess/  # Adaptadores JPA (Hibernate + PostgreSQL)
├── authorization-messaging/   # Adaptador Kafka (Avro sin Schema Registry)
├── authorization-application/ # REST Controller, JWT Filter, Spring Security
└── authorization-container/   # Main class, BeanConfig, application.yml, schema.sql
```

### Flujo del Outbox Pattern
```
POST /register
    │
    ├─► UserRepository.save(user)          ─┐
    └─► OutboxRepository.save(outboxMsg)   ─┘  (misma transacción)
                                               │
    [Scheduler cada 2s]                        │
    AuthorizationOutboxScheduler               │
        └─► KafkaProducer.send()          ◄───┘
                └─► OutboxStatus = COMPLETED

    [Cleaner cada 10min]
    AuthorizationOutboxCleanerScheduler
        └─► DELETE WHERE status IN (COMPLETED, FAILED)
```

---

## 🛠️ Prerrequisitos

| Herramienta | Versión mínima |
|-------------|----------------|
| Java JDK    | 21             |
| Maven       | 3.9+           |
| Docker      | 24+            |
| Docker Compose | 2.x         |
| OpenSSL     | cualquiera     |

---

## 🚀 Arranque rápido

### 1. Clonar y generar claves RSA

```bash
git clone <repo-url>
cd authorization-service

# Generar claves RSA (requiere openssl)
chmod +x generate-keys.sh
./generate-keys.sh
```

Las claves se generan en:
```
authorization-container/src/main/resources/keys/
  ├── private.pem   ← clave privada PKCS8 (NUNCA subir a git)
  └── public.pem    ← clave pública X509
```

### 2. Levantar infraestructura con Docker

```bash
cd infrastructure/docker-compose

# Levantar PostgreSQL + Zookeeper + Kafka + crear topics
docker-compose up -d

# Verificar que todo está healthy
docker-compose ps
```

Esperar hasta que todos los servicios estén `healthy`:
- `auth-postgres` → puerto 5432
- `auth-kafka`    → puertos 9092 / 29092
- `auth-init-kafka` → crea el topic `authorization-events` (3 particiones)

### 3. Compilar el proyecto

```bash
cd ../../   # volver a la raíz del proyecto

mvn clean install -DskipTests
```

> El plugin `avro-maven-plugin` genera automáticamente `UserCreatedAvroModel.java`
> desde `authorization-messaging/src/main/avro/user-created.avsc` durante `generate-sources`.

### 4. Ejecutar el servicio

```bash
cd authorization-container
mvn spring-boot:run
```

O bien con el JAR:
```bash
java -jar authorization-container/target/authorization-container-1.0.0-SNAPSHOT.jar
```

El servicio arranca en **http://localhost:8080**

---

## 📡 Endpoints REST

### Registro
```http
POST /api/v1/auth/register
Content-Type: application/json

{
  "firstName": "John",
  "lastName":  "Doe",
  "email":     "john.doe@example.com",
  "password":  "MySecure@123"
}
```

**Respuesta 201 Created:**
```json
{
  "userId":    "550e8400-e29b-41d4-a716-446655440000",
  "email":     "john.doe@example.com",
  "firstName": "John",
  "lastName":  "Doe",
  "role":      "USER",
  "message":   "User registered successfully. Account is pending activation."
}
```

---

### Login
```http
POST /api/v1/auth/login
Content-Type: application/json

{
  "email":    "john.doe@example.com",
  "password": "MySecure@123"
}
```

**Respuesta 200 OK:**
```json
{
  "accessToken": "eyJhbGciOiJSUzI1NiJ9...",
  "tokenType":   "Bearer",
  "expiresIn":   900,
  "email":       "john.doe@example.com",
  "role":        "USER"
}
```
> El **Refresh Token** se devuelve en una cookie HTTP-Only `refreshToken`.

---

### Logout
```http
POST /api/v1/auth/logout
Authorization: Bearer <accessToken>
Cookie: refreshToken=<refreshToken>
```

**Respuesta 204 No Content**
- El Refresh Token se elimina de la BD.
- El JTI del Access Token se añade a la tabla `revoked_tokens` (blacklist).

---

### Refresh
```http
POST /api/v1/auth/refresh
Cookie: refreshToken=<refreshToken>
```

**Respuesta 200 OK:**
```json
{
  "accessToken": "eyJhbGciOiJSUzI1NiJ9...",
  "tokenType":   "Bearer",
  "expiresIn":   900
}
```

---

### JWKS (clave pública RSA)
```http
GET /.well-known/jwks.json
```

**Respuesta 200 OK:**
```json
{
  "keys": [{
    "kty": "RSA",
    "use": "sig",
    "alg": "RS256",
    "n":   "...",
    "e":   "AQAB"
  }]
}
```

---

## 🔐 Seguridad

| Mecanismo              | Detalle                                                     |
|------------------------|-------------------------------------------------------------|
| Algoritmo JWT          | RS256 (RSA 2048-bit, claves asimétricas)                    |
| Access Token TTL       | 15 minutos                                                  |
| Refresh Token TTL      | 7 días                                                      |
| Refresh Token storage  | Tabla `refresh_tokens` en PostgreSQL                        |
| Blacklist              | Tabla `revoked_tokens` — indexada por JTI                   |
| Password hashing       | BCrypt con factor 12                                        |
| Cookie Refresh Token   | HTTP-Only + Secure + SameSite                               |
| CSRF                   | Deshabilitado (API stateless)                               |

---

## ⚙️ Configuración (`application.yml`)

| Propiedad | Valor por defecto | Descripción |
|-----------|-------------------|-------------|
| `jwt.access-token-expiration-seconds` | `900` | TTL del Access Token |
| `jwt.refresh-token-expiration-days`   | `7`   | TTL del Refresh Token |
| `jwt.refresh-token-cookie-name`       | `refreshToken` | Nombre de la cookie |
| `authorization.outbox.scheduler.fixed-delay` | `2000` | ms entre polling del outbox |
| `authorization.outbox.cleaner.fixed-delay`   | `600000` | ms entre limpiezas |
| `kafka-config.bootstrap-servers`     | `localhost:29092` | Broker Kafka |
| `kafka-config.authorization-events-topic-name` | `authorization-events` | Topic de eventos |

---

## 🧪 Tests

```bash
# Ejecutar tests del módulo domain-core (sin Spring)
mvn test -pl authorization-domain/authorization-domain-core

# Ejecutar todos los tests
mvn test
```

### Tests incluidos (`AuthorizationDomainServiceTest`)
- ✅ Registro válido → `UserCreatedEvent` raised
- ✅ Registro con email nulo → `AuthorizationDomainException`
- ✅ Refresh token válido (no expirado) → sin excepción
- ✅ Refresh token expirado → `AuthorizationDomainException`
- ✅ Refresh token nulo → `AuthorizationDomainException`
- ✅ Creación de `RevokedToken` correcta
- ✅ JTI vacío → `AuthorizationDomainException`
- ✅ `Email.of()` normaliza a minúsculas
- ✅ `Email.of()` lanza excepción con formato inválido

---

## 🐳 Docker Compose — Servicios

| Servicio        | Puerto host | Descripción                        |
|-----------------|-------------|------------------------------------|
| `auth-postgres` | `5432`      | PostgreSQL 14 — base de datos      |
| `auth-zookeeper`| `2181`      | Coordinador Kafka                  |
| `auth-kafka`    | `29092`     | Broker Kafka (acceso externo)      |
| `auth-kafka`    | `9092`      | Broker Kafka (acceso interno)      |
| `auth-init-kafka`| —          | Job único que crea el topic        |

---

## 📂 Base de datos

### Tablas creadas por `schema.sql`

| Tabla                   | Descripción                                       |
|-------------------------|---------------------------------------------------|
| `users`                 | Usuarios registrados                              |
| `refresh_tokens`        | Tokens de refresco activos (1 por usuario)        |
| `revoked_tokens`        | Blacklist de JTIs de Access Tokens revocados      |
| `authorization_outbox`  | Outbox para publicación de eventos en Kafka       |

---

## 🗂️ Estructura de paquetes completa

```
com.banking.system
├── common.domain
│   ├── entity        (BaseEntity, AggregateRoot)
│   ├── event         (DomainEvent<T>)
│   ├── exception     (DomainException)
│   └── valueobject   (BaseId<T>, UserId)
├── common.application
│   ├── exception     (ErrorDTO)
│   └── handler       (GlobalExceptionHandler)
├── outbox.model      (OutboxStatus)
├── outbox.scheduler  (OutboxScheduler)
├── saga              (SagaStatus, SagaStep<T>, SagaConstants)
├── kafka
│   ├── config.data   (KafkaConfigData, KafkaProducerConfigData, KafkaConsumerConfigData)
│   └── producer      (KafkaProducerConfig, KafkaProducer<K,V>)
└── authorization
    ├── domain
    │   ├── entity        (User, RefreshToken, RevokedToken)
    │   ├── event         (UserCreatedEvent, UserDeletedEvent, UserLoggedInEvent, ...)
    │   ├── exception     (AuthorizationDomainException, AuthorizationNotFoundException)
    │   ├── service       (AuthorizationDomainService, AuthorizationDomainServiceImpl)
    │   └── valueobject   (Email, EncryptedPassword, TokenId, UserRole)
    ├── application.service
    │   ├── dto           (RegisterRequest, LoginRequest, RegisterResponse, LoginResponse, ...)
    │   ├── helper        (AuthorizationOutboxHelper)
    │   ├── mapper        (AuthorizationDomainMapper)
    │   ├── outbox        (AuthorizationOutboxMessage, AuthorizationCreatedEventPayload)
    │   ├── outbox.scheduler (AuthorizationOutboxScheduler, AuthorizationOutboxCleanerScheduler)
    │   └── port          (UserRepository, RefreshTokenRepository, RevokedTokenRepository, ...)
    ├── dataaccess
    │   ├── adapter       (UserRepositoryAdapter, RefreshTokenRepositoryAdapter, ...)
    │   ├── entity        (UserJpaEntity, RefreshTokenJpaEntity, ...)
    │   ├── mapper        (DataAccessMapper)
    │   └── repository    (UserJpaRepository, RefreshTokenJpaRepository, ...)
    ├── messaging
    │   ├── mapper        (MessagingMapper)
    │   └── publisher     (UserCreatedEventKafkaPublisher)
    ├── application
    │   ├── rest          (AuthorizationController, AuthorizationGlobalExceptionHandler)
    │   └── security
    │       ├── config    (JwtProperties, JwtService, SecurityConfig)
    │       └── filter    (JwtAuthenticationFilter)
    └── container
        ├── AuthorizationServiceApplication
        └── config        (BeanConfiguration)
```

---

## 🤝 Contribución

1. Crear rama desde `main`: `git checkout -b feature/mi-feature`
2. Implementar con tests unitarios
3. `mvn verify` debe pasar sin errores
4. Abrir Pull Request con descripción del cambio
