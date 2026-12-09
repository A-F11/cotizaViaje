#!/bin/sh
# Prepara lo que el ambiente necesita ANTES de levantar los contenedores:
#   1. Su red propia (cotiza-<ambiente>-net) y conecta a ella edge-proxy y shared-mysql.
#   2. Su base de datos y su usuario en el MySQL compartido, con permisos solo sobre esa base.
# Es idempotente: se puede ejecutar en cada despliegue.
# Variables: STAGE, DB_NAME, DB_USER, DB_PASSWORD (del .env del ambiente) y MYSQL_ROOT_PASSWORD (credential de Jenkins).
set -eu

fallo() { echo "ERROR: $1" >&2; exit 1; }

# Validaciones: los valores se interpolan en SQL, así que solo se aceptan caracteres seguros.
case "${STAGE:-}" in test|prod) ;; *) fallo "STAGE debe ser test o prod";; esac
printf '%s' "${DB_NAME:-}" | grep -Eq '^[a-z0-9_]{1,64}$' || fallo "DB_NAME solo admite [a-z0-9_]"
printf '%s' "${DB_USER:-}" | grep -Eq '^[a-z0-9_]{1,32}$' || fallo "DB_USER solo admite [a-z0-9_] (máx. 32)"
printf '%s' "${DB_PASSWORD:-}" | grep -Eq '^[A-Za-z0-9]{16,}$' || fallo "DB_PASSWORD debe ser alfanumérica de 16 caracteres o más"
[ -n "${MYSQL_ROOT_PASSWORD:-}" ] || fallo "falta MYSQL_ROOT_PASSWORD"

RED="cotiza-${STAGE}-net"

docker network inspect "$RED" >/dev/null 2>&1 || docker network create "$RED"
for c in edge-proxy shared-mysql; do
  docker network inspect "$RED" --format '{{range .Containers}}{{.Name}} {{end}}' | grep -qw "$c" \
    || docker network connect "$RED" "$c"
done

# Espera a que MySQL acepte conexiones.
i=0
until docker exec -e MYSQL_PWD="$MYSQL_ROOT_PASSWORD" shared-mysql mysqladmin ping -uroot --silent >/dev/null 2>&1; do
  i=$((i + 1)); [ "$i" -gt 30 ] && fallo "MySQL no responde"
  sleep 2
done

docker exec -i -e MYSQL_PWD="$MYSQL_ROOT_PASSWORD" shared-mysql mysql -uroot <<SQL
CREATE DATABASE IF NOT EXISTS \`${DB_NAME}\` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER IF NOT EXISTS '${DB_USER}'@'%' IDENTIFIED BY '${DB_PASSWORD}';
ALTER USER '${DB_USER}'@'%' IDENTIFIED BY '${DB_PASSWORD}';
GRANT ALL PRIVILEGES ON \`${DB_NAME}\`.* TO '${DB_USER}'@'%';
FLUSH PRIVILEGES;
SQL
echo "Red $RED y base ${DB_NAME} listas"
