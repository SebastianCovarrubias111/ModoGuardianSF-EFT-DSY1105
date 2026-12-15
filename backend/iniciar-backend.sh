#!/usr/bin/env bash
# Inicia ambos microservicios (Linux/macOS). Requiere Java 17+, Maven y MySQL corriendo.
export DB_USER=${DB_USER:-modoguardian}
export DB_PASSWORD=${DB_PASSWORD:-mg_local_2026}
cd "$(dirname "$0")"
(cd ms-usuarios && ./mvnw -q spring-boot:run) &
(cd ms-operaciones && ./mvnw -q spring-boot:run) &
echo "ms-usuarios -> http://localhost:8081   |   ms-operaciones -> http://localhost:8082"
wait
