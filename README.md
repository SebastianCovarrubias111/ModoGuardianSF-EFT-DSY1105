# 🛡️ Modo Guardián — Gestión de pedidos y entregas

**Evaluación Final Transversal · DSY1105 Desarrollo de Aplicaciones Móviles · Duoc UC**
**Autor:** Sebastián Covarrubias

Aplicación móvil Android (Kotlin + Jetpack Compose) conectada a dos microservicios Spring Boot con MySQL. Consume una API REST pública (mindicador.cl), guarda datos localmente con Room y usa la cámara y el GPS del dispositivo.

---

## 1. Descripción y problema que resuelve

Las pymes de reparto (ferreterías, minimarkets, tiendas online pequeñas) suelen coordinar sus despachos por WhatsApp y planillas. Pierden el control de qué pedido está pendiente, cuál va en ruta y, sobre todo, no tienen **evidencia** de la entrega cuando un cliente reclama.

**Modo Guardián** centraliza clientes, pedidos y entregas. Cada entrega queda respaldada con una **foto** (cámara) y las **coordenadas GPS** del lugar. Además, cada rol tiene permisos distintos: el administrador gestiona usuarios, el supervisor gestiona pedidos, el operador registra entregas y el cliente consulta sus envíos.

### Objetivos
- **General:** construir una app móvil integrada con microservicios que gestione el ciclo de vida de un pedido, desde su creación hasta la entrega con evidencia.
- **Específicos:**
  1. Autenticación con JWT, 4 roles y recuperación de contraseña.
  2. CRUD completo de clientes, pedidos, entregas y usuarios persistido en MySQL.
  3. Uso de cámara y GPS con manejo de permisos.
  4. Caché local con Room (sesión, clientes, pedidos e indicadores) para mantener la sesión y ver datos sin conexión.
  5. Consumo de la API pública mindicador.cl (UF, dólar, euro, UTM, IPC, bitcoin).
  6. Pruebas unitarias con más de 80% de cobertura de la lógica y APK firmado.

---

## 2. Tecnologías

| Capa | Tecnología | Versión |
|---|---|---|
| Móvil | Kotlin · Jetpack Compose · Material Design 3 | Kotlin 2.1.0 · Compose BOM 2024.12.01 |
| Arquitectura | MVVM · ViewModel · StateFlow/Flow · Coroutines · Navigation Compose | lifecycle 2.8.7 · navigation 2.8.5 |
| Persistencia local | Room (KSP) | 2.6.1 |
| Red | Retrofit · OkHttp · Gson | 2.11.0 · 4.12.0 |
| Recursos nativos | Cámara del sistema vía `ActivityResultContracts.TakePicture` + FileProvider · Google Fused Location | play-services-location 21.3.0 |
| Build | Android Gradle Plugin · Gradle | AGP 8.9.1 · Gradle 8.14.3 · compileSdk/targetSdk 35 · minSdk 26 |
| Backend | Java · Spring Boot (Web, Data JPA, Security, Validation) · JJWT · Maven | Java 17 · Spring Boot 3.3.5 · JJWT 0.12.6 |
| Base de datos | MySQL 8 / MariaDB 10.6+ (JPA/Hibernate) | — |
| Pruebas | JUnit 4/5 · MockK · kotlinx-coroutines-test · MockWebServer · Mockito · MockMvc · JaCoCo | MockK 1.13.13 |
| Herramientas | GitHub · Trello · Postman/Newman · Android Studio · IntelliJ IDEA | — |

---

## 3. Arquitectura

```mermaid
flowchart LR
    subgraph APP["📱 App Android (MVVM)"]
        UI["UI Compose<br/>(presentation/ui)"] --> VM["ViewModels<br/>StateFlow"]
        VM --> REPO["Repositories"]
        REPO --> ROOM[("Room<br/>modo_guardian.db")]
        REPO --> RF["Retrofit"]
        UI --> NAT["Cámara + GPS<br/>(utils)"]
    end
    RF -- "JWT · :8081" --> MSU["ms-usuarios<br/>Spring Boot"]
    RF -- "JWT · :8082" --> MSO["ms-operaciones<br/>Spring Boot"]
    RF -- "HTTPS" --> EXT["🌐 mindicador.cl<br/>(API pública)"]
    MSU --> DB1[("MySQL<br/>modoguardian_usuarios")]
    MSO --> DB2[("MySQL<br/>modoguardian_operaciones")]
```

