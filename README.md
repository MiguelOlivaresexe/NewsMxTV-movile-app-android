# News MX TV

Plataforma de noticias compuesta por una API REST y una aplicacion movil nativa para Android. El backend esta construido con NestJS y la app con Kotlin/Jetpack Compose.

---

## Tabla de Contenidos

1. [Arquitectura](#arquitectura)
2. [Stack Tecnologico](#stack-tecnologico)
3. [Estructura del Proyecto](#estructura-del-proyecto)
4. [Backend](#backend)
   - [Requisitos Previos](#requisitos-previos-backend)
   - [Instalacion](#instalacion-backend)
   - [Variables de Entorno](#variables-de-entorno)
   - [Base de Datos](#base-de-datos)
   - [Ejecucion](#ejecucion-backend)
   - [Docker](#docker)
   - [Documentacion de la API](#documentacion-de-la-api)
   - [Modulos](#modulos)
   - [Esquema de Base de Datos](#esquema-de-base-de-datos)
5. [Android](#android)
   - [Requisitos Previos](#requisitos-previos-android)
   - [Configuracion](#configuracion-android)
   - [Ejecucion](#ejecucion-android)
   - [Arquitectura de la App](#arquitectura-de-la-app)
6. [Push Notifications](#push-notifications)
7. [Licencia](#licencia)

---

## Arquitectura

```
Cliente Android (Kotlin)
         |
         | HTTPS / REST
         v
    API REST (NestJS)
    /       |       \
PostgreSQL  Redis  Firebase Cloud Messaging
(Supabase)
```

- El cliente Android consume la API REST mediante Retrofit.
- La API utiliza PostgreSQL como base de datos principal (Supabase en produccion, Docker en desarrollo).
- Redis se emplea como capa de cache y para rate limiting.
- Firebase Cloud Messaging gestiona las notificaciones push.

---

## Stack Tecnologico

### Backend

| Componente         | Tecnologia                            |
|--------------------|---------------------------------------|
| Framework          | NestJS 10.4 (TypeScript)              |
| ORM                | Prisma 5.20                           |
| Base de datos      | PostgreSQL 16                         |
| Cache              | Redis 7 (ioredis)                     |
| Autenticacion      | JWT (access + refresh tokens), Passport |
| Notificaciones     | Firebase Admin SDK 12                 |
| Documentacion API  | Swagger (OpenAPI)                     |
| Contenedores       | Docker, Docker Compose                |
| Runtime            | Node.js 20                            |

### Android

| Componente           | Tecnologia                           |
|----------------------|--------------------------------------|
| Lenguaje             | Kotlin 1.9.22                        |
| UI                   | Jetpack Compose (Material 3)         |
| Inyeccion de dep.    | Hilt (Dagger) 2.50                   |
| Networking           | Retrofit 2.9 + OkHttp 4.12          |
| Serializacion        | KotlinX Serialization 1.6.2         |
| Imagenes             | Coil Compose 2.5                     |
| Navegacion           | Navigation Compose 2.7.6            |
| Almacenamiento seguro| EncryptedSharedPreferences           |
| Push Notifications   | Firebase Messaging                   |
| Min SDK              | 26 (Android 8.0)                     |
| Target SDK           | 34 (Android 14)                      |

---

## Estructura del Proyecto

```
news_mx_tv_mobile_app_android/
|
|-- backend/
|   |-- prisma/
|   |   |-- schema.prisma          # Esquema de base de datos
|   |   |-- seed.ts                # Datos iniciales
|   |-- src/
|   |   |-- main.ts                # Punto de entrada
|   |   |-- app.module.ts          # Modulo raiz
|   |   |-- config/                # Configuracion (env, Redis)
|   |   |-- common/                # Guards, filtros, interceptores, decoradores
|   |   |-- modules/
|   |       |-- auth/              # Autenticacion (login, registro, refresh)
|   |       |-- users/             # Perfiles de usuario
|   |       |-- news/              # Articulos (CRUD, busqueda, paginacion)
|   |       |-- categories/        # Categorias
|   |       |-- bookmarks/         # Marcadores
|   |       |-- notifications/     # Push notifications (FCM)
|   |       |-- prisma/            # Servicio Prisma (global)
|   |       |-- redis/             # Servicio Redis (global)
|   |-- docker-compose.yml
|   |-- Dockerfile
|   |-- package.json
|   |-- tsconfig.json
|
|-- android/
|   |-- app/
|   |   |-- src/main/java/com/newsmxtv/app/
|   |   |   |-- MainActivity.kt
|   |   |   |-- NewsMxTvApp.kt
|   |   |   |-- data/
|   |   |   |   |-- local/        # TokenStorage (EncryptedSharedPreferences)
|   |   |   |   |-- model/        # DTOs (Auth, News, API responses)
|   |   |   |   |-- remote/       # APIs Retrofit (Auth, News, Categories, etc.)
|   |   |   |   |-- repository/   # Repositorios (patron Repository)
|   |   |   |-- di/               # Modulos Hilt (Network, Repository)
|   |   |   |-- fcm/              # Servicio Firebase Messaging
|   |   |   |-- ui/
|   |   |       |-- auth/         # Login, Registro
|   |   |       |-- home/         # Feed de noticias
|   |   |       |-- detail/       # Detalle de articulo
|   |   |       |-- search/       # Busqueda
|   |   |       |-- bookmarks/    # Articulos guardados
|   |   |       |-- profile/      # Perfil de usuario
|   |   |       |-- navigation/   # NavHost, rutas, bottom navigation
|   |   |       |-- theme/        # Material 3 theme
|   |-- build.gradle.kts
|   |-- settings.gradle.kts
```

---

## Backend

### Requisitos Previos (Backend)

- Node.js 20 o superior
- npm 9 o superior
- Docker y Docker Compose (para desarrollo local)
- Cuenta de Supabase (para produccion)
- Proyecto de Firebase (para notificaciones push)

### Instalacion (Backend)

```bash
cd backend
npm install
npx prisma generate
```

### Variables de Entorno

Crear un archivo `.env` en `backend/` basado en `.env.example`:

```
# Aplicacion
NODE_ENV=development
PORT=3000
CORS_ORIGINS=http://localhost:3000,http://localhost:8080

# Base de Datos
DATABASE_URL=postgresql://postgres:postgres@localhost:5432/news_mx_tv

# Redis
REDIS_HOST=localhost
REDIS_PORT=6379
REDIS_PASSWORD=

# JWT
JWT_SECRET=cambiar-en-produccion
JWT_ACCESS_EXPIRES_IN=15m
JWT_REFRESH_EXPIRES_IN=7d

# Rate Limiting
RATE_LIMIT_WINDOW_SECONDS=60
RATE_LIMIT_MAX_REQUESTS=100

# Firebase (Push Notifications)
FIREBASE_PROJECT_ID=
FIREBASE_CLIENT_EMAIL=
FIREBASE_PRIVATE_KEY=
```

### Base de Datos

Iniciar los servicios de infraestructura con Docker y ejecutar las migraciones:

```bash
npm run docker:up
npx prisma migrate dev
npm run prisma:seed
```

Para explorar la base de datos visualmente:

```bash
npx prisma studio
```

### Ejecucion (Backend)

```bash
# Desarrollo (hot reload)
npm run start:dev

# Produccion
npm run build
npm run start:prod
```

El servidor inicia en `http://localhost:3000` con el prefijo `/api/v1`.

### Docker

Para ejecutar todo el stack (PostgreSQL + Redis + API) con Docker Compose:

```bash
docker-compose up -d
```

Servicios expuestos:

| Servicio   | Puerto |
|------------|--------|
| API        | 3000   |
| PostgreSQL | 5432   |
| Redis      | 6379   |

### Documentacion de la API

En modo desarrollo, Swagger esta disponible en:

```
http://localhost:3000/api/docs
```

### Modulos

| Modulo          | Descripcion                                                       |
|-----------------|-------------------------------------------------------------------|
| Auth            | Registro, login, refresh token (con rotacion), logout, logout-all |
| Users           | Consulta y actualizacion de perfil                                |
| News            | CRUD de articulos, busqueda full-text, paginacion, conteo de vistas |
| Categories      | CRUD de categorias con slug automatico                            |
| Bookmarks       | Toggle de marcadores, listado paginado por usuario                |
| Notifications   | Registro de dispositivos FCM, envio a usuario/topic/broadcast     |
| Prisma          | Servicio global de acceso a base de datos                         |
| Redis           | Cache (get/set/getOrSet), rate limiting, invalidacion por patron  |

### Seguridad

- Passwords hasheados con bcrypt (12 rounds)
- Tokens de sesion almacenados como hash SHA-256
- Rotacion de refresh tokens en cada uso
- Rate limiting por IP en endpoints de autenticacion
- Helmet para headers HTTP de seguridad
- CORS configurable
- Roles (USER, EDITOR, ADMIN) con guards por endpoint
- Validacion de DTOs con class-validator (whitelist, forbidNonWhitelisted)

### Cache (Redis)

| Recurso        | TTL     |
|----------------|---------|
| Breaking news  | 1 min   |
| Featured news  | 5 min   |
| Lista articulos| 5 min   |
| Articulo       | 10 min  |
| Perfil usuario | 15 min  |
| Categorias     | 1 hora  |
| Bookmarks      | 5 min   |

### Esquema de Base de Datos

| Tabla          | Campos principales                                                |
|----------------|-------------------------------------------------------------------|
| users          | id, email, password_hash, role, is_active                         |
| profiles       | user_id, display_name, avatar_url, bio                            |
| sessions       | user_id, token_hash, device_info, ip_address, expires_at          |
| categories     | name, slug, description, icon_url, is_active, sort_order          |
| articles       | title, slug, summary, content, image_url, video_url, source, author_id, category_id, is_published, is_featured, is_breaking, view_count |
| bookmarks      | user_id, article_id (unique constraint)                           |
| device_tokens  | user_id, token, platform, is_active                               |

---

## Android

### Requisitos Previos (Android)

- Android Studio Hedgehog (2023.1.1) o superior
- JDK 17
- Android SDK 34
- Archivo `google-services.json` de Firebase en `android/app/`

### Configuracion (Android)

1. Clonar el repositorio.
2. Abrir la carpeta `android/` en Android Studio.
3. Colocar el archivo `google-services.json` de Firebase en `android/app/`.
4. Sincronizar Gradle.
5. En modo debug, la API apunta a `http://10.0.2.2:3000/api/v1` (localhost del emulador). Para dispositivo fisico, modificar `API_BASE_URL` en `app/build.gradle.kts`.

### Ejecucion (Android)

1. Asegurarse de que el backend este corriendo (ver seccion Backend).
2. Ejecutar la app desde Android Studio en un emulador o dispositivo fisico.

### Arquitectura de la App

La aplicacion sigue el patron MVVM con Repository:

```
UI (Compose Screens)
      |
  ViewModel (StateFlow)
      |
  Repository
      |
  API (Retrofit) / Local (EncryptedSharedPreferences)
```

**Pantallas:**

| Pantalla        | Descripcion                                                   |
|-----------------|---------------------------------------------------------------|
| Login           | Autenticacion con email y contrasena                          |
| Registro        | Creacion de cuenta con validacion local                       |
| Home            | Feed con breaking news (carousel), categorias (chips) y lista de articulos con paginacion infinita |
| Detalle         | Vista completa del articulo con imagen, autor, contenido y boton de bookmark |
| Busqueda        | Busqueda full-text con debounce (400ms)                       |
| Guardados       | Lista de articulos marcados con opcion de quitar              |
| Perfil          | Visualizacion y edicion de nombre y bio                       |

**Navegacion:**

- Bottom Navigation Bar con 4 tabs: Inicio, Buscar, Guardados, Perfil
- Navegacion a detalle de articulo desde cualquier pantalla
- Redireccion automatica segun estado de autenticacion
- Deep link desde notificaciones push hacia articulos especificos

**Seguridad en cliente:**

- Tokens almacenados en EncryptedSharedPreferences (AES-256)
- Interceptor OkHttp que inyecta Bearer token automaticamente
- Refresh automatico en respuestas 401
- Limpieza de sesion en logout

---

## Push Notifications

Para habilitar notificaciones push:

1. Crear un proyecto en Firebase Console.
2. Agregar una app Android con el package name `com.newsmxtv.app`.
3. Descargar `google-services.json` y colocarlo en `android/app/`.
4. En Firebase Console, generar una clave privada del service account (Configuracion del proyecto > Cuentas de servicio).
5. Configurar las variables `FIREBASE_PROJECT_ID`, `FIREBASE_CLIENT_EMAIL` y `FIREBASE_PRIVATE_KEY` en el `.env` del backend.

Endpoints disponibles (requieren rol ADMIN o EDITOR):

```
POST /api/v1/notifications/send           # Envio general o por topic
POST /api/v1/notifications/breaking/:id   # Notificacion de ultima hora
```

El registro del token FCM del dispositivo se realiza automaticamente al iniciar la app si el usuario esta autenticado.

---

## Licencia

MIT
