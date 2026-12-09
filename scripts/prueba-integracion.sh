#!/bin/sh
# Prueba de integración del ambiente ya desplegado: backend + MySQL + sesión + roles, todo junto.
# Corre dentro de la red del ambiente (cotiza-<STAGE>-net) con curlimages/curl; el backend no publica puertos.
# Variables: STAGE, SUPERADMIN_USER, SUPERADMIN_PASS, OPERADOR_USER, OPERADOR_PASS.
set -eu

API="http://cotiza-${STAGE}-back:8080"
COOKIE="COTIZA_${STAGE}_SESSION"
TMP=$(mktemp -d)
trap 'rm -rf "$TMP"' EXIT
fallo() { echo "FALLÓ: $1"; exit 1; }

# La cookie es Secure y aquí se habla HTTP dentro de la red, así que curl no la reenviaría desde un cookie jar:
# se toma del Set-Cookie y se manda a mano en el encabezado Cookie.
login() { # $1 usuario, $2 contraseña -> imprime "NOMBRE=valor" de la cookie de sesión
  curl -sS -o "$TMP/login.json" -D "$TMP/headers" -w '%{http_code}' -X POST "$API/api/auth/login" \
    -H 'Content-Type: application/json' -d "{\"username\":\"$1\",\"password\":\"$2\"}" > "$TMP/code"
  [ "$(cat "$TMP/code")" = "200" ] || fallo "login de $1 respondió $(cat "$TMP/code")"
  grep -i '^set-cookie:' "$TMP/headers" | grep -o "${COOKIE}=[^;]*" | head -n 1
}

# 1. El backend arranca y se conecta a MySQL (hasta 2.5 min).
i=0
until curl -fsS "$API/actuator/health" 2>/dev/null | grep -q '"UP"'; do
  i=$((i + 1)); [ "$i" -gt 30 ] && fallo "el backend no quedó arriba"
  sleep 5
done
echo "OK health"

# 2. Sin sesión, la API protegida responde 401.
codigo=$(curl -s -o /dev/null -w '%{http_code}' "$API/api/clientes")
[ "$codigo" = "401" ] || fallo "sin sesión debía dar 401 y dio $codigo"
echo "OK 401 sin sesión"

# 3. Login real del SuperAdmin: debe devolver la cookie del ambiente, HttpOnly y Secure.
sesion=$(login "$SUPERADMIN_USER" "$SUPERADMIN_PASS")
[ -n "$sesion" ] || fallo "el login no devolvió la cookie $COOKIE"
grep -i '^set-cookie:' "$TMP/headers" | grep -i "$COOKIE" | grep -qi 'httponly' || fallo "la cookie no es HttpOnly"
grep -i '^set-cookie:' "$TMP/headers" | grep -i "$COOKIE" | grep -qi 'secure' || fallo "la cookie no es Secure"
echo "OK login con cookie $COOKIE"

# 4. Con la sesión, peticiones autenticadas contra la base de datos.
curl -fsS "$API/api/auth/me" -H "Cookie: $sesion" | grep -q '"rol":"SUPERADMIN"' || fallo "/api/auth/me no reconoce la sesión"
curl -fsS "$API/api/usuarios" -H "Cookie: $sesion" | grep -q '"data":\[' || fallo "/api/usuarios no devolvió la lista"
curl -fsS "$API/api/servicios" -H "Cookie: $sesion" | grep -q '"data":\[' || fallo "/api/servicios no devolvió el catálogo"
echo "OK peticiones autenticadas"

# 5. Regla de roles: el Operador no administra usuarios.
sesion_op=$(login "$OPERADOR_USER" "$OPERADOR_PASS")
[ -n "$sesion_op" ] || fallo "el login del operador no devolvió la cookie"
codigo=$(curl -s -o /dev/null -w '%{http_code}' "$API/api/usuarios" -H "Cookie: $sesion_op")
[ "$codigo" = "403" ] || fallo "Operador en /api/usuarios debía dar 403 y dio $codigo"
echo "OK permisos por rol"

# 6. Logout invalida la sesión.
curl -fsS -o /dev/null -X POST "$API/api/auth/logout" -H "Cookie: $sesion" || fallo "logout"
codigo=$(curl -s -o /dev/null -w '%{http_code}' "$API/api/auth/me" -H "Cookie: $sesion")
[ "$codigo" = "401" ] || fallo "tras logout /api/auth/me debía dar 401 y dio $codigo"
echo "OK logout"
echo "Pruebas de integración correctas en $STAGE"
