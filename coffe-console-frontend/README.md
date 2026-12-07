# coffe-console-frontend

Portal de Niyolpaki Café (Angular 19 y Angular Material). El cliente entra por `/`. El personal autenticado usa las rutas de operación. Las llamadas van a `/coffeecore` en el mismo origen.

## Estructura proyecto Angular

```
coffe-console-frontend/
├── angular.json
├── package.json
├── proxy.conf.json                 Reenvía /coffeecore a http://localhost:5050
├── openapi/openapi.json            Contrato usado por npm run api:types
└── src/
    ├── main.ts
    ├── styles.scss                 Estilos globales y marca
    ├── environments/environment.ts baseUrl: /coffeecore
    └── app/
        ├── app.routes.ts           Rutas públicas y de personal
        ├── app.config.ts
        ├── auth.guard.ts           Sesión y módulo permitido
        ├── api/schema.ts           Tipos generados desde OpenAPI
        ├── interceptors/           Cookie y refresh ante 401
        ├── services/               Sesión, catálogo, login y operación
        ├── models/
        ├── layouts/
        │   ├── public/             Catálogo público
        │   ├── blank/              Login
        │   └── full/               Consola del personal
        └── pages/
            ├── public/             /, /especialidad, /alimentos, /productos, /identidad
            ├── authentication/     /authentication/login
            ├── starter/            /starter
            ├── inventory/          /inventario
            ├── menu/               /carta
            ├── recipes/            /recetas
            ├── orders/             /pedidos
            └── finance/            /finanzas
```

## Requerimientos Previos

- Node.js 18 o superior y npm.
- La API en marcha en `http://localhost:5050`. Sin ella el portal carga, pero el catálogo y el login no responden. Ver [README del backend](../coffe-cruds-backend/README.md).

## Compilar y Ejecutar Proyecto

Desde esta carpeta:

```bash
npm install
npm start

ng serve
```

El portal queda en `http://localhost:4200`. `npm start` ejecuta `ng serve` con `proxy.conf.json`, así que el navegador llama a `/coffeecore` y el proxy lo manda al puerto 5050. La sesión vive en cookies `HttpOnly`; el JavaScript no guarda el token.

Compilar para producción (salida en `dist/coffe-console-frontend`):

```bash
npm run build
```

Regenerar los tipos del contrato y correr pruebas:

```bash
npm run api:types
npm test
```

Roles, rutas de negocio y fórmulas financieras están en el [README de la raíz](../README.md).
