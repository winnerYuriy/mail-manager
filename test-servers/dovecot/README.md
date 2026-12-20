# Dovecot для протокольних тестів

Справжній IMAP/POP3-сервер у контейнері: доповнює GreenMail там, де той поводиться інакше, ніж реальні сервери.

## Локально (Fedora, podman або docker)

```bash
eval "$(CONTAINER_TOOL=podman test-servers/dovecot/start.sh /tmp/mm-dovecot | sed 's/^/export /')"
./gradlew :core:dovecotTest
podman rm -f "$DOVECOT_CONTAINER"
```

Пароль і самопідписаний сертифікат (`CN=localhost`) створюються заново при кожному запуску. Ім'я користувача будь-яке, тести беруть `test`.

## У CI

Workflow `.github/workflows/test.yml`, завдання «Dovecot».
