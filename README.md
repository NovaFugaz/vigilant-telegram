# BexAI Inventario

Aplicación móvil para Android desarrollada en **Kotlin** y **Jetpack Compose** orientada a la gestión integral de inventarios, control de stock, recepción de mercadería y seguimiento de operadores mediante autenticación por código y PIN. Construida siguiendo principios de arquitectura moderna (**MVVM + Clean Architecture + Repository Pattern**), como parte de la **Evaluación Final Transversal (EFT)** de la asignatura **DSY1105 - Desarrollo de Aplicaciones Móviles (DUOC 2026)**.

---

## Integrantes del Equipo

- **Elba Sánchez** - *Desarrolladora Android / Backend*
- **Ignacia Padilla** - *Desarrolladora Android / UI-UX*

---

## Características Principales y Funcionalidades por Rol

La aplicación contempla **4 roles de usuario** con permisos y flujos diferenciados según las reglas de negocio del sistema:

### 1. Operador
- **Gestión de Jornada**: Inicio y cierre de turno con registro de horario y métricas de desempeño.
- **Asignación de Tareas**: Visualización y ejecución de tareas de conteo, reposición y auditoría de pasillos.
- **Métricas en Tiempo Real**: Visualización de ítems contados, velocidad de procesamiento y efectividad de la jornada.
- **Registro de Conteos Físicos**: Ingreso rápido de existencias en estantes y bodegas.

### 2. Encargado de Bodega
- **Control de Stock y Catálogo**: Consulta detallada de productos por SKU, categoría y ubicación en bodega.
- **Descalces y Diferencias de Bodega**: Identificación de discrepancias entre el conteo físico y el sistema, con opciones para rectificar o solicitar aprobación.
- **Escáner Nativo de Código de Barras / QR**: Búsqueda instantánea de productos mediante la cámara del dispositivo.
- **Solicitudes de Reposición**: Creación, seguimiento y actualización del estado de solicitudes de mercadería.

### 3. Gerencia
- **Tablero de Control (KPIs)**: Indicadores ejecutivos de ocupación de centros de distribución, productos críticos y nivel de servicio por tienda.
- **Balance Financiero Comparativo**: Gráficos y análisis de movimientos de inventario mensuales y anuales.
- **Exportación de Reportes en PDF**: Generación e integración nativa de documentos PDF con resúmenes gerenciales (`GerenciaPdfExporter`).
- **Indicadores Económicos Externos**: Consulta en tiempo real del valor de la UF y el Dólar para valorización de inventario.

### 4. Soporte / Administrador
- **Gestión de Usuarios y Operadores**: Alta, modificación y asignación de roles/sucursales a los miembros del equipo.
- **Solicitudes de Recuperación**: Atención y resolución de solicitudes de restablecimiento de PIN de acceso.
- **Centro de Alertas del Sistema**: Gestión de avisos por quiebres de stock, discrepancias graves y alertas operativas.

---

## Integración de Recursos Nativos del Dispositivo

La aplicación accede de forma segura y optimizada a al menos dos recursos nativos del dispositivo Android:

1. **Cámara del Dispositivo (CameraX + ML Kit Barcode Scanning)**:
   - Utilizada en la pantalla de escáner (`ScannerScreen.kt` y `CameraPreview.kt`) para la lectura en tiempo real de códigos de barra (EAN-13, EAN-8, Code 128) y códigos QR de los productos en bodega.
2. **Respuesta Háptica / Vibrador (`Vibrator` / `VibratorManager`)**:
   - Implementada mediante `VibrationHelper.kt` para emitir patrones de vibración al detectar escaneos exitosos, errores de lectura o confirmación de acciones críticas.
3. **Permisos Dinámicos Nativos**:
   - Gestión de permisos en tiempo real (`RequestCameraPermission.kt`) cumpliendo con las pautas de seguridad de Android.

---

## Arquitectura del Proyecto

El proyecto sigue una estructura modular orientada a capas desacopladas (**Clean Architecture + MVVM**):

