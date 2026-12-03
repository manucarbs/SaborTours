# SaborTours

Aplicación móvil nativa para Android desarrollada como proyecto académico para la asignatura **Diseño de Aplicaciones Móviles (DAM235)** de la Universidad de El Salvador (UES).

SaborTours permite a los usuarios explorar restaurantes, consultar sus catálogos de productos, guardar favoritos, gestionar reservaciones, realizar pagos y compartir sus experiencias mediante reseñas.

## Funcionalidades principales

- **Catálogo de restaurantes y productos:** exploración de establecimientos disponibles y consulta de información detallada sobre sus platillos y productos.
- **Gestión de reservas:** creación, consulta y seguimiento de reservaciones en restaurantes.
- **Favoritos:** posibilidad de guardar restaurantes y productos de interés para acceder a ellos fácilmente.
- **Reseñas y calificaciones:** publicación de comentarios y valoraciones sobre las experiencias en los establecimientos.
- **Gestión de usuarios:** registro e inicio de sesión para administrar la información personal y asociar reservas, reseñas y favoritos a cada usuario.
- **Pagos en línea:** integración con Stripe para procesar pagos electrónicos de forma segura.
- **Ubicación y mapas:** integración con Google Maps para visualizar ubicaciones de restaurantes y facilitar su localización.

## Tecnologías utilizadas

| Categoría | Tecnología |
|---|---|
| Lenguajes | Java / Kotlin |
| Plataforma | Android SDK |
| Interfaces | XML Layouts |
| Componentes UI | Material Components, ConstraintLayout |
| Listas y navegación | RecyclerView, ViewPager2 |
| Arquitectura | ViewModel, LiveData |
| Base de datos local | Room (SQLite) |
| Acceso a datos | DAO (Data Access Objects) |
| Carga de imágenes | Glide |
| Procesamiento de pagos | Stripe |
| Mapas y geolocalización | Google Maps SDK |
| Servicios de Google | Google Services |

## Requisitos previos

Antes de ejecutar el proyecto, asegúrate de contar con las siguientes herramientas:

- **Android Studio:** versión compatible con Android Gradle Plugin (AGP) 9.4.1.
- **Gradle:** 9.6.0, administrado mediante Gradle Wrapper.
- **JDK:** versión 17 o superior.
- **Google Services:** archivo de configuración `google-services.json` ubicado dentro del directorio `app/`.
- **Google Maps:** configuración de API Key para habilitar los servicios de mapas.
- **Stripe:** configuración de las credenciales necesarias para la integración de pagos.

## Instalación y ejecución

1. Clonar el repositorio:

   ```bash
   git clone <URL_DEL_REPOSITORIO>
   ```

2. Ingresar al directorio del proyecto:

   ```bash
   cd SaborTours
   ```

3. Cambiar a la rama de desarrollo:

   ```bash
   git checkout develop
   ```

4. Configurar Google Services:

   Colocar el archivo `google-services.json` dentro del directorio `app/`.

5. Configurar Google Maps:

   Agregar la API Key correspondiente y verificar que los servicios necesarios estén habilitados en Google Cloud Console.

6. Configurar Stripe:

   Incorporar las credenciales de Stripe mediante el mecanismo de configuración definido por el proyecto. Las claves secretas deben mantenerse fuera del código fuente y del repositorio.

7. Abrir el proyecto desde Android Studio.

8. Esperar a que Gradle sincronice las dependencias y finalice la configuración del proyecto.

9. Seleccionar un dispositivo virtual (emulador) o conectar un dispositivo Android físico.

10. Ejecutar la aplicación utilizando la opción **Run** de Android Studio.

## Estructura del proyecto

La organización del código sigue la estructura estándar de un proyecto Android:

```text
SaborTours/
├── app/
│   ├── src/
│   │   └── main/
│   │       ├── java/
│   │       │   └── edu/sv/ues/dam235/sabortours/
│   │       ├── res/
│   │       └── AndroidManifest.xml
│   ├── build.gradle
│   └── google-services.json
├── gradle/
│   └── wrapper/
├── build.gradle
├── settings.gradle
└── gradlew
```

*Nota: la estructura mostrada es una referencia general de la organización del proyecto.*

## Contexto académico

**Asignatura:** Diseño de Aplicaciones Móviles (DAM235)  
**Institución:** Universidad de El Salvador (UES)  
**Plataforma:** Android

---

**SaborTours** — Explora restaurantes, descubre sabores y comparte experiencias.