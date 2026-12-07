# PatientApp – Aplicación Móvil Android (Medical Staff)

Aplicación móvil nativa para Android del ecosistema **Medical Staff**, diseñada para que los pacientes en Ciudad Obregón puedan registrarse con verificación de correo, iniciar sesión de forma segura, explorar consultorios médicos y dentales, agendar citas, recibir notificaciones sobre el estado de sus consultas y administrar su perfil médico.

**Universidad Tecnológica del Sur de Sonora (UTS)**  
**Asignatura:** Desarrollo Móvil Integral  
**Docente:** Miguel Alejandro López Humo  

---

## Equipo de Desarrollo

- **Omar Alan Encinas Amarillas** – Tech Lead / Arquitectura Móvil Android
- **Ricardo Eclud Rodríguez Suárez** – Backend / Base de Datos / Seguridad
- **Oswaldo Vega** – Fullstack Operativo
- **Romario Ramos** – Frontend UI / CRUDs

---

## Funcionalidades Principales

- **Autenticación y Seguridad:** Inicio de sesión con token JWT (`SessionManager`), validación de requisitos de contraseña y limpieza segura al cerrar sesión (eliminación de token, cancelación de tareas en segundo plano y borrado de estados locales).
- **Registro en Dos Pasos:** Envío y validación de código de verificación por correo electrónico (`POST /api/Verificacion/enviar-codigo` y `POST /api/Verificacion/validar-codigo`) antes de completar el alta del paciente (`VerifyCodeActivity`).
- **Explorador de Clínicas:** Directorio público con buscador en tiempo real, filtro dinámico por especialidad, vista de detalles (`ClinicDetailsActivity`) y validación de especialistas activos (bloquea el botón de agendar si `totalEspecialistas == 0`).
- **Solicitud de Citas (`ScheduleAppointmentActivity`):**
  - Anticipación mínima obligatoria de **14 días** en el calendario.
  - Bloqueo automático de días cerrados (**miércoles y domingos**).
  - Selector de horarios mediante botones **AM / PM** en intervalos de 30 minutos (Lun, Mar, Jue y Vie: 7:00 AM – 10:30 PM; Sábados: 8:00 AM – 9:00 PM).
  - Diálogo de confirmación (`AlertDialog`) previo al envío y sincronización de zona horaria (**UTC** al enviar, hora local al mostrar).
- **Mis Citas (`MyAppointmentsFragment`):** Pestañas de *Próximas* e *Historial* con actualización automática silenciosa cada 4 segundos y diferenciación visual por estatus (pendiente, agendada, cancelada, finalizada).
- **Notificaciones Locales y en Segundo Plano:**
  - Implementación nativa con `NotificationHelper`, `NotificationChannel` y solicitud del permiso `POST_NOTIFICATIONS` (Android 13+).
  - Monitoreo en segundo plano cada 15 minutos con **WorkManager** (`AppointmentCheckWorker`) vinculado únicamente a la sesión JWT activa.
  - Navegación directa (*Deep Linking*): al pulsar una notificación abre *Mis Citas*, y si la cita fue cancelada redirige automáticamente a la pestaña *Historial*.
- **Mi Perfil (`ProfileFragment`):** Visualización de datos personales y médicos con pantalla de carga, modo de edición con confirmación y actualización de foto de perfil desde la galería.

---

## Tecnologías y Versiones

