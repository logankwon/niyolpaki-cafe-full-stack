# Niyolpaki Café

Portal público de la cafetería y herramientas de operación para el personal. El diseño sigue el mismo esquema que la extranet PLM: API con sobre `message` / `status` / `data`, sesión en cookie HttpOnly, menú según los módulos que devuelve el backend y SCSS de marca encima de Angular Material.

```
NiyolpakiCafeTools/
├── coffe-cruds-backend/     API Spring Boot. Prefijo /coffeecore
└── coffe-console-frontend/    Portal Angular. Cliente en / y personal autenticado
```

## Qué ve el cliente

- `/especialidad` — café de olla, de especialidad y de regiones de México
- `/alimentos` — mini pasteles, empanadas y promociones
- `/productos` — miel, chocolate, grano o molido, tazas y utensilios
- `/identidad` — tradiciones, regiones productoras y cultura del café

## Qué ve el personal

| Módulo | Ruta | Roles |
| --- | --- | --- |
| Inicio | `/starter` | ADMIN, GERENTE, CAJERO, BARISTA |
| Inventario | `/inventario` | Todos leen. ADMIN y GERENTE editan |
| Menú de barra | `/carta` | Todos leen. ADMIN y GERENTE editan |
| Recetas | `/recetas` | ADMIN, GERENTE, BARISTA |
| Pedidos y ventas | `/pedidos` | Todos generan orden. CAJERO, GERENTE y ADMIN cancelan |
| Indicadores | `/finanzas` | ADMIN, GERENTE |
| Personal | `/personal` | ADMIN y GERENTE dan de alta y de baja |

Las rutas de negocio exigen sesión. El catálogo público solo abre `GET /coffeecore/public/**`. El menú y el guard leen los módulos de `GET /coffeecore/auth/me`; el portal no vuelve a listar roles.

## Cómo arrancar en local

Hace falta JDK 21 (el bytecode sigue en 17), Maven y Node 18. Si Maven no arranca, define `JAVA_HOME` con la carpeta del JDK.

El esquema lo crea Flyway (`ddl-auto=none`). Si ya existe `coffe-cruds-backend/data` de una arrancada anterior con Hibernate, bórrala antes de volver a levantar la API.

```bash
cd coffe-cruds-backend
mvn spring-boot:run
```

La API queda en `http://localhost:5050`. Swagger: `http://localhost:5050/swagger-ui/index.html`. Salud: `http://localhost:5050/actuator/health`.

El arranque local usa Neon: el perfil por defecto es `postgres` y toma la conexión de `.env.local` en la raíz. El perfil `local` queda para H2 en `coffe-cruds-backend/data` y, la primera vez, carga un turno de demostración. Esos usuarios solo existen en H2:

| Usuario | Contraseña | Rol |
| --- | --- | --- |
| admin | Admin123* | ADMIN |
| gerente | Gerente123* | GERENTE |
| cajero | Cajero123* | CAJERO |
| barista | Barista123* | BARISTA |

```bash
cd coffe-console-frontend
npm start
```

El portal queda en `http://localhost:4200`. El navegador habla con `/coffeecore` en el mismo origen y `proxy.conf.json` reenvía al puerto 5050. La sesión vive en cookies `HttpOnly` (`niyo_access`, `niyo_refresh`); el JavaScript no guarda el token.

## Contrato

Toda respuesta correcta trae `message`, `status` y `data`. Un error sale como ProblemDetail (`type`, `title`, `status`, `detail`, `instance`, más `code` y `traceId`). El interceptor envía la cookie y, ante un 401, llama a `/auth/refresh` una vez. `npm run api:types` regenera `src/app/api/schema.ts` desde `openapi/openapi.json`.

## Finanzas

Sobre las órdenes con estado `PAGADA` del periodo:

- Ventas totales = suma de lo cobrado (subtotal + IVA)
- Costo de ventas = materias primas de la receta, más el costo del alimento
- Utilidad bruta = ventas − costo de ventas
- Margen bruto = utilidad bruta / ventas × 100
- Gastos fijos = suma de gastos fijos del periodo
- Utilidad operativa = utilidad bruta − gastos fijos (esos gastos son el gasto operativo)
- Margen operativo = utilidad operativa / ventas × 100
- Utilidad neta = ingresos − costo de ventas − gastos fijos − IVA cobrado
- Margen neto = utilidad neta / ventas × 100

Al generar una orden de bebida se descuenta el insumo de la receta. Si no alcanza, la orden no se cobra. Cancelarla devuelve ese insumo y la saca de los indicadores.

## Producción

La base es Neon (PostgreSQL). En local, `mvn spring-boot:run` ya usa el perfil `postgres` y lee `.env.local`. En un servidor define `SPRING_PROFILES_ACTIVE=postgres` y las variables en el entorno.

Variables, sin pegar la contraseña en el repositorio:

| Variable | Uso |
| --- | --- |
| `NEON_DATABASE_URL` | JDBC del pooler, para la aplicación |
| `NEON_FLYWAY_URL` | JDBC directa, el mismo host sin `-pooler`, solo para migraciones |
| `NEON_DATABASE_USER` | Usuario de la base |
| `NEON_DATABASE_PASSWORD` | Contraseña de la base |
| `JWT_SECRET_KEY` | Mínimo 32 bytes. Si falta, la aplicación no arranca |
| `CORS_ORIGINS` | Dominio del portal |
| `COOKIE_SECURE` | `true` en producción |

Ejemplo de forma, con datos de relleno:

```text
NEON_DATABASE_URL=jdbc:postgresql://HOST-pooler.REGION.aws.neon.tech/neondb?sslmode=require&channelBinding=require
NEON_FLYWAY_URL=jdbc:postgresql://HOST.REGION.aws.neon.tech/neondb?sslmode=require&channelBinding=require
NEON_DATABASE_USER=USUARIO
NEON_DATABASE_PASSWORD=CONTRASEÑA
```

En PowerShell, desde la raíz, carga un `.env.local` (git lo ignora) y levanta la API:

```powershell
Get-Content .env.local | ForEach-Object {
  if ($_ -match '^\s*([^#=]+)=(.*)$') { Set-Item -Path "env:$($matches[1])" -Value $matches[2] }
}
$env:SPRING_PROFILES_ACTIVE = "postgres"
$env:JWT_SECRET_KEY = "un-secreto-de-al-menos-32-bytes"
cd coffe-cruds-backend
mvn spring-boot:run
```

Hibernate no altera el esquema (`ddl-auto=none`). Flyway aplica `V1__schema.sql` por la conexión directa. Hay una sola base porque el dominio es uno solo. El portal en producción debe publicar `/coffeecore` en el mismo origen que la API para que la cookie viaje.

El IVA por defecto es 16% (`app.finance.tax-rate`). Las imágenes no se guardan en disco de la API; este corte no sube binarios.
