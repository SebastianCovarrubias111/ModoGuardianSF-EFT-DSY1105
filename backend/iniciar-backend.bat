@echo off
REM Inicia ambos microservicios en Windows (dos ventanas). Requiere Java 17+, Maven y MySQL corriendo.
if "%DB_USER%"=="" set DB_USER=modoguardian
if "%DB_PASSWORD%"=="" set DB_PASSWORD=mg_local_2026
start "ms-usuarios (8081)" cmd /k "cd /d %~dp0ms-usuarios && mvnw.cmd spring-boot:run"
start "ms-operaciones (8082)" cmd /k "cd /d %~dp0ms-operaciones && mvnw.cmd spring-boot:run"
echo ms-usuarios: http://localhost:8081  -  ms-operaciones: http://localhost:8082