- **Una base de datos por microservicio** (patrón *database-per-service*).
- **ms-usuarios** emite el JWT (HS256). **ms-operaciones** solo lo valida con la misma clave (`JWT_SECRET`), sin llamar a ms-usuarios en cada petición.
- **App "offline-first"**: la UI observa Room con `Flow`. Al refrescar, el repositorio descarga del servidor y actualiza Room. Sin conexión se muestran los últimos datos guardados.
- **Datos separados**: la API externa tiene su propia interfaz (`MindicadorApi`), su propio Retrofit sin token, su propio repositorio (`IndicadoresRepository`) y su propia tabla de Room (`indicadores`).

### Programación orientada a objetos (IL1.3)
| Concepto | Dónde |
|---|---|
| Clases y encapsulamiento | Entidades JPA con atributos privados y getters/setters; `data class` de dominio en Kotlin |
| **Herencia** | `EntidadBase` (`@MappedSuperclass`) → `Usuario`, `Cliente`, `Pedido`, `Entrega`, `CodigoRecuperacion`. `BaseRepository` (abstracta) → 6 repositorios Android. `ApiException` (abstracta) → 4 excepciones |
| **Polimorfismo** | `ApiException.getEstado()` sobrescrito por cada subclase y resuelto en `GlobalExceptionHandler`. `CrudService<REQ,RES>` implementado por `ClienteService` y `PedidoService`. `enum Rol` con `permisos` abstracto sobrescrito por cada rol. `sealed class AppError` con mensaje por subtipo |
| **Manejo de excepciones** | `GlobalExceptionHandler` (400/401/403/404/409/500 con JSON uniforme y errores por campo). `BaseRepository.llamar{}` traduce `HttpException`/`IOException` a `AppError` y la UI muestra mensajes claros |

### Estructura de carpetas
```
Sebastian_Covarrubias_ET/
├── android/                         Proyecto Android Studio
│   ├── app/src/main/java/cl/duoc/modoguardian/
│   │   ├── data/
│   │   │   ├── database/            AppDatabase, dao/, entity/ (Room)
│   │   │   └── network/             api/ (Retrofit), dto/, Mappers, RetrofitProvider (+ interceptor JWT)
│   │   ├── domain/
│   │   │   ├── model/               Rol, Permiso, modelos, Resultado, AppError, UiState
│   │   │   └── validation/          Validadores (formularios, RUT con dígito verificador)
│   │   ├── repository/              BaseRepository + Auth, Usuario, Cliente, Pedido, Entrega, Indicadores
│   │   ├── presentation/
│   │   │   ├── viewmodel/           14 ViewModels + fábrica
│   │   │   ├── navigation/          Rutas, pestañas por rol, AppNavigation (transiciones)
│   │   │   └── ui/                  theme/, components/, screens/
│   │   ├── utils/                   CameraUtils, LocationHelper, ImageUtils, Formatos
│   │   ├── AppContainer.kt          Inyección de dependencias manual
│   │   ├── ModoGuardianApp.kt
│   │   └── MainActivity.kt
│   ├── app/src/test/                82 pruebas unitarias (JUnit + MockK)
│   └── app/schemas/                 Esquema exportado de Room
├── backend/
│   ├── ms-usuarios/                 controller · service · repository · entity · dto · security · config · exception
│   ├── ms-operaciones/              controller · service · repository · entity · dto · security · config · exception
│   ├── iniciar-backend.bat / .sh
├── database/                        00_usuario_mysql.sql · 01_schema.sql · 02_datos_prueba.sql
├── postman/                         ModoGuardian.postman_collection.json (45 peticiones con tests)
├── evidencias/                      Resultados REALES de pruebas, cobertura y Newman
├── docs/                            Pauta de cumplimiento, guía GitHub/Trello, tablero Trello (CSV)
├── entregables/                     APK release firmado
├── NO_SUBIR_A_GITHUB/               Keystore (.jks) y keystore.properties ⚠️
└── docker-compose.yml               MySQL listo con los scripts (opcional)
```

