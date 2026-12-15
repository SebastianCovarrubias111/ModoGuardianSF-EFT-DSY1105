# Revisión de cumplimiento de la pauta: EFT DSY1105

**Proyecto:** Modo Guardián · **Autor:** Sebastián Covarrubias

Leyenda de "Verificado": ✅ ejecutado y comprobado en el entorno de desarrollo · 🔶 implementado y compilado, pero hay que comprobarlo en un dispositivo o emulador (no había virtualización disponible).

## Indicadores de logro

| Indicador (peso) | Qué está implementado | Cómo probarlo | Evidencia | Verificado |
|---|---|---|---|---|
| **IL1.3 POO (10%)** | Herencia: `EntidadBase` → 5 entidades JPA; `BaseRepository` → 6 repositorios; `ApiException` → 4 excepciones. Polimorfismo: `getEstado()`, `CrudService<REQ,RES>`, `enum Rol` con `permisos` abstracto, `sealed class AppError`. Excepciones: `GlobalExceptionHandler` y `BaseRepository.llamar{}` | Leer las clases indicadas; las pruebas `BaseRepositoryTest` y `ModelosTest` ejercitan el polimorfismo | `backend/*/entity/EntidadBase.java`, `exception/`, `android/.../repository/BaseRepository.kt`, `domain/model/` | ✅ |
| **IL2.3 Almacenamiento local y modularidad (10%)** | Room con 4 tablas (sesion, clientes, pedidos, indicadores), DAO con Flow/@Upsert/@Transaction, patrón offline-first. Paquetes data/domain/repository/presentation/utils | Cerrar y abrir la app (la sesión se mantiene). Modo avión → Clientes/Pedidos/Indicadores siguen mostrando datos | `data/database/`, `app/schemas/…/1.json`, tabla Room del README, pruebas de repositorios | ✅ (lógica) 🔶 (en dispositivo) |
| **IL2.4 Recursos nativos (15%)** | Cámara (permiso CAMERA + TakePicture + FileProvider + compresión) y GPS (permisos FINE/COARSE + Fused Location + timeout). Rechazo de permisos → aviso + botón Ajustes. Extra: abrir coordenadas en el mapa (`geo:`) | Operador → Pedidos → *Entregar* → Tomar foto / Obtener ubicación. Repetir rechazando permisos | `RegistrarEntregaScreen`, `utils/CameraUtils.kt`, `LocationHelper.kt`, `AndroidManifest.xml`; `RegistrarEntregaViewModelTest` (4 pruebas) | ✅ (lógica) 🔶 (en dispositivo) |
| **IL3.1 App integrada con microservicios (20%)** | 2 microservicios Spring Boot (controller/service/repository/entity/dto/config/security/exception), MySQL con una base por servicio, JWT compartido, Bean Validation y 29 endpoints | Postman → *Run collection* (45 peticiones). App → login con los 4 roles | `evidencias/newman_resultado.txt` (45/45 ✓), prueba de contrato app ↔ backend real (README §11), surefire 27/27 | ✅ |
| **Frontend móvil (15%)** | 14 pantallas Compose con Material 3, logotipo propio, paleta coherente, tema claro/oscuro, formularios validados con error por campo, banners y snackbars, estados de carga/vacío/error, *pull-to-refresh*, transiciones de navegación y animaciones | Recorrido del README §8 | `presentation/ui/` | 🔶 compila; revisar visualmente en emulador |
| **API externa (5%)** | mindicador.cl con Retrofit propio, repositorio propio, tabla Room propia; maneja carga, error, sin datos y modo offline | Pestaña *Indicadores*; probar con modo avión | `IndicadoresRepository`, `IndicadoresViewModelTest`, `RedTest`; la prueba en vivo devolvió 6 indicadores reales | ✅ |
| **IL3.2 Pruebas unitarias (10%)** | 82 pruebas Android (ViewModel, Repository, validaciones, errores, red) + 27 backend | `./gradlew jacocoTestReport` · `./mvnw test` | `evidencias/resumen_pruebas_android.txt`: **96,8% líneas / 93,0% instrucciones**; `evidencias/pruebas-android/index.html`; `evidencias/pruebas-backend/` | ✅ |
| **IL3.3 APK firmado (5%)** | `signingConfigs` leyendo `keystore.properties` (fuera de Git), R8 + shrinkResources, JKS RSA 2048 | `./gradlew assembleRelease` · `apksigner verify` · `adb install` | `entregables/ModoGuardian-v1.0.0-release-firmado.apk` (firma v2 verificada) | ✅ firma · 🔶 instalación |
| **GitHub y Trello (10%)** | `.gitignore` sin secretos, README profesional, guía de commits por fase y tablero en CSV | Seguir `docs/GUIA_GITHUB_TRELLO.md` | Repositorio y tablero (**los debes crear tú**) | ⏳ pendiente de ti |

## Funcionalidades obligatorias (enunciado §3)

| # | Funcionalidad | Dónde | Estado |
|---|---|---|---|
| 1 | Registro de usuarios | `RegistroScreen` → `POST /api/auth/registro` | ✅ |
| 2 | Inicio de sesión | `LoginScreen` → `POST /api/auth/login` (JWT guardado en Room) | ✅ |
| 3 | Recuperación de contraseña | `RecuperarScreen` (2 pasos) → `/recuperar` + `/restablecer` | ✅ |
| 4 | Modificación de perfil | `PerfilScreen` → `PUT /api/usuarios/me` (nombre, teléfono, contraseña) | ✅ |
| 5 | 4 roles con privilegios | ADMIN, SUPERVISOR, OPERADOR, CLIENTE (matriz en README §4) | ✅ |
| 6 | Formularios con validaciones | `Validadores` (incluye RUT con dígito verificador) + Bean Validation | ✅ |
| 7 | Mensajes e indicadores visuales de error | Error bajo cada campo, borde rojo, banners, snackbars, vista de error con *Reintentar* | ✅ |
| 8 | Navegación completa | Navigation Compose, barra inferior según rol, rutas protegidas | ✅ |
| 9 | CRUD | Clientes, pedidos, entregas y usuarios (crear/consultar/actualizar/eliminar) | ✅ |
| 10 | Persistencia local con Room | 4 tablas | ✅ |
| 11 | Conexión con backend vía Retrofit | `UsuariosApi`, `OperacionesApi` + interceptor JWT | ✅ |
| 12 | API externa pública | mindicador.cl | ✅ |
| 13 | Gestión de estado desacoplada | MVVM + StateFlow; los ViewModels no dependen de Android | ✅ |
| 14 | Animaciones y transiciones | Transiciones del NavHost, Crossfade de sesión, AnimatedContent en recuperación, animateItem en listas, animateContentSize, splash animado | ✅ |
| 15 | Dos recursos nativos | Cámara + GPS | ✅ |

## Entrega final (enunciado §15)

| Ítem | Ubicación |
|---|---|
| Proyecto Android completo | `android/` |
| Código de los microservicios | `backend/ms-usuarios`, `backend/ms-operaciones` |
| Base de datos y scripts SQL | `database/` (+ `docker-compose.yml`) |
| Colección Postman | `postman/ModoGuardian.postman_collection.json` |
| Pruebas unitarias | `android/app/src/test`, `backend/*/src/test` + `evidencias/` |
| APK firmado | `entregables/ModoGuardian-v1.0.0-release-firmado.apk` |
| README.md | raíz |
| Estructura de carpetas e instrucciones desde cero | README §3, §6, §7, §8 |
