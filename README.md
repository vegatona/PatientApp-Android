# PatientApp – Aplicación Móvil Android (Medical Staff)

Aplicación móvil nativa para Android del ecosistema **Medical Staff**, diseñada para que los pacientes en Ciudad Obregón puedan registrarse con verificación de correo, iniciar sesión de forma segura, explorar consultorios médicos y dentales, agendar citas y consultar su historial y perfil médico.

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

- **Autenticación y Seguridad:** Inicio de sesión con token JWT (`SessionManager`) y validación de requisitos de contraseña.
- **Registro en Dos Pasos:** Envío y validación de código de verificación por correo electrónico (`POST /api/Verificacion/enviar-codigo` y `POST /api/Verificacion/validar-codigo`) antes de completar el alta del paciente (`VerifyCodeActivity`).
- **Explorador de Clínicas:** Directorio público con buscador en tiempo real, filtro dinámico por especialidad, vista de detalles (`ClinicDetailsActivity`) y acceso directo para agendar cita.
- **Solicitud de Citas:** Formulario con selector de fecha, hora y asignación automática de médico (`ScheduleAppointmentActivity`).
- **Mis Citas:** Consulta del historial y estatus de citas programadas (`MyAppointmentsFragment`).
- **Mi Perfil:** Visualización de datos personales y médicos con pantalla de carga, modo de edición con confirmación y actualización de foto de perfil desde la galería (`ProfileFragment`).

---

## Tecnologías y Versiones

- **IDE:** Android Studio Quail 1 (con Embedded JDK 21)
- **Sistema Operativo de referencia:** Windows 11 (64 bits)
- **Lenguaje:** Kotlin
- **Application ID / Versión:** `com.example.patientapp` (v1.0, `versionCode 1`)
- **UI Framework:** Vistas XML nativas (AndroidX AppCompat, Material Components, RecyclerView, CardView)
- **Consumo de API y Asincronía:** Retrofit 2, Gson, OkHttp y Kotlin Coroutines (`lifecycleScope`)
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

## Estructura del Proyecto

```text
PatientApp-Android/
├── app/
│   ├── src/main/
│   │   ├── java/com/example/patientapp/
│   │   │   ├── adapters/                     # Adaptadores de RecyclerView (ClinicsAdapter, AppointmentsAdapter)
│   │   │   ├── fragments/                    # Pantallas principales (ExploreFragment, MyAppointmentsFragment, ProfileFragment)
│   │   │   ├── models/                       # Data classes para requests y responses de la API
│   │   │   ├── services/                     # Cliente Retrofit, ApiService y SessionManager (JWT)
│   │   │   ├── MainActivity.kt               # Inicio de sesión
│   │   │   ├── RegisterActivity.kt           # Formulario de registro y envío de código
│   │   │   ├── VerifyCodeActivity.kt         # Validación de código por correo y alta final
│   │   │   ├── HomeActivity.kt               # Contenedor con navegación inferior
│   │   │   ├── ClinicDetailsActivity.kt      # Detalle de clínica seleccionada
│   │   │   └── ScheduleAppointmentActivity.kt# Agendamiento de citas
│   │   ├── res/                              # Layouts XML, drawables e íconos adaptativos
│   │   └── AndroidManifest.xml               # Permisos (INTERNET) y declaración de Activities
│   └── build.gradle.kts                      # Dependencias y configuración de SDK
├── gradle/                                   # Gradle Wrapper y catálogo de versiones
├── .gitignore                                # Exclusión de compilados y archivos locales
├── build.gradle.kts                          # Configuración raíz de plugins
└── README.md                                 # Documentación del proyecto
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