---

## 4. Microservicios y endpoints propios

Todas las rutas (salvo `/api/auth/**`) requieren el encabezado `Authorization: Bearer <token>`.

### ms-usuarios · puerto 8081
| Método | Endpoint | Rol | Descripción |
|---|---|---|---|
| POST | `/api/auth/registro` | público | Registro (crea rol CLIENTE) |
| POST | `/api/auth/login` | público | Inicio de sesión → JWT |
| POST | `/api/auth/recuperar` | público | Genera código de 6 dígitos (vigencia 15 min) |
| POST | `/api/auth/restablecer` | público | Cambia la contraseña con el código |
| GET | `/api/usuarios/me` | todos | Ver mi perfil |
| PUT | `/api/usuarios/me` | todos | Modificar perfil y/o contraseña |
| GET | `/api/usuarios?rol=` | ADMIN, SUPERVISOR | Listar usuarios |
| GET | `/api/usuarios/{id}` | ADMIN, SUPERVISOR | Ver usuario |
| POST | `/api/usuarios` | ADMIN | Crear usuario con rol |
| PUT | `/api/usuarios/{id}/rol` | ADMIN | Cambiar rol / activar / desactivar |
| DELETE | `/api/usuarios/{id}` | ADMIN | Eliminar usuario |

### ms-operaciones · puerto 8082
| Método | Endpoint | Rol | Descripción |
|---|---|---|---|
| GET | `/api/clientes?q=` | ADMIN, SUPERVISOR, OPERADOR | Listar / buscar clientes |
| GET | `/api/clientes/{id}` | ADMIN, SUPERVISOR, OPERADOR | Ver cliente |
| POST / PUT | `/api/clientes[/{id}]` | ADMIN, SUPERVISOR | Crear / editar (RUT único) |
| DELETE | `/api/clientes/{id}` | ADMIN | Eliminar (409 si tiene pedidos) |
| GET | `/api/pedidos?estado=` | ADMIN, SUPERVISOR, OPERADOR | Listar / filtrar pedidos |
| GET | `/api/pedidos/mios` | CLIENTE | Pedidos asociados a mi correo |
| GET | `/api/pedidos/{id}` | ADMIN, SUPERVISOR, OPERADOR | Ver pedido |
| POST / PUT | `/api/pedidos[/{id}]` | ADMIN, SUPERVISOR | Crear / editar |
| PATCH | `/api/pedidos/{id}/estado` | ADMIN, SUPERVISOR, OPERADOR | Cambiar estado (con reglas de transición) |
| DELETE | `/api/pedidos/{id}` | ADMIN | Eliminar |
| GET | `/api/entregas` · `/api/entregas/{id}` | ADMIN, SUPERVISOR, OPERADOR | Listar / ver entregas |
| POST / PUT | `/api/entregas[/{id}]` | ADMIN, OPERADOR | Registrar / editar entrega (foto base64 + lat/lng) |
| DELETE | `/api/entregas/{id}` | ADMIN | Eliminar (el pedido vuelve a PENDIENTE) |
| GET | `/api/resumen` | ADMIN, SUPERVISOR, OPERADOR | Métricas del panel |