```text
com.bexai.bexaiinventory/
│
├── data/
│   ├── local/          # Base de datos Room (AppDataBase), Daos (Operador, Producto, Tarea, etc.) y Entidades
│   ├── remote/         # DTOs, Servicios Retrofit (Auth, Inventory, Reporte, Indicadores) e Interceptores (AuthInterceptor)
│   ├── mapper/         # Mapeadores entre modelos de red/BD y modelos de dominio
│   └── repository/     # Implementación concreta de repositorios (Offline-First / Sync)
│
├── domain/
│   ├── model/          # Entidades puras de dominio y Enums (Rol, Producto, Tarea, Alerta, etc.)
│   ├── repository/     # Interfaces de los repositorios
│   └── usecase/        # Casos de uso de la aplicación
│
├── presentation/
│   ├── navigation/     # Configuración de rutas (Screen, AppNavHost, AppNavigation)
│   ├── ui/
│   │   ├── components/ # Componentes reutilizables (Buttons, FormTextField, CameraPreview, Cards, Dialogs)
│   │   ├── theme/      # Tema visual Material 3 (Color, Type, Theme)
│   │   └── view/       # Pantallas composables (LoginScreen, HomeOperadorScreen, BodegaStockScreen, GerenciaTableroScreen, SoporteMainScreen, ScannerScreen, etc.)
│   └── viewmodel/      # ViewModels con StateFlow/UI State (LoginViewModel, StockViewModel, GerenciaViewModel, etc.)
│
├── di/                 # Módulos de Inyección de Dependencias con Hilt (DataBaseModule, NetworkModule, IndicadoresNetworkModule)
└── util/               # Clases de soporte nativo y utilitarios (VibrationHelper, GerenciaPdfExporter)
```

---

## Endpoints y Servicios Web

### 1. Microservicios Propios (Backend Spring Boot)
- **Base URL**: `https://bexai-inventario-deployment.up.railway.app/`
- **Autenticación (`AuthApiService`)**:
  - `POST /api/auth/login` - Autenticación por código de operador y PIN.
  - `GET /api/auth/me` - Obtención de perfil del usuario en sesión.
  - `POST /api/auth/validar-token` - Validar vigencia de token JWT.
- **Gestión de Inventario (`InventoryApiService`)**:
  - `GET /api/inventory/productos` - Listar catálogo de productos con búsqueda y paginación.
  - `POST /api/inventory/productos` - Crear nuevo producto en el catálogo.
  - `GET /api/inventory/productos/{sku}` - Consultar detalle de un producto por SKU.
  - `PUT /api/inventory/productos/{sku}` - Actualizar datos de un producto.
  - `PATCH /api/inventory/productos/{sku}/stock` - Modificar nivel de stock.
  - `DELETE /api/inventory/productos/{sku}` - Eliminar producto.
  - `GET /api/inventory/productos/codigo/{codigo}` - Buscar producto por código de barra/QR escaneado.
  - `GET /api/inventory/tareas` - Listar tareas asignadas al operador.
  - `PATCH /api/inventory/tareas/{id}/completar` - Marcar tarea de inventario como completada.
  - `GET /api/inventory/metricas/jornada/{codigo}` - Consultar métricas de jornada.
  - `GET /api/inventory/alertas` - Listar alertas de stock/sistema.
  - `POST /api/inventory/alertas` - Emitir nueva alerta.
  - `PATCH /api/inventory/alertas/{id}/atender` - Marcar alerta como atendida.
  - `DELETE /api/inventory/alertas/{id}` - Eliminar alerta.
  - `GET /api/inventory/solicitudes` - Listar solicitudes de reposición por sucursal.
  - `POST /api/inventory/solicitudes` - Emitir solicitud de reposición de mercadería.
  - `PATCH /api/inventory/solicitudes/{id}/estado` - Cambiar estado de solicitud.
  - `DELETE /api/inventory/solicitudes/{id}` - Cancelar/eliminar solicitud.
  - `GET /api/inventory/conteos` - Listar registros de conteos físicos y descalces.
  - `POST /api/inventory/conteos` - Registrar conteo físico realizado.
  - `PATCH /api/inventory/conteos/{id}/aprobar` - Aprobar ajuste por diferencia de bodega.
  - `PATCH /api/inventory/conteos/{id}/rechazar` - Rechazar ajuste de conteo.
