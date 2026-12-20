#!/usr/bin/env bash
# Запускає Dovecot у контейнері для протокольних тестів (TASK-01.04). Перенесено з прототипу.
#
#   test-servers/dovecot/start.sh <тека-для-сертифіката>
#
# Пише в stdout рядки KEY=VALUE для середовища тестів: DOVECOT_PASSWORD, DOVECOT_CERT, DOVECOT_CONTAINER.
# Пароль і сертифікат створюються заново при кожному запуску й нікуди не зберігаються.
# Контейнерний інструмент: CONTAINER_TOOL=docker (за замовчуванням) або podman.
# Порти: IMAPS 31993, POP3S 31995 (лише 127.0.0.1).
set -euo pipefail

work="${1:?вкажіть теку для сертифіката}"
tool="${CONTAINER_TOOL:-docker}"
name="${DOVECOT_CONTAINER:-mailmanager-dovecot}"
image="${DOVECOT_IMAGE:-dovecot/dovecot:latest}"
here="$(cd "$(dirname "$0")" && pwd)"

mkdir -p "$work/ssl"
password="$(openssl rand -hex 16)"
openssl req -x509 -newkey rsa:2048 -nodes -days 2 -subj "/CN=localhost" \
  -addext "subjectAltName=DNS:localhost" \
  -keyout "$work/ssl/tls.key" -out "$work/ssl/tls.crt" 2>/dev/null
chmod 644 "$work/ssl/tls.key" "$work/ssl/tls.crt"

"$tool" rm -f "$name" >/dev/null 2>&1 || true
"$tool" run -d --name "$name" -e USER_PASSWORD="$password" \
  -p 127.0.0.1:31993:31993 -p 127.0.0.1:31995:31995 \
  -v "$work/ssl:/etc/dovecot/ssl:ro" \
  -v "$here/pop3.conf:/etc/dovecot/conf.d/pop3.conf:ro" \
  "$image" >/dev/null

for _ in $(seq 1 30); do
  if (echo > /dev/tcp/127.0.0.1/31993) 2>/dev/null && (echo > /dev/tcp/127.0.0.1/31995) 2>/dev/null; then
    echo "DOVECOT_PASSWORD=$password"
    echo "DOVECOT_CERT=$work/ssl/tls.crt"
    echo "DOVECOT_CONTAINER=$name"
    exit 0
  fi
  sleep 1
done

echo "Dovecot не відкрив порти за 30 с" >&2
"$tool" logs "$name" >&2 || true
exit 1
