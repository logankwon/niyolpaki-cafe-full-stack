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
    │       ├── application-sqlserver.properties  Perfil SQL Server
    │       └── db/migration/V1__schema.sql       Esquema Flyway (H2)
    └── test/java/com/niyolpaki/cafe/
```

## Requerimientos Previos

- JDK 17 o superior (recomendado JDK 21). Si Maven no arranca, define `JAVA_HOME` con la carpeta del JDK.
- Maven 3.9 o superior.

El perfil `local` (el de por defecto) usa H2 en archivo. No hace falta instalar una base de datos para desarrollo.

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

Flyway crea el esquema (`ddl-auto=none`) y el perfil `local` carga un turno de demostración la primera vez. Los archivos de H2 quedan en `data/`. Si esa carpeta viene de una arrancada anterior con Hibernate, bórrala antes de volver a levantar la API.

Usuarios de demostración:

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
