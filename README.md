# Gapsi To-Do Fullstack

Aplicación de gestión de tareas (to-do) compuesta por un backend REST en Spring Boot y un frontend SPA en Angular. El backend persiste en memoria para desarrollo local y en Google Firestore para producción, desplegado en Cloud Run con el frontend servido desde Firebase Hosting.

## URLs desplegadas

- **Frontend (Firebase Hosting)**: https://gapsi-todo-fullstack-cc019.web.app
- **Backend API (Cloud Run + Firestore)**: https://todo-backend-591956036054.us-central1.run.app
- **Health Check**: https://todo-backend-591956036054.us-central1.run.app/actuator/health

## Stack tecnológico

| Capa | Tecnologías |
| --- | --- |
| Frontend | Angular 21 LTS, RxJS, Angular CDK Virtual Scroll, SCSS |
| Backend | Java 21, Spring Boot 3.4, Maven Wrapper, Spring Web, Bean Validation, Spring Boot Actuator |
| Persistencia | Google Firestore (modo Native) y repositorio en memoria para desarrollo/tests |
| Infraestructura | Google Cloud Run, Firebase Hosting, Docker |

## Arquitectura del monorepo

```text
.
├── backend/                 API REST Spring Boot
│   ├── src/main/java/com/gapsi/todo/
│   │   ├── domain/          Modelo Task, excepciones y puertos (TaskRepository, IdGenerator)
│   │   ├── application/     Servicios, DTOs y mapper de aplicación
│   │   └── infrastructure/  Controladores REST, configuración, persistencia Firestore/InMemory
│   ├── src/test/            Tests unitarios, de controlador y de persistencia
│   ├── Dockerfile
│   └── pom.xml
├── frontend/                SPA Angular
│   └── src/app/
│       ├── core/            Modelos, interceptores HTTP y manejo de errores
│       └── features/tasks/  Componentes, servicio API y store de tareas
├── postman/                 Colección REST y environments (local y Cloud Run)
├── firebase.json            Configuración de Firebase Hosting
└── README.md
```

### Patrones aplicados

- **Arquitectura hexagonal (ports & adapters) en el backend:** el dominio define `Task`, `TaskRepository` e `IdGenerator`; la capa de aplicación orquesta casos de uso mediante `TaskService`; la infraestructura implementa los adaptadores REST (`TaskController`), de persistencia (`FirestoreTaskRepository`, `InMemoryTaskRepository`) y de configuración (`FirestoreConfig`, `CorsConfig`, `ApplicationConfig`). El adaptador de persistencia se selecciona con `STORAGE_TYPE`.
- **Separación por capas y DTOs:** las peticiones se validan con Bean Validation (`CreateTaskRequest`, `UpdateTaskStatusRequest`) y las respuestas se exponen mediante `TaskResponse` y `TaskMapper`, sin filtrar detalles de persistencia.
- **Frontend con componentes standalone y estado reactivo:** `TaskApiService` concentra las llamadas HTTP, `TaskStoreService` gestiona el estado de las tareas con RxJS y los componentes de `features/tasks` se encargan de formulario, listado (con virtual scroll) y acciones sobre cada tarea.
- **Manejo de errores:** en el backend, `GlobalExceptionHandler` centraliza las respuestas de error con un formato uniforme (`ApiErrorResponse`: `timestamp`, `status`, `error`, `message`, `path`, `fieldErrors`) para validación (400), tarea no encontrada (404), JSON malformado (400), errores de persistencia (503) y errores inesperados (500). En el frontend, `http-error.interceptor.ts` normaliza los errores HTTP y notifica al usuario.

## Pre-requisitos

- Java 21
- Node.js 20+ y npm
- Opcional para despliegue: Google Cloud SDK (`gcloud`) y Firebase CLI (`npm install -g firebase-tools`)

## Ejecución en local

### Backend

```bash
cd backend
./mvnw spring-boot:run
```

El servicio queda disponible en `http://localhost:8080` con almacenamiento en memoria por defecto (`STORAGE_TYPE=in-memory`).

Tests del backend:

```bash
cd backend
./mvnw test
```

### Frontend

```bash
cd frontend
npm install
npm start
```

La aplicación queda en `http://localhost:4200`. El servidor de desarrollo redirige `/api` hacia `http://localhost:8080` mediante `proxy.conf.json`.

Tests del frontend:

```bash
cd frontend
npm test
```

Build de producción:

```bash
cd frontend
npm run build
```

### Variables de entorno del backend