### Matriz de privilegios (4 roles)
| Acción | ADMIN | SUPERVISOR | OPERADOR | CLIENTE |
|---|:-:|:-:|:-:|:-:|
| Ver panel con métricas | ✅ | ✅ | ✅ | — |
| Ver clientes | ✅ | ✅ | ✅ | — |
| Crear / editar clientes y pedidos | ✅ | ✅ | — | — |
| Cambiar estado de pedidos | ✅ | ✅ | ✅ | — |
| Registrar entrega (cámara + GPS) | ✅ | — | ✅ | — |
| Ver entregas | ✅ | ✅ | ✅ | — |
| Ver usuarios | ✅ | ✅ (solo lectura) | — | — |
| Crear usuarios / cambiar roles | ✅ | — | — | — |
| Eliminar registros | ✅ | — | — | — |
| Ver **mis** pedidos | — | — | — | ✅ |
| Perfil, indicadores, recuperar contraseña | ✅ | ✅ | ✅ | ✅ |

Los permisos se aplican **dos veces**: en el backend con `@PreAuthorize` (devuelve 403) y en la app con `Rol.puede(Permiso)`, que oculta pestañas, botones y rutas.

---

## 5. API externa: mindicador.cl

- **URL:** `https://mindicador.cl/api` (pública, gratuita, sin API key). Entrega indicadores económicos de Chile publicados por el Banco Central.
- **Uso en la app:** pantalla **Indicadores** con UF, dólar, euro, UTM, IPC y bitcoin, útil para cotizar pedidos.
- **Implementación:** `MindicadorApi` (Retrofit sin token) → `IndicadoresRepository` → tabla Room `indicadores` → `IndicadoresViewModel`.
- **Estados manejados:** cargando (spinner), error de conexión con botón *Reintentar*, sin datos (vista vacía), y sin conexión con caché (muestra los últimos datos con un aviso). También se puede tirar hacia abajo para actualizar.
- **Verificado en vivo:** la prueba de contrato contra la API real devolvió 6 indicadores (ver sección 10).

---

## 6. Base de datos

### Modelo entidad-relación
```mermaid
erDiagram
    USUARIOS { bigint id PK
        varchar nombre
        varchar email UK
        varchar password_hash
        varchar telefono
        varchar rol
        bit activo }
    CODIGOS_RECUPERACION { bigint id PK
        varchar email
        varchar codigo
        datetime expira_en
        bit usado }
    CLIENTES { bigint id PK
        varchar nombre
        varchar rut UK
        varchar email
        varchar direccion }
    PEDIDOS { bigint id PK
        bigint cliente_id FK
        varchar descripcion
        decimal monto
        varchar estado
        varchar creado_por }
    ENTREGAS { bigint id PK
        bigint pedido_id FK,UK
        varchar operador_email
        bit exitosa
        double latitud
        double longitud
        longtext foto_base64 }
    CLIENTES ||--o{ PEDIDOS : tiene
    PEDIDOS ||--o| ENTREGAS : "se entrega en"
```
(`USUARIOS` y `CODIGOS_RECUPERACION` viven en `modoguardian_usuarios`; el resto en `modoguardian_operaciones`.)

### Configuración (MySQL 8 o MariaDB)
**Opción A: XAMPP o MySQL instalado.** Ejecuta los scripts en este orden desde MySQL Workbench o la consola:
```bash
mysql -u root -p < database/01_schema.sql
mysql -u root -p < database/02_datos_prueba.sql
mysql -u root -p < database/00_usuario_mysql.sql
```
**Opción B: Docker.** `docker compose up -d` levanta MySQL 8 con los tres scripts ya cargados.

Los microservicios leen la conexión desde variables de entorno (en el código solo hay valores por defecto para desarrollo):

| Variable | Valor por defecto |
|---|---|
| `DB_USER` / `DB_PASSWORD` | `root` / *(vacía)*. Con el script 00: `modoguardian` / `mg_local_2026` |
| `DB_URL` | `jdbc:mysql://localhost:3306/modoguardian_<servicio>?createDatabaseIfNotExist=true…` |
| `JWT_SECRET` | clave de desarrollo (**debe ser igual en ambos servicios**, mínimo 32 caracteres) |
| `RECOVERY_EXPOSE_CODE` | `true`: el código de recuperación se devuelve en la respuesta porque no hay servidor SMTP. En producción va `false` |

