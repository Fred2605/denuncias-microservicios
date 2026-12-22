#!/usr/bin/env bash
# Prueba el sistema levantado con docker compose, siempre a través del gateway:
# registrar, consultar, rechazar datos inválidos, eliminar.
# Uso: ./scripts/probar-flujo.sh [url-del-gateway]
set -euo pipefail

GATEWAY="${1:-http://localhost:8080}"
API="$GATEWAY/api/denuncias"
fallos=0

ok()    { echo "OK    $1"; }
falla() { echo "FALLA $1"; fallos=$((fallos + 1)); }

# El servicio tarda unos segundos en registrarse en Eureka y el gateway en enterarse.
echo "Esperando a que el gateway encuentre el servicio de denuncias..."
for _ in $(seq 1 60); do
  [ "$(curl -s -o /dev/null -w '%{http_code}' "$API")" = "200" ] && break
  sleep 3
done
[ "$(curl -s -o /dev/null -w '%{http_code}' "$API")" = "200" ] || { echo "El gateway no llegó al servicio"; exit 1; }
ok "el gateway llega al servicio a través de Eureka"

cabeceras=$(mktemp)
cuerpo=$(curl -s -D "$cabeceras" -X POST "$API" -H 'Content-Type: application/json' \
  -d '{"dni":"45678912","fecha":"2026-12-01","titulo":"Robo de celular","direccion":"Av. Balta 120, Chiclayo"}')
codigo=$(head -1 "$cabeceras" | awk '{print $2}')
ubicacion=$(grep -i '^location:' "$cabeceras" | awk '{print $2}' | tr -d '\r')
rm -f "$cabeceras"
[ "$codigo" = "201" ] && ok "registra una denuncia (201)" || falla "registrar devolvió $codigo: $cuerpo"
case "$ubicacion" in
  "$API"/*) ok "Location apunta al gateway: $ubicacion" ;;
  *) falla "Location inesperado: '$ubicacion'" ;;
esac

[ "$(curl -s -o /dev/null -w '%{http_code}' "$ubicacion")" = "200" ] \
  && ok "la consulta por id responde 200" || falla "no se pudo consultar $ubicacion"

curl -s "$API?dni=45678912" | grep -q '"titulo":"Robo de celular"' \
  && ok "aparece al filtrar por DNI" || falla "no aparece al filtrar por DNI"

codigo=$(curl -s -o /dev/null -w '%{http_code}' -X POST "$API" -H 'Content-Type: application/json' -d '{"dni":"123"}')
[ "$codigo" = "400" ] && ok "rechaza datos inválidos (400)" || falla "datos inválidos devolvió $codigo"

[ "$(curl -s -o /dev/null -w '%{http_code}' -X DELETE "$ubicacion")" = "204" ] \
  && ok "elimina la denuncia (204)" || falla "no se pudo eliminar"
[ "$(curl -s -o /dev/null -w '%{http_code}' "$ubicacion")" = "404" ] \
  && ok "después de eliminarla responde 404" || falla "sigue existiendo"

if [ "$fallos" -gt 0 ]; then
  echo "$fallos fallas"
  exit 1
fi
echo "todo bien"
