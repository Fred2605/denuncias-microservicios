# Denuncias · microservicios con Spring Cloud

[![Pruebas](https://github.com/Fred2605/denuncias-microservicios/actions/workflows/pruebas.yml/badge.svg)](https://github.com/Fred2605/denuncias-microservicios/actions/workflows/pruebas.yml)

API para registrar denuncias ciudadanas, separada en microservicios: un **gateway** recibe todas las llamadas, un **registro de servicios (Eureka)** sabe dónde está cada servicio y el **servicio de denuncias** guarda los datos en MySQL. Todo se levanta con un solo comando de Docker Compose.

Hecho con Java 21, Spring Boot 4, Spring Cloud 2026 (Gateway y Netflix Eureka), JPA y MySQL.

![Panel de Eureka con el gateway y el servicio de denuncias registrados](docs/eureka.png)

*Panel de Eureka con los dos servicios registrados. El aviso rojo solo indica que la autoprotección de Eureka está apagada a propósito: con tan pocas instancias, mantendría en la lista servicios ya detenidos.*

## Arquitectura

```mermaid
flowchart LR
    cliente([Cliente]) -->|"/api/denuncias/**"| gateway["api-gateway<br/>:8080"]
    gateway -->|"lb://denuncia-service<br/>/denuncias/**"| servicio["denuncia-service<br/>:8082"]
    servicio --> mysql[("MySQL")]
    servicio -. se registra .-> eureka["eureka-server<br/>:8761"]
    gateway -. pregunta dónde está .-> eureka
```

| Servicio | Puerto | Qué hace |
|---|---|---|
| `api-gateway` | 8080 | Única entrada pública. Envía `/api/denuncias/**` al servicio de denuncias quitando el prefijo `/api`, y reparte la carga si hay varias instancias. |
| `eureka-server` | 8761 | Registro de servicios. Cada servicio se anota al arrancar y el gateway le pregunta las direcciones. Tiene un panel web. |
| `denuncia-service` | 8082 | API REST de denuncias con validación y errores en formato Problem Details (RFC 9457). En Docker no expone su puerto: solo se llega por el gateway. |

## API

Todas las rutas van por el gateway, en `http://localhost:8080`.

| Método | Ruta | Respuesta |
|---|---|---|
| `GET` | `/api/denuncias` | Lista de la más reciente a la más antigua. Con `?dni=45678912`, solo las de esa persona. |
| `GET` | `/api/denuncias/{id}` | La denuncia, o `404`. |
| `POST` | `/api/denuncias` | `201` con la denuncia creada y su dirección en `Location`, o `400` con el error de cada campo. |
| `PUT` | `/api/denuncias/{id}` | `200` con la denuncia corregida, `400` o `404`. |
| `DELETE` | `/api/denuncias/{id}` | `204`, o `404`. |

Reglas de los datos:

| Campo | Regla |
|---|---|
| `dni` | Obligatorio, 8 dígitos. |
| `fecha` | Día del hecho, `AAAA-MM-DD`. Obligatoria y no puede ser futura. |
| `titulo` | Obligatorio, hasta 100 caracteres. |
| `direccion` | Obligatoria, hasta 200 caracteres. |
| `descripcion` | Opcional, hasta 1000 caracteres. |

El servicio agrega `id`, `creadaEn` y `actualizadaEn`.

### Ejemplo

```bash
curl -i -X POST http://localhost:8080/api/denuncias \
  -H 'Content-Type: application/json' \
  -d '{"dni":"45678912","fecha":"2026-12-01","titulo":"Robo de celular","direccion":"Av. Balta 120, Chiclayo"}'
```

```http
HTTP/1.1 201 Created
Location: http://localhost:8080/api/denuncias/1
Content-Type: application/json

{"id":1,"dni":"45678912","fecha":"2026-12-01","titulo":"Robo de celular","direccion":"Av. Balta 120, Chiclayo","descripcion":null,"creadaEn":"2026-12-22T21:23:28.707507Z","actualizadaEn":null}
```

Con datos inválidos:

```json
{
  "title": "Datos inválidos",
  "status": 400,
  "detail": "Revisa los datos de la denuncia",
  "errores": {
    "dni": "El DNI debe tener 8 dígitos",
    "titulo": "El título es obligatorio"
  }
}
```

## Cómo ejecutarlo

### Con Docker (recomendado)

Necesitas Docker con Compose. No hace falta instalar Java ni MySQL.

```bash
docker compose up --build
```

La primera vez tarda unos minutos porque compila los tres servicios. Luego:

- API: http://localhost:8080/api/denuncias
- Panel de Eureka: http://localhost:8761

Después de arrancar, el gateway tarda unos segundos en enterarse de que el servicio de denuncias existe; mientras tanto responde `503`. Los datos quedan en el volumen `datos-mysql`; `docker compose down --volumes` los borra. Si los puertos 8080 u 8761 están ocupados: `PUERTO_GATEWAY=8090 PUERTO_EUREKA=8762 docker compose up --build`.

Para comprobar el sistema de punta a punta (registrar, consultar, validar y eliminar a través del gateway):

```bash
./scripts/probar-flujo.sh
```

### Sin Docker

Necesitas Java 21. Abre tres terminales y arranca los servicios en este orden:

```bash
./gradlew :eureka-server:bootRun
./gradlew :denuncia-service:bootRun
./gradlew :api-gateway:bootRun
```

En Windows usa `gradlew.bat`. Sin perfil, el servicio de denuncias usa una base H2 en memoria: los datos se pierden al detenerlo. Para usar MySQL, actívale el perfil `mysql` y define `DB_URL`, `DB_USER` y `DB_PASSWORD`.

## Pruebas

```bash
./gradlew test
```

- **Servicio de denuncias:** el controlador (validación, errores y códigos HTTP), las consultas del repositorio con H2, un ciclo completo de registrar, corregir y eliminar con la aplicación entera, y el `Location` detrás del gateway.
- **Gateway:** se levanta de verdad frente a un servicio falso, para comprobar que `/api/denuncias/7` llega como `/denuncias/7` con las cabeceras `X-Forwarded-*` correctas (aunque el cliente mande otras) y que otras rutas no pasan.
- **Eureka:** responde el registro y el estado de salud.

GitHub Actions corre esas pruebas y, además, levanta todo con Docker Compose y ejecuta `scripts/probar-flujo.sh` contra el gateway.

## Decisiones

- **Una sola configuración de Gradle** para los tres servicios (`build.gradle` en la raíz) y un solo `Dockerfile` que recibe el servicio como argumento.
- **El gateway quita `/api`** (`StripPrefix=1`): el servicio no sabe en qué ruta pública está publicado.
- **`Location` apunta al gateway**, no a la IP interna del servicio. El gateway agrega las cabeceras `X-Forwarded-*` (con `trusted-proxies`; sin esa propiedad las borra) y antes descarta las que mande el cliente, para que no pueda falsearlas. El servicio las usa, prefijo incluido (`server.request.header.forwarded.use-prefix`).
- **Los servicios se registran con su IP** (`prefer-ip-address`), porque dentro de Docker el nombre del contenedor no siempre se resuelve.
- **Sin autenticación:** el proyecto se centra en la arquitectura. Antes de usarlo con datos reales haría falta proteger la API, porque expone DNI.

## Estructura

```
├── api-gateway/        Spring Cloud Gateway (WebFlux)
├── eureka-server/      Registro de servicios
├── denuncia-service/   API REST de denuncias
│   └── src/main/java/com/fredyhuatay/denuncias/
│       ├── dominio/      La entidad Denuncia
│       ├── repositorio/  Consultas con Spring Data JPA
│       ├── servicio/     Reglas y datos de entrada validados
│       └── web/          Controlador, respuesta y manejo de errores
├── scripts/            Prueba de punta a punta contra el gateway
├── docker-compose.yml
└── Dockerfile
```

## Historia

Nació como un examen de la universidad (USS, julio de 2025). En diciembre de 2026 se reorganizó: quedó un solo registro de servicios (había dos, y el gateway y el servicio usaban registros distintos), se corrigió la ruta del gateway, que no coincidía con la del servicio, se agregaron validación, manejo de errores, pruebas, Docker Compose e integración continua, y se actualizó a Spring Boot 4.
