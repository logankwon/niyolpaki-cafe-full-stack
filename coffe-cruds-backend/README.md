# coffe-cruds-backend

API REST de Niyolpaki Café (Spring Boot 3.5). Prefijo de rutas: `/coffeecore`. Puerto por defecto: `5050`.

## Estructura proyecto API REST

Cada dominio de negocio vive en su propio paquete bajo `com.niyolpaki.cafe` y se reparte en `controller`, `service`, `dao`, `dto` y `entity`.

```
coffe-cruds-backend/
├── pom.xml
└── src/
    ├── main/
    │   ├── java/com/niyolpaki/cafe/
    │   │   ├── CafeApplication.java
    │   │   ├── account/      Sesión y autenticación   /coffeecore/auth
    │   │   ├── catalog/      Catálogo público          /coffeecore/public
    │   │   ├── inventory/    Inventario                /coffeecore/inventory
    │   │   ├── menu/         Carta de barra            /coffeecore/menu
    │   │   ├── quality/      Recetas                   /coffeecore/recipes
    │   │   ├── sales/        Pedidos y ventas          /coffeecore/orders
    │   │   ├── finance/      Indicadores y gastos      /coffeecore/finance
    │   │   ├── config/       Seguridad, JWT, CORS, OpenAPI
    │   │   ├── exception/    Errores de negocio
    │   │   └── utilities/    Sobre de respuesta y utilidades
    │   └── resources/
    │       ├── application.properties
    │       ├── application-local.properties      Perfil local (H2)
    │       ├── application-postgres.properties   Producción en Neon
    │       └── db/migration/V1__schema.sql       Esquema Flyway
    └── test/java/com/niyolpaki/cafe/
```

## Requerimientos Previos

- JDK 17 o superior (recomendado JDK 21). Si Maven no arranca, define `JAVA_HOME` con la carpeta del JDK.
- Maven 3.9 o superior.

Al arrancar en esta máquina el perfil por defecto es `postgres` y la API usa Neon. Lee `.env.local` en la raíz del repositorio. Para volver a H2: `SPRING_PROFILES_ACTIVE=local`.

## Compilar y Ejecutar Proyecto

Desde esta carpeta:

```bash
mvn clean package
mvn spring-boot:run
```

También puedes ejecutar el jar generado:

```bash
java -jar target/coffe-cruds-backend-0.1.0-SNAPSHOT.jar
```

La API queda en `http://localhost:5050`.

| Recurso | URL |
| --- | --- |
| Swagger | http://localhost:5050/swagger-ui/index.html |
| Salud | http://localhost:5050/actuator/health |

Flyway crea el esquema en Neon (`ddl-auto=none`). El perfil `local` sigue disponible para H2 en `data/` y, la primera vez, carga un turno de demostración. Esos usuarios solo existen en H2:

| Usuario | Contraseña | Rol |
| --- | --- | --- |
| admin | Admin123* | ADMIN |
| gerente | Gerente123* | GERENTE |
| cajero | Cajero123* | CAJERO |
| barista | Barista123* | BARISTA |

Pruebas:

```bash
mvn test
```

## Producción

La base es Neon (PostgreSQL), también al arrancar en local. No se usa Supabase ni MongoDB: la API conserva las transacciones de inventario, ventas y finanzas.

En un servidor no hay `.env.local`. Define el perfil y las variables en el entorno:

```bash
SPRING_PROFILES_ACTIVE=postgres
```

Define estas variables. No las guardes en git:

| Variable | Uso |
| --- | --- |
| `NEON_DATABASE_URL` | JDBC del pooler (`sslmode=require` y `channelBinding=require`) |
| `NEON_FLYWAY_URL` | JDBC directa: el mismo host sin `-pooler` |
| `NEON_DATABASE_USER` | Usuario de la base |
| `NEON_DATABASE_PASSWORD` | Contraseña de la base |
| `JWT_SECRET_KEY` | Mínimo 32 bytes |
| `CORS_ORIGINS` | Dominio del portal |
| `COOKIE_SECURE` | `true` en producción |

Ejemplo de forma, con datos de relleno:

```text
NEON_DATABASE_URL=jdbc:postgresql://HOST-pooler.REGION.aws.neon.tech/neondb?sslmode=require&channelBinding=require
NEON_FLYWAY_URL=jdbc:postgresql://HOST.REGION.aws.neon.tech/neondb?sslmode=require&channelBinding=require
NEON_DATABASE_USER=USUARIO
NEON_DATABASE_PASSWORD=CONTRASEÑA
```

Flyway aplica `V1__schema.sql` por la conexión directa. Hibernate no altera el esquema (`ddl-auto=none`). El sembrado de demostración solo corre con el perfil `local`.