- **IDE:** Android Studio Quail 1 (con Embedded JDK 21)
- **Sistema Operativo de referencia:** Windows 11 (64 bits)
- **Lenguaje:** Kotlin
- **Application ID / Versión:** `com.example.patientapp` (v1.0, `versionCode 1`)
- **UI Framework:** Vistas XML nativas (AndroidX AppCompat, Material Components, RecyclerView, CardView)
- **Consumo de API y Asincronía:** Retrofit 2, Gson, OkHttp, Kotlin Coroutines (`lifecycleScope`) y **AndroidX WorkManager** (`work-runtime-ktx`)
- **Control de Versiones:** Git + GitHub (GitHub Flow)
- **Backend / API:** ASP.NET Core Web API (.NET 8 / C#) desplegada en Render (`https://back-end-clinica-q4rk.onrender.com/`) + PostgreSQL (Supabase)

---

## Prerrequisitos del Entorno

1. **Android Studio** (con Embedded JDK 21 configurado en Gradle).
2. **Android SDK Platform** y **Android SDK Build-Tools** instalados desde `Tools > SDK Manager`.
3. **Dispositivo de pruebas:** Teléfono físico Android con *Depuración por USB* activada o emulador AVD.
4. **Git** instalado (`git --version`).

---

## Instalación y Ejecución

1. Clonar el repositorio:

```bash
git clone [https://github.com/vegatona/PatientApp-Android.git](https://github.com/vegatona/PatientApp-Android.git)
cd PatientApp-Android
```

2. Ubicarse en la rama estable:

```bash
git checkout main
```
3. Abrir el proyecto en Android Studio:
   - Seleccionar **File > Open** y elegir la carpeta raíz del proyecto clonado.
   - Esperar a que finalice automáticamente **Gradle Sync** para descargar todas las dependencias.
4. Compilar y ejecutar la aplicación:
   - Seleccionar el dispositivo Android conectado o emulador AVD en la barra superior.
   - Presionar el botón **Run** o el atajo `Shift + F10`.
   - *(Para generar un APK instalable: **Build > Generate App Bundles or APKs > Generate APKs**).*

---

## Pruebas Unitarias

El proyecto incluye una suite de **9 pruebas unitarias** con **JUnit 4** (`app/src/test/java/com/example/patientapp/AppointmentRulesTest.kt`) que validan la lógica de negocio sin depender de red ni de un dispositivo físico:

- Bloqueo de días cerrados (miércoles y domingos).
- Restricción de agendamiento en clínicas sin especialistas activos (`totalEspecialistas == 0`).
- Validación de teléfonos de contacto a 10 dígitos numéricos.
- Clasificación de citas entre *Próximas* e *Historial*.
- Conversión de horarios AM/PM a formato 24 horas y rangos de atención por día.
- Detección de cambios de estado para el disparo de notificaciones locales.
- Filtrado de especialidades activas (`ClinicaPublica`).
- Conversión de fechas ISO UTC a hora local y manejo de valores vacíos.

**Cómo ejecutarlas:**
- En Android Studio: clic derecho sobre `AppointmentRulesTest.kt` > **Run 'AppointmentRulesTest'**.
- Desde terminal:
```bash
./gradlew test
```

---

## Estructura del Proyecto

```text
PatientApp-Android/
├── app/
│   ├── src/test/java/com/example/patientapp/
│   │   └── AppointmentRulesTest.kt             # Pruebas unitarias con JUnit 4
│   ├── src/main/
│   │   ├── java/com/example/patientapp/
│   │   │   ├── adapters/                       # Adaptadores de RecyclerView (ClinicsAdapter, AppointmentsAdapter)
│   │   │   ├── fragments/                      # Pantallas principales (ExploreFragment, MyAppointmentsFragment, ProfileFragment)
│   │   │   ├── models/                         # Data classes para requests y responses de la API
│   │   │   ├── services/                       # RetrofitClient, ApiService, SessionManager, NotificationHelper y AppointmentCheckWorker
│   │   │   ├── MainActivity.kt                 # Inicio de sesión
│   │   │   ├── RegisterActivity.kt             # Formulario de registro y envío de código
│   │   │   ├── VerifyCodeActivity.kt           # Validación de código por correo y alta final
│   │   │   ├── HomeActivity.kt                 # Contenedor con navegación inferior, WorkManager y deep linking
│   │   │   ├── ClinicDetailsActivity.kt        # Detalle de clínica seleccionada
│   │   │   └── ScheduleAppointmentActivity.kt  # Agendamiento de citas con validaciones y UTC
│   │   ├── res/                                # Layouts XML, drawables e íconos adaptativos
│   │   └── AndroidManifest.xml                 # Permisos (INTERNET, POST_NOTIFICATIONS) y declaración de Activities
│   └── build.gradle.kts                        # Dependencias (Retrofit, Coroutines, WorkManager) y configuración de SDK
├── gradle/                                     # Gradle Wrapper y catálogo de versiones
├── .gitignore                                  # Exclusión de compilados y archivos locales
├── build.gradle.kts                            # Configuración raíz de plugins
└── README.md                                   # Documentación del proyecto
```

---

## Estrategia de Versionamiento (GitHub Flow)

- `main`: Código estable y compilable.
- `develop`: Rama de integración de avances por módulo.
- `feature/*`: Ramas por funcionalidad (`setup-readme-login`, `auth-jwt`, `directorio-clinicas`, `agendar-cita`, `mis-citas-room`) integradas mediante Pull Requests.
- **Commits semánticos:** `feat:`, `fix:`, `chore:`, `docs:`, `style:`, `refactor:`.

---

## Solución de Problemas Comunes

- **Error de versión de JDK:** Ir a `Settings > Build, Execution, Deployment > Build Tools > Gradle` y seleccionar **Embedded JDK 21**.
- **Error de caché al cambiar de rama:** Ejecutar `Build > Clean Project` y luego `File > Sync Project with Gradle Files`.
- **Demora en la primera petición a la API:** El backend está alojado en el plan gratuito de Render; si lleva tiempo inactivo, la primera solicitud puede tardar unos segundos mientras despierta el servidor.
- **No aparecen las notificaciones en Android 13+:** Verificar que se haya aceptado el permiso de notificaciones al iniciar sesión o habilitarlo en `Ajustes > Aplicaciones > PatientApp > Notificaciones`.
