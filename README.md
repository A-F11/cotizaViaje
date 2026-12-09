# CotizaViaje

Cotizador de viajes: clientes, catálogo de servicios y cotizaciones con enlace público para el cliente.

- `client/`: React + Vite (PWA), servido por nginx.
- `service/`: Spring Boot (Java 21, Maven) con MySQL. Autenticación por sesión (cookie HttpOnly).

## Desarrollo local

```sh
cd service && mvn spring-boot:run   # necesita MySQL (ENV_DB_* y *_USER/*_PASS)
cd client && npm ci && npm run dev  # http://localhost:5173, /api se redirige a :8080
```

Pruebas: `mvn -B test` (H2 en memoria, perfil `test`) y `npm test` (vitest).

## Despliegue en la EC2

Se despliega en la EC2 compartida detrás de `edge-proxy`, con la base en `shared-mysql`.

| Ambiente | Rama | Job Jenkins | Frontend | API |
|---|---|---|---|---|
| test | `test` | `cotiza-test` | https://erick-ss.duckdns.org/cotiza-test/ | `/cotiza-test-api/...` |
| prod | `prod` | `cotiza-prod` | https://erick-ss.duckdns.org/cotiza/ | `/cotiza-api/...` |

Flujo: `develop` → PR → `test` → PR → `prod`. Cada job es "Pipeline desde SCM" con el `Jenkinsfile` de la raíz y
trigger por webhook de GitHub (`http://IP_EC2:8080/github-webhook/`).

Credenciales de Jenkins:

- `cotiza-env-test` y `cotiza-env-prod`: *Secret file* con las variables del ambiente
  (plantillas: `.env.test.example`, `.env.prod.example`).
- `mysql-root-password`: *Secret text* con la clave root de `shared-mysql`.

Pasos del pipeline: pruebas backend y frontend (`docker build --target test`), `scripts/preparar-red-y-bd.sh`
(crea la red `cotiza-<ambiente>-net`, conecta `edge-proxy` y `shared-mysql`, crea la BD y su usuario),
`docker compose -p cotiza-<ambiente> up --wait`, prueba de integración con login real (solo test,
`scripts/prueba-integracion.sh`) y smoke test por el proxy.

Una sola vez en la EC2: copiar `infra/proxy/cotiza.conf` a `~/infra/proxy/apps/cotiza.conf` y recargar el proxy
(`docker exec edge-proxy nginx -t && docker exec edge-proxy nginx -s reload`).

Usuarios iniciales: el backend crea `SUPERADMIN_USER`, `ADMIN_USER` y `OPERADOR_USER` con sus `*_PASS` al arrancar,
solo si no existen. Cambiar la variable después no cambia la contraseña de un usuario ya creado.

`infra/terraform/` es opcional y no se usa en este despliegue (la EC2 y su infraestructura compartida ya existen).
