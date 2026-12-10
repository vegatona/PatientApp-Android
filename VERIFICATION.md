# Informe de Verificación y Pruebas — PatientApp (Medical Staff)

**Fecha:** Diciembre 2026  
**Entorno de pruebas:** Android Studio (JUnit 4 sobre JVM) y dispositivo físico Android (USB Debugging)  
**Backend verificado:** API REST .NET 8 (Render) + PostgreSQL (Supabase)

---

## 1. Casos de Prueba y Resultados

### A. Pruebas Unitarias Automatizadas (`AppointmentRulesTest.kt`)
Ejecutadas con **JUnit 4** (`./gradlew test`). Resultado global: **9/9 aprobadas (100%)**.

| ID | Caso de Prueba | Entrada / Condición | Resultado Esperado | Estado |
| :--- | :--- | :--- | :--- | :--- |
| **UT-01** | Días cerrados de la clínica | Miércoles, Domingo, Lunes | Bloquea Miércoles y Domingo; permite Lunes | ✅ Aprobada |
| **UT-02** | Clínica sin especialistas | `totalEspecialistas = 0` | Impide agendar cita (`false`) | ✅ Aprobada |
| **UT-03** | Validación de teléfono | `"6441234567"`, `"644123"`, `"644123456789"` | Solo acepta exactamente 10 dígitos | ✅ Aprobada |
| **UT-04** | Clasificación en Historial | Estado `"CANCELADA"` | Se clasifica en la pestaña Historial | ✅ Aprobada |
| **UT-05** | Conversión AM/PM a 24h | `"12:00 AM"`, `"12:30 PM"`, `"03:00 PM"` | `(0,0)`, `(12,30)`, `(15,0)` | ✅ Aprobada |
| **UT-06** | Disparo de notificaciones | Cambio `PENDIENTE -> AGENDADA` vs `null -> PENDIENTE` | Solo notifica si existía estado previo distinto | ✅ Aprobada |
| **UT-07** | Filtro de especialidades activas | Lista mixta (`Activa`, `Inactiva`, `activa`) | Filtra solo especialidades activas (case-insensitive) | ✅ Aprobada |
| **UT-08** | Horarios de atención por día | Sábado vs Lunes | Sábado 8:00–21:00; Lunes 7:00–22:30 | ✅ Aprobada |
| **UT-09** | Conversión ISO UTC a hora local | `"2026-12-23T19:00:00.000Z"` (GMT-7) y `""` | `"23/12/2026 12:00"` y `"Sin fecha"` | ✅ Aprobada |

### B. Pruebas Funcionales Manuales (Dispositivo Físico)

| ID | Módulo | Flujo Probado | Resultado Esperado | Estado |
| :--- | :--- | :--- | :--- | :--- |
| **FT-01** | Autenticación | Login con credenciales válidas y persistencia JWT | Accede a Home y mantiene sesión al reiniciar la app | ✅ Aprobada |
| **FT-02** | Registro 2FA | Registro y validación de código de 6 dígitos por correo | Completa el alta y redirige correctamente | ✅ Aprobada |
| **FT-03** | Explorar | Búsqueda por texto y filtro por especialidad | Actualiza la lista de clínicas en tiempo real | ✅ Aprobada |
| **FT-04** | Agendar Cita | Selección de fecha (+14 días), horario AM/PM y envío | Crea la cita en la API y aparece en *Próximas* | ✅ Aprobada |
| **FT-05** | Perfil y Logout | Edición de datos personales y cierre de sesión | Actualiza en backend; logout limpia token y WorkManager | ✅ Aprobada |

---

## 2. Evidencias

### Ejecución de Pruebas Unitarias (JUnit 4)
![Resultados JUnit 4](docs/evidencias/tests_junit.png)

### Rediseño de Interfaz (Material Design 3)

#### Autenticación y Registro
| Login | Registro (Parte 1) | Registro (Parte 2) | Verificación (6 dígitos) |
| :---: | :---: | :---: | :---: |
| <img src="docs/evidencias/login.png" width="190" /> | <img src="docs/evidencias/registrar_1.png" width="190" /> | <img src="docs/evidencias/registrar_2.png" width="190" /> | <img src="docs/evidencias/verificacion.png" width="190" /> |

#### Explorar Clínicas y Agendamiento
| Explorar Clínicas | Detalles de Clínica | Solicitar Cita |
| :---: | :---: | :---: |
| <img src="docs/evidencias/explorar.png" width="210" /> | <img src="docs/evidencias/detalles.png" width="210" /> | <img src="docs/evidencias/agendar.png" width="210" /> |

#### Mis Citas y Perfil
| Mis Citas (Próximas) | Mi Historial | Mi Perfil |
| :---: | :---: | :---: |
| <img src="docs/evidencias/mis_citas.png" width="210" /> | <img src="docs/evidencias/mi_historial.png" width="210" /> | <img src="docs/evidencias/perfil.png" width="210" /> |

---

## 3. Seguimiento de Correcciones (Bug & Fix Log)

| ID | Hallazgo / Problema Detectado | Severidad | Corrección Aplicada | Estado |
| :--- | :--- | :---: | :--- | :---: |
| **FIX-01** | Desfase de horas entre la app móvil y la app web al guardar citas | Alta | Estandarización de envío en formato ISO-8601 UTC y conversión a zona horaria local al mostrar | ✅ Resuelto |
| **FIX-02** | Posibilidad de intentar agendar en clínicas sin especialistas activos | Media | Validación previa de `totalEspecialistas > 0` y cobertura con prueba unitaria `UT-02` | ✅ Resuelto |
| **FIX-03** | Riesgo de recibir notificaciones del usuario anterior tras cerrar sesión | Alta | Limpieza de `SharedPreferences`, historial local de estados y cancelación de `WorkManager` en Logout | ✅ Resuelto |
| **FIX-04** | Inconsistencia visual y campos `EditText` sin contraste moderno | Baja | Rediseño completo de las 9 vistas XML con `MaterialCardView`, `TextInputLayout` y paleta unificada (`#F8FAFC` / `#2563EB`) | ✅ Resuelto |
| **FIX-05** | Campo de verificación sin límite estricto de longitud | Baja | Restricción `android:maxLength="6"` y estilo OTP centrado en `activity_verify_code.xml` | ✅ Resuelto |