### Usuarios de prueba (contraseñas de demostración, cámbialas para uso real)
| Rol | Correo | Contraseña |
|---|---|---|
| ADMIN | admin@modoguardian.cl | Admin2026! |
| SUPERVISOR | supervisor@modoguardian.cl | Super2026! |
| OPERADOR | operador@modoguardian.cl | Opera2026! |
| CLIENTE | cliente@modoguardian.cl | Cliente2026! |

---

## 7. Ejecutar el backend

Requisitos: **JDK 17 o superior** y MySQL corriendo. Maven no es necesario porque cada servicio trae Maven Wrapper (`mvnw`).

```bash
# Windows (abre dos ventanas)
backend\iniciar-backend.bat

# Linux / macOS
./backend/iniciar-backend.sh

# o manualmente, en dos terminales:
cd backend/ms-usuarios    && ./mvnw spring-boot:run     # http://localhost:8081
cd backend/ms-operaciones && ./mvnw spring-boot:run     # http://localhost:8082
```
En IntelliJ IDEA: *Open* → `backend/ms-usuarios/pom.xml` (y lo mismo con ms-operaciones) → ejecuta la clase `MsUsuariosApplication` o `MsOperacionesApplication`. Las variables `DB_USER` y `DB_PASSWORD` se configuran en *Run configuration → Environment variables*.

**Probar con Postman:** *Import* → `postman/ModoGuardian.postman_collection.json` → *Run collection*. Las peticiones guardan los tokens y los ids automáticamente. También se puede correr por consola: `npx newman run postman/ModoGuardian.postman_collection.json`.

---

## 8. Ejecutar la app Android

1. Android Studio (Ladybug o superior) → **Open** → carpeta `android/`. Espera el *Gradle Sync*.
2. Configura la dirección del backend en `android/local.properties` (este archivo no se sube a GitHub):
   ```properties
   # Emulador (valor por defecto, no hace falta escribirlo):
   api.host=10.0.2.2
   # Celular físico: IP de tu PC en la misma red Wi-Fi (ipconfig / ifconfig)
   # api.host=192.168.1.50
   ```
   Con ese valor el build genera `BuildConfig.USUARIOS_URL` y `OPERACIONES_URL`, y además permite HTTP **solo** hacia ese host. El resto, incluida la API externa, exige HTTPS (`network_security_config` generado por Gradle).
3. Con el backend encendido, presiona **Run ▶**. Entra con cualquiera de los usuarios de prueba.
4. Para probar el GPS en el emulador: *Extended controls (⋯) → Location → Set location*. La cámara del emulador usa una escena virtual.

### Recorrido sugerido para la presentación
1. **Registro** con datos inválidos (se ven los errores bajo cada campo) y luego válidos → entra como CLIENTE.
2. **Recuperar contraseña:** correo → código → nueva clave → login.
3. **Supervisor:** crea un cliente (valida el RUT) y luego un pedido; edítalo y cámbialo a *En ruta*.
4. **Operador:** en Pedidos → *Entregar* → toma la **foto** y obtén el **GPS** (prueba también rechazando los permisos) → confirma.
5. **Admin:** *Entregas registradas* (miniatura, coordenadas y *Ver en mapa*), *Usuarios y roles* (cambia un rol), elimina registros.
6. **Indicadores:** datos reales; activa el modo avión para ver la caché y el aviso.
7. Cierra y abre la app: la sesión se mantiene gracias a Room.

### Recursos nativos (IL2.4)
| Recurso | Uso real | Permisos y casos de rechazo |
|---|---|---|
| 📷 **Cámara** | Foto de evidencia obligatoria en entregas exitosas. Se reduce a 1024 px, se comprime a JPEG y se envía en base64 | `CAMERA` en tiempo de ejecución. Si se rechaza, aparece un aviso y un botón **Abrir ajustes**. La foto se guarda en `cache/` y se comparte con `FileProvider` (sin exponer rutas) |
| 📍 **GPS** | Coordenadas obligatorias de la entrega. Se pueden abrir en el mapa (`geo:`) | `ACCESS_FINE`/`COARSE_LOCATION`. Si se rechaza: aviso + Ajustes. Si el GPS está apagado o tarda más de 15 s: mensaje para activarlo (usa la última ubicación conocida como respaldo) |

