# Guía de evidencias: GitHub y Trello

## Nombre del repositorio
**`ModoGuardianSF-EFT-DSY1105`** (público, o privado con tu profesor como colaborador).

## 1. Subir a GitHub (desde la carpeta `Sebastian_Covarrubias_ET`)

> ⚠️ Usa Git o GitHub Desktop, **no arrastres la carpeta a la web de GitHub**. La subida web ignora el `.gitignore` y publicaría el keystore que está en `NO_SUBIR_A_GITHUB/`.

```bash
git init
git branch -M main

# Commits por fase (así el historial muestra el avance)
git add .gitignore README.md docs/
git commit -m "docs: contexto, arquitectura y README inicial (fases 1-2)"

git add database/ docker-compose.yml
git commit -m "feat(db): esquema MySQL, datos de prueba y usuario de aplicación (fase 3)"

git add backend/ms-usuarios
git commit -m "feat(ms-usuarios): registro, login JWT, recuperación, perfil y 4 roles (fase 4)"

git add backend/ms-operaciones backend/iniciar-backend.*
git commit -m "feat(ms-operaciones): CRUD de clientes, pedidos y entregas con permisos (fase 4)"

git add postman/
git commit -m "test(api): colección Postman con 45 peticiones (fase 5)"

git add android/
git commit -m "feat(android): app MVVM con Compose, Retrofit, Room, API externa, cámara y GPS (fases 6-9)"

git add evidencias/
git commit -m "test: resultados de pruebas unitarias, cobertura y Newman (fases 10-11)"

git add entregables/
git commit -m "release: APK v1.0.0 firmado (fase 12)"

git remote add origin https://github.com/TU_USUARIO/ModoGuardianSF-EFT-DSY1105.git
git push -u origin main
```
Antes de hacer push, revisa con `git status` que **no** aparezcan `NO_SUBIR_A_GITHUB/`, `*.jks`, `keystore.properties` ni `local.properties`.

Buenas prácticas que suelen evaluarse:
- Crea una rama `develop` y trabaja los cambios en ramas `feature/...` con *Pull Requests* hacia `main`.
- Crea un *Release* `v1.0.0` en GitHub y adjunta el APK firmado.
- Agrega *topics* al repositorio: `android`, `kotlin`, `jetpack-compose`, `spring-boot`, `microservices`, `duoc-uc`.

## 2. Trello
1. Crea el tablero **"Modo Guardián · EFT DSY1105"** con las listas: `Backlog`, `En progreso`, `En revisión`, `Terminado`.
2. Crea las tarjetas desde `docs/trello_tablero.csv` (una por fila). Trello Premium importa CSV; en la versión gratuita se copian a mano o con el *power-up* "CSV Importer".
3. Usa etiquetas por área (Backend, Android, BD, Pruebas, DevOps, Documentación), fechas de vencimiento y checklists.
4. Vincula cada tarjeta con su commit o Pull Request (power-up de GitHub) y mueve las tarjetas a `Terminado`.

## 3. Capturas sugeridas para la carpeta de evidencias / presentación
- [ ] Login, registro con errores de validación, recuperación (paso 2 con el código)
- [ ] Inicio de cada rol (se ven pestañas y accesos distintos)
- [ ] CRUD de clientes y pedidos (crear, editar, cambiar estado, eliminar con confirmación)
- [ ] Registro de entrega: diálogo de permiso de cámara/GPS, aviso al rechazarlo, foto y coordenadas
- [ ] Entregas registradas con miniatura y "Ver en mapa"
- [ ] Indicadores (normal y en modo avión con caché)
- [ ] Postman *Runner* con 45/45 en verde
- [ ] Reporte JaCoCo (`evidencias/cobertura-android/index.html`)
- [ ] `apksigner verify` y la app instalada desde el APK
- [ ] Tablas en MySQL Workbench con los datos creados desde la app
- [ ] Tablero de Trello y gráfico de commits de GitHub (*Insights → Commits*)
