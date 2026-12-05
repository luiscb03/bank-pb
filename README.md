# Backend Java

Solucion de la prueba tecnica con Java 21, Spring Boot, PostgreSql, Flyway, RabbitMq y Docker.

## Servicios

### Customer Service
Base URL: `http://localhost:8081`

- `POST /api/v1/clientes`
- `GET /api/v1/clientes`
- `GET /api/v1/clientes/{id}`
- `PUT /api/v1/clientes/{id}`
- `PATCH /api/v1/clientes/{id}`
- `DELETE /api/v1/clientes/{id}`

El DELETE marca al cliente como inactivo. Las consultas normales no devuelven clientes inactivos y su identificacion sigue reservada.

### Account Service
Base URL: `http://localhost:8082`

- `POST /api/v1/cuentas`
- `GET /api/v1/cuentas/{id}`
- `GET /api/v1/cuentas?clienteId={id}`
- `PUT /api/v1/cuentas/{id}`
- `POST /api/v1/movimientos`
- `GET /api/v1/movimientos/{id}`
- `GET /api/v1/movimientos?cuentaId={id}`
- `PUT /api/v1/movimientos/{id}`
- `GET /api/v1/reportes?clienteId={id}&fechaInicio={fecha}&fechaFin={fecha}`

Las fechas del reporte usan formato ISO `yyyy-MM-dd`, por ejemplo `2026-01-01`. El rango incluye todos los movimientos del dia inicial y del dia final. Los retiros se envian con valor negativo y los depositos con valor positivo. 
El campo `estado` de una cuenta es booleano: `true` indica que esta activa y `false` que esta inactiva. Las cuentas inactivas no pueden registrar movimientos y pueden reactivarse si el cliente esta activo.

La documentacion OpenApi esta disponible en `/swagger-ui/index.html` en cada servicio.

## Eventos
Customer publica eventos Json en el exchange `clientes.events`, con routing keys `cliente.creado`, `cliente.actualizado` y `cliente.eliminado`. 
Account los consume en la cola `account.clientes.events` y mantiene una proyeccion local del cliente. Los mensajes rechazados se envian a `account.clientes.events.dlq`.

## Base de datos
Cada servicio ejecuta sus propias migraciones Flyway al iniciar. El esquema puede inicializarse mediante Docker Compose o con el archivo `BaseDatos.sql`.
`BaseDatos.sql` crea las bases de datos y tablas manualmente. Para ejecutarlo sobre el PostgreSQL de Docker antes de iniciar los servicios:

```powershell
docker compose up -d postgres
Get-Content -Raw BaseDatos.sql | docker compose exec -T postgres psql -v ON_ERROR_STOP=1 -U postgres
docker compose up --build
```

Cuando Flyway encuentra tablas sin historial, registra una linea base en la version 1. Hibernate valida que las tablas coincidan con las entidades. `BaseDatos.sql` utiliza comandos de `psql` y se ejecuta con esa herramienta.

## Pruebas

Desde la raiz del proyecto:

```powershell
mvn test
```

La prueba de integracion de Customer usa Testcontainers y requiere docker en ejecucion.
Las colecciones de Postman estan en `postman/customer-service.postman_collection.json` y `postman/account-service.postman_collection.json`.

## Docker Compose
Desde la raiz del proyecto:

```powershell
docker compose up --build
```

Al inicializar un volumen PostgreSQL nuevo, el script `docker/postgres/init/01-create-databases.sql` crea las bases `customer_db` y `account_db`. Luego, cada servicio crea sus tablas mediante Flyway.

Servicios:
- Customer Service: `http://localhost:8081`
- Account Service: `http://localhost:8082`
- RabbitMQ Management: `http://localhost:15672`

RabbitMQ usa `pb` y `pb_local` como credenciales locales por defecto. Se pueden cambiar con `RABBITMQ_USERNAME` y `RABBITMQ_PASSWORD`. 
La clave de PostgreSQL se puede cambiar con `POSTGRES_PASSWORD`.