### Room: qué se guarda localmente y qué en el servidor (IL2.3)
| Dato | Room (teléfono) | Servidor (MySQL) | Motivo |
|---|:-:|:-:|---|
| Sesión (token, nombre, rol) | ✅ tabla `sesion` | — | Mantener la sesión abierta y enviar el JWT |
| Clientes | ✅ caché `clientes` | ✅ fuente de verdad | Consultar sin conexión y cargar al instante |
| Pedidos | ✅ caché `pedidos` | ✅ fuente de verdad | Igual que clientes |
| Indicadores (API externa) | ✅ tabla `indicadores` | — | Mostrar los últimos valores sin conexión |
| Entregas (con foto) | — | ✅ | Las fotos pesan; se consultan en línea |
| Usuarios, contraseñas (BCrypt), códigos de recuperación | — | ✅ | Datos sensibles: nunca en el teléfono |

Base `modo_guardian.db`, versión 1. El esquema exportado está en `android/app/schemas/` y los DAO usan `Flow`, `@Upsert` y `@Transaction`.

---

## 9. Pruebas unitarias

```bash
# Android: pruebas + cobertura (reporte en app/build/reports/jacoco/jacocoTestReport/html/index.html)
cd android && ./gradlew jacocoTestReport

# Backend
cd backend/ms-usuarios    && ./mvnw test
cd backend/ms-operaciones && ./mvnw test
```

### Resultados reales obtenidos (15-12-2026)
| Componente | Pruebas | Fallos | Detalle |
|---|---|---|---|
| Android (JUnit 4 + MockK + coroutines-test + MockWebServer) | **82** | 0 | 14 ViewModels, 7 repositorios, validaciones, mapeos, Retrofit e interceptor JWT |
| ms-usuarios (JUnit 5 + Mockito + MockMvc + H2) | **17** | 0 | servicios + flujo completo registro → login → perfil → roles → recuperación |
| ms-operaciones (JUnit 5 + Mockito + MockMvc + H2) | **10** | 0 | servicios + CRUD completo con permisos por rol |
| Postman/Newman contra MariaDB real | **45 peticiones / 47 aserciones** | 0 | `evidencias/newman_resultado.txt` |

**Cobertura JaCoCo de la lógica Android:** **96,8% de líneas**, 93,0% de instrucciones, 83,3% de ramas (`evidencias/resumen_pruebas_android.txt` y `evidencias/cobertura-android/index.html`).

> **Qué mide la cobertura:** `domain`, `data` (DTO, entidades, mapeos, interceptor), `repository`, `viewmodel` y `utils/Formatos`, es decir, la lógica de la aplicación. Se excluyen las pantallas Compose, el código generado por Room y BuildConfig, y las clases que solo envuelven APIs de Android (cámara, GPS, Bitmap). Esas clases se prueban manualmente en el dispositivo. La configuración está al final de `android/app/build.gradle.kts`.

Durante la verificación, las pruebas encontraron un error real: las listas podían quedarse en "Cargando" porque `StateFlow` fusiona valores repetidos. Se corrigió unificando el estado de carga en `CargaRemota`.

---

## 10. APK firmado (IL3.3)

**APK incluido:** `entregables/ModoGuardian-v1.0.0-release-firmado.apk` (release, R8 activado, firma v2 verificada con `apksigner`, certificado `CN=Sebastian Covarrubias, OU=DSY1105, O=Duoc UC`). Fue compilado con `api.host=10.0.2.2`, así que funciona en el **emulador**. Para un celular físico, recompílalo con la IP de tu PC.

### Generar tu propio JKS
**Opción gráfica:** Android Studio → *Build → Generate Signed App Bundle / APK → APK → Create new…*

