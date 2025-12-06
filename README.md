# PetCare 🐾

Aplicación móvil Android desarrollada en Kotlin + Jetpack Compose para ayudar a los tutores de mascotas a:

- Registrar y gestionar sus mascotas.
- Buscar veterinarias cercanas en caso de emergencia.
- Escanear textos de alimentos con la cámara (ML Kit).
- Consultar datos desde una API externa (GET).
- Guardar información en Firebase Firestore (CRUD completo).

---

## 1. Contexto del proyecto

Este proyecto fue desarrollado como parte de la **Prueba 3** de la asignatura, tomando como base la versión anterior (Prueba 2) y agregando:

- Integración con **Firebase Firestore** para CRUD de mascotas y alimentos.
- Integración con una **API externa REST (GET)** para mostrar datos de ejemplo (cat facts).
- Funcionalidades adicionales como **búsqueda de veterinarias cercanas** usando la ubicación y Google Maps.

El objetivo principal es construir una app funcional que demuestre:

- Consumo de servicios externos.
- Uso de servicios en la nube (Firebase).
- Buenas prácticas de arquitectura y pruebas básicas.

---

## 2. Requerimientos

### Requerimientos funcionales principales

- RF01: El usuario puede **registrar una cuenta** y **autenticar** su acceso (Login/Registro con DataStore).
- RF02: El usuario puede **registrar nuevas mascotas** (CREATE).
- RF03: El usuario puede **listar sus mascotas** almacenadas en Firebase (READ).
- RF04: El usuario puede **editar la información** de una mascota (UPDATE).
- RF05: El usuario puede **eliminar mascotas** (DELETE).
- RF06: El usuario puede **escanear texto** desde etiquetas de alimento usando la cámara (ML Kit) y guardar los resultados en Firebase.
- RF07: El usuario puede **consumir una API externa** (GET) para mostrar datos de ejemplo (Cat Facts).
- RF08: El usuario puede **buscar veterinarias cercanas**, usando su ubicación actual y Google Maps.

### Requerimientos no funcionales

- RNF01: La app debe ser intuitiva y usable por usuarios no técnicos.
- RNF02: La información crítica debe mantenerse incluso si la app se cierra (uso de Firebase y DataStore).
- RNF03: El tiempo de respuesta de las operaciones de red debe ser razonable (< 3 segundos en condiciones normales).

---

## 3. Tecnologías utilizadas

- **Lenguaje:** Kotlin
- **UI:** Jetpack Compose + Material 3
- **Persistencia local:** DataStore Preferences
- **Backend en la nube:** Firebase Firestore
- **Cámara y análisis de imágenes:** CameraX + ML Kit (Text Recognition)
- **Ubicación:** Google Play Services Location
- **Red / API externa:** Retrofit + OkHttp + Gson
- **Gestión de dependencias:** Gradle (KTS)
- **Control de versiones:** Git + GitHub

---

## 4. Estructura del proyecto

- `app/src/main/java/cl/duoc/petcare/`
  - `MainActivity.kt` → Punto de entrada, navegación.
  - `HomeShell.kt` → Contenedor con bottom bar (Inicio, Perfil, Emergencia, Noticias).
  - `LoginScreen.kt`, `RegisterScreen.kt` → Autenticación básica.
  - `PetListScreen.kt` → Lista de mascotas (lectura desde Firebase).
  - `AddPetScreen.kt` → Formulario para crear mascotas.
  - `ScanFoodScreen.kt` → Escaneo de alimentos con cámara + ML Kit.
  - `VetEmergencyScreen.kt` → Búsqueda de veterinarias cercanas usando Maps.
  - `PetNewsScreen.kt` → Vista con datos desde API externa.
  - `ProfileScreen.kt` → Perfil de usuario y resumen de sus mascotas.

- `app/src/main/java/cl/duoc/petcare/data/repository/`
  - `FirebasePetRepository.kt` → CRUD de mascotas en Firestore.
  - `FoodFirebaseRepository.kt` → CRUD de alimentos en Firestore.
  - `PetNewsRepository.kt` → Lógica para consumir la API externa.

- `app/src/main/java/cl/duoc/petcare/data/remote/`
  - `RemoteClient.kt`, `PetNewsApi.kt`, `PetNewsDto.kt`

- `app/src/main/java/cl/duoc/petcare/model/`
  - `Pet.kt` → Modelo de mascota.

---

## 5. Configuración del proyecto (clonado y ejecución)

### 5.1. Clonar el repositorio
5.2. Abrir en Android Studio

Abrir Android Studio → Open → selecciona la carpeta del proyecto.

Esperar a que Gradle termine de sincronizar.

5.3. Configurar Firebase

Crear/usar un proyecto en Firebase Console
.

Agregar una app Android con:

Package name: cl.duoc.petcare

Descargar el archivo google-services.json y colocarlo en:

app/google-services.json

Verificar que el plugin de Google Services está en build.gradle (module).

6. Funcionalidades implementadas

✅ CRUD de mascotas en Firebase Firestore (colección pets).

✅ CRUD de alimentos escaneados (colección foods).

✅ Login / Registro de usuarios con DataStore.

✅ API externa GET (Cat Facts).

✅ Búsqueda de veterinarias cercanas con ubicación + Google Maps.

✅ Escaneo de texto con ML Kit y guardado automático en Firestore.

7. Pruebas, resultados y mejoras

Se realizaron pruebas manuales sobre:

Creación, edición y eliminación de mascotas.

Persistencia de datos en Firestore.

Consumo de la API externa (respuesta exitosa y manejo de errores básicos).

Uso de la cámara y reconocimiento de texto.

Navegación entre pantallas y retorno desde Google Maps a la app.

Mejoras futuras:

Validar mejor los campos de formularios.

Implementar autenticación real con Firebase Auth.

Mejorar manejo de errores y mostrar mensajes de estado al usuario.

Internacionalización (soporte completo español/inglés).

8. APK y empaquetado

El APK de la versión release se generó desde:

Build → Generate Signed Bundle / APK → APK

Se configuró un keystore local para firmar la app.

(Opcional) Enlace de descarga del APK si se comparte en Drive.

9. Enlaces

📦 Repositorio GitHub: https://github.com/18mili/PetCare.git

🔥 Firebase Firestore: capturas se incluyen en el anexo del informe.

🌐 API externa usada: https://catfact.ninja/fact

```bash
git clone https://github.com/tu-usuario/PetCare.git
cd PetCare