| Variable | Descripción | Valor por defecto |
| --- | --- | --- |
| `PORT` | Puerto HTTP del servidor | `8080` |
| `STORAGE_TYPE` | Adaptador de persistencia: `in-memory` o `firestore` | `in-memory` |
| `APP_TIMEZONE` | Zona horaria usada para `createdDate` y `createdTime` | `America/Mexico_City` |
| `CORS_ALLOWED_ORIGINS` | Orígenes permitidos separados por coma (por ejemplo `http://localhost:4200,https://tu-proyecto.web.app`) | `http://localhost:4200` |
| `GCP_PROJECT_ID` | ID del proyecto de Google Cloud para Firestore | vacío |
| `FIRESTORE_COLLECTION` | Nombre de la colección de Firestore | `tasks` |

## Documentación REST

Base URL local: `http://localhost:8080`. Todas las respuestas de error siguen el formato `ApiErrorResponse`.

| Método | Ruta | Descripción | Respuesta exitosa |
| --- | --- | --- | --- |
| `GET` | `/actuator/health` | Estado del servicio | `200 OK` |
| `GET` | `/api/v1/tasks` | Lista todas las tareas | `200 OK` |
| `POST` | `/api/v1/tasks` | Crea una tarea (`title` y `description` obligatorios) | `201 Created` + header `Location` |
| `GET` | `/api/v1/tasks/{id}` | Obtiene una tarea por id | `200 OK` / `404 Not Found` |
| `PATCH` | `/api/v1/tasks/{id}/status` | Actualiza el estado (`{"completed": true\|false}`) | `200 OK` / `404 Not Found` |
| `DELETE` | `/api/v1/tasks/{id}` | Elimina una tarea | `204 No Content` / `404 Not Found` |

Ejemplo de creación:

```bash
curl -X POST http://localhost:8080/api/v1/tasks \
  -H "Content-Type: application/json" \
  -d '{"title":"Preparar entrega","description":"Revisar despliegue en Cloud Run y Firebase"}'
```

### Colección de Postman

En `postman/` se incluyen:

- `todo-api.postman_collection.json`: colección `Gapsi To-Do API` con flujos de Health Check, listado, creación, consulta por id, cambio de estado y eliminación. Incluye tests que capturan automáticamente el `taskId` al crear una tarea.
- `local.postman_environment.json`: environment `Local` con `baseUrl = http://localhost:8080`.
- `cloud-run.postman_environment.json`: environment `Cloud Run` con `baseUrl = https://YOUR_CLOUD_RUN_SERVICE_URL`.

Para usarla: en Postman selecciona **Import** e importa los tres archivos; elige el environment `Local` o `Cloud Run` (en este último reemplaza `YOUR_CLOUD_RUN_SERVICE_URL` por la URL real del servicio) y ejecuta las solicitudes en orden, empezando por `Create Task`.

## Despliegue en Google Cloud

### 1. Habilitar APIs y Firestore

```bash
gcloud config set project YOUR_PROJECT_ID
gcloud services enable run.googleapis.com firestore.googleapis.com cloudbuild.googleapis.com artifactregistry.googleapis.com
gcloud firestore databases create --location=nam5 --type=firestore
```

El backend usa Firestore en modo Native y espera un documento por tarea en la colección configurada (`FIRESTORE_COLLECTION`).

### 2. Desplegar el backend en Cloud Run

El `Dockerfile` en `backend/` compila la aplicación y expone el puerto `8080`. Cloud Run inyecta `PORT` automáticamente; configura el resto de variables en el deploy:

```bash
gcloud run deploy gapsi-todo-api \
  --source backend \
  --region us-central1 \
  --allow-unauthenticated \
  --set-env-vars STORAGE_TYPE=firestore,GCP_PROJECT_ID=YOUR_PROJECT_ID,FIRESTORE_COLLECTION=tasks,APP_TIMEZONE=America/Mexico_City,CORS_ALLOWED_ORIGINS=https://YOUR_FIREBASE_HOSTING_DOMAIN
```

La cuenta de servicio de Cloud Run necesita permisos de lectura/escritura en Firestore (por ejemplo el rol `roles/datastore.user`). Al finalizar, guarda la URL del servicio (algo como `https://gapsi-todo-api-xxxxx-uc.a.run.app`).

### 3. Configurar el frontend para producción

Edita `frontend/src/environments/environment.prod.ts` y define `apiBaseUrl` apuntando a la URL de Cloud Run con el prefijo de la API:

```ts
export const environment = {
  production: true,
  apiBaseUrl: 'https://YOUR_CLOUD_RUN_SERVICE_URL/api/v1',
};
```

Verifica que `CORS_ALLOWED_ORIGINS` del backend incluya el dominio de Firebase Hosting.

### 4. Compilar y desplegar el frontend en Firebase Hosting

```bash
cd frontend
npm ci
npm run build
cd ..
firebase login
firebase use --add YOUR_FIREBASE_PROJECT_ID
firebase deploy --only hosting
```

`firebase.json` publica `frontend/dist/frontend/browser` y aplica una reescritura SPA (`**` → `/index.html`) para que las rutas del cliente funcionen al recargar.