**Opción por consola:**
```bash
keytool -genkeypair -v -keystore android/firma/modoguardian-release.jks \
  -alias modoguardian -keyalg RSA -keysize 2048 -validity 10000 \
  -dname "CN=Sebastian Covarrubias, OU=DSY1105, O=Duoc UC, L=Santiago, C=CL"
```

### Configurar la firma (sin subir claves a GitHub)
1. Copia `android/keystore.properties.example` como `android/keystore.properties` y completa las claves. O copia los archivos de `NO_SUBIR_A_GITHUB/`: el `.jks` va a `android/firma/` y `keystore.properties` a `android/`.
2. `app/build.gradle.kts` lee ese archivo y aplica `signingConfigs.release` **solo si existe**. Si no existe, el proyecto igual compila (sin firma release).
3. Compila:
   ```bash
   cd android && ./gradlew assembleRelease
   # → app/build/outputs/apk/release/app-release.apk
   ```
4. Verifica e instala:
   ```bash
   apksigner verify --print-certs app/build/outputs/apk/release/app-release.apk
   adb install -r app/build/outputs/apk/release/app-release.apk
   ```
`*.jks`, `keystore.properties` y `NO_SUBIR_A_GITHUB/` están en `.gitignore`. **Guarda el `.jks` y sus claves en un lugar seguro:** sin ellos no se pueden publicar actualizaciones de la app.

---

## 11. Verificación integral realizada

| Verificación | Resultado |
|---|---|
| Compilación Android `assembleDebug` y `assembleRelease` | ✅ BUILD SUCCESSFUL |
| Microservicios arrancados contra **MariaDB 10.11** real con los scripts SQL | ✅ ambos iniciaron y crearon/validaron tablas |
| Colección Postman ejecutada con Newman | ✅ 45/45 peticiones, 47/47 aserciones |
| **Prueba de contrato:** Retrofit y repositorios reales de la app contra los microservicios vivos y contra mindicador.cl real | ✅ login, validaciones, CRUD, cambio de estado, 403 por rol, entrega con GPS, eliminaciones, "mis pedidos" del cliente; la API externa devolvió 6 indicadores |
| Firma del APK (`apksigner verify`) | ✅ v2 verificada |
| Instalación en emulador o dispositivo | ⚠️ **No se pudo ejecutar en el entorno de desarrollo** (sin aceleración de virtualización). Haz `adb install` y el recorrido de la sección 8 antes de entregar |

---

## 12. Evidencias para GitHub y Trello
Ver **`docs/GUIA_GITHUB_TRELLO.md`** (commits por fase, ramas, capturas sugeridas) y **`docs/trello_tablero.csv`** (tarjetas por fase para importar o copiar en Trello).

La tabla completa de cumplimiento de la pauta está en **`docs/PAUTA_CUMPLIMIENTO.md`**.

## 13. Correcciones respecto a la versión anterior (ModoGuardianSF)
| Problema encontrado | Corrección |
|---|---|
| `compileSdk 37`, AGP 9.4.1 y Compose BOM 2026.02 (versiones que no compilan juntas) | Versiones estables y compatibles entre sí (AGP 8.9.1, Kotlin 2.1.0, SDK 35), verificadas compilando |
| Paquete `com.example.insertcode` y nombre "InsertCode" | Paquete `cl.duoc.modoguardian` y nombre "Modo Guardián" con logotipo propio |
| `google-services.json` subido al repositorio y autenticación en Firebase | Se eliminó Firebase. Autenticación propia con JWT en ms-usuarios |
| Sin backend, sin Room, sin Retrofit, sin API externa | Dos microservicios + MySQL, Room, Retrofit y mindicador.cl |
| Solo el test de ejemplo | 82 pruebas Android + 27 de backend con resultados reales |
| Sin firma del APK | `signingConfigs` con `keystore.properties` fuera del repositorio |
| Archivos sueltos (`InsertCode.zip`, script `.ps1`) | Repositorio limpio con `.gitignore` |