- **Reportes Gerenciales (`ReporteApiService`)**:
  - `GET /api/report/reportes/gerencial/summary` - Resumen de métricas y KPIs ejecutivos.
  - `GET /api/report/reportes/gerencial/capacidad-centros` - Estado de capacidad y ocupación de bodegas.
  - `GET /api/report/reportes/gerencial/tiendas` - Resumen de stock por sucursales/tiendas.
  - `GET /api/report/reportes/gerencial/balance` - Balance comparativo de movimientos.

### 2. API Externa Pública
- **Base URL**: `https://findic.cl/` (`IndicadoresApiService`)
  - `GET /api/dolar` - Cotización actual e histórica del Dólar (USD).
  - `GET /api/uf` - Valor de la Unidad de Fomento (UF).

---

## Requisitos del Sistema

- **Android Studio**: Ladybug / Koala o superior (soporte para AGP 8+ y KSP).
- **Lenguaje**: Kotlin 2.0+
- **JDK**: Java Development Kit 17
- **SDK Mínimo**: Android 7.0 (API Level 24)
- **SDK Objetivo / Compile SDK**: Android 15 / 16 (API Level 37)

---

## Compilación y Ejecución

1. **Clonar el Repositorio**:
   ```bash
   git clone https://github.com/tu-usuario/bexai-inventario-android.git
   cd bexai-inventario-android
   ```
2. **Abrir en Android Studio**: Selecciona la opción *Open* y navega hasta la carpeta raíz del proyecto.
3. **Sincronizar Gradle**: Espera a que finalice el proceso `Sync Project with Gradle Files`.
4. **Ejecutar la App**:
   - Conecta un dispositivo físico con depuración USB habilitada o inicia un Emulador (API 24+).
   - Presiona `Shift + F10` o el botón **Run 'app'**.

---

## Pruebas Unitarias y Cobertura de Código

El proyecto incluye un amplio conjunto de pruebas unitarias implementadas con **JUnit 5**, **Kotest**, **MockK**, **Turbine** y **Robolectric**, cubriendo ViewModels, Repositorios, Mapeadores y Lógica de Dominio.

### Ejecución de Pruebas:
```bash
./gradlew testDebugUnitTest
```

### Generación de Reporte de Cobertura con JaCoCo:
```bash
./gradlew jacocoReporte
```
El reporte HTML generado estará disponible en:
`app/build/reports/jacoco/jacocoReporte/html/index.html`

---

## Archivo APK Firmado y Llave de Firma (.jks)

- **APK Firmado en Release**: [`app/release/app-release.apk`](app/release/app-release.apk) (o generado vía `./gradlew assembleRelease`).
- **Archivo de Keystore (.jks)**: [`keystore/bexai-release-key.jks`](keystore/bexai-release-key.jks)
- **Configuración Gradle**: La firma digital se encuentra estructurada en el archivo [`app/build.gradle.kts`](app/build.gradle.kts) mediante el bloque `signingConfigs`.

---

## Código Fuente y Repositorios

- **Aplicación Móvil (Android)**: Repositorio actual ([`https://github.com/tu-usuario/bexai-inventario-android`](https://github.com/tu-usuario/bexai-inventario-android)).
- **Backend / Microservicios (Spring Boot)**: Repositorio de Microservicios ([`https://github.com/tu-usuario/bexai-backend-microservices`](https://github.com/tu-usuario/bexai-backend-microservices)).

---

## Evidencia de Trabajo Colaborativo (GitHub & Trello)

- **Historial de Commits**: La participación activa y distribuida de los integrantes se encuentra evidenciada en el historial de commits del repositorio público de GitHub.
- **Planificación en Trello**: Tablero de seguimiento y metodología Kanban disponible en:
  [Tablero de Trello - BexAI Inventario](https://trello.com/b/ejemplo/bexai-inventario-dsy1105)
