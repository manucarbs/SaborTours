\# SaborTours



Aplicación móvil nativa para Android desarrollada para la materia Diseño de Aplicaciones Móviles (DAM235 - UES). Permite explorar restaurantes y su catálogo de productos, guardar favoritos, gestionar reservas y publicar reseñas.



\## Funcionalidades principales



\- \*\*Catálogo de restaurantes y productos:\*\* consulta de establecimientos disponibles y detalle de platillos o productos ofrecidos.

\- \*\*Reservas:\*\* creación, visualización y seguimiento de reservaciones en restaurantes.

\- \*\*Favoritos:\*\* guardado rápido de restaurantes o productos de interés por usuario.

\- \*\*Reseñas:\*\* calificación y comentarios sobre la experiencia en cada lugar.

\- \*\*Gestión de usuarios:\*\* registro e inicio de sesión para asociar reservas, reseñas y favoritos.



\## Stack técnico



\- \*\*Lenguaje:\*\* Java / Kotlin (Android SDK)

\- \*\*Interfaz:\*\* XML Layouts, Material Components, ConstraintLayout, RecyclerView, ViewPager2

\- \*\*Arquitectura y estado:\*\* ViewModel, LiveData

\- \*\*Persistencia local:\*\* Room (SQLite) con DAOs para usuarios, restaurantes, productos, reservas, reseñas y favoritos

\- \*\*Carga de imágenes:\*\* Glide

\- \*\*Servicios:\*\* Google Services (`google-services.json`)



\## Requisitos previos



\- \*\*Android Studio\*\* compatible con \*\*Android Gradle Plugin (AGP) 9.4.1\*\*

\- \*\*Gradle:\*\* 9.6.0 (incluido mediante Gradle Wrapper)

\- \*\*JDK:\*\* 17 o superior

\- Archivo `google-services.json` dentro de `app/`



\## Cómo ejecutar el proyecto



1\. Clona el repositorio y cámbiate a la rama de desarrollo:

&#x20;  ```bash

&#x20;  git clone <URL\_DEL\_REPOSITORIO>

&#x20;  cd SaborTours

&#x20;  git checkout develop



