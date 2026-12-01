# BlockVoluntariado · Rediseño inspirado en Figma TB1

## Base de esta entrega

- Proyecto fuente utilizado: **BlockVoluntariado-android1.zip** (última copia real del código de la rama `devDiego` recibida en esta conversación).
- Referencia visual: **figma-tb1.zip** (27 pantallas numeradas y 12 tableros de flujo/prototipos).
- Se preservan: paquetes, rutas, módulos de backend, Hilt, Retrofit, Room, DataStore, `MainActivity`, navegación, perfil, logout, música `theme.mp3`, carpeta `test` y `androidTest`.
- **Importante**: el ZIP visual que se generó previamente en otra ejecución no está disponible en esta sesión de archivos. Se han vuelto a incorporar los controles claro/oscuro y ES/EN sobre el código fuente real recibido; esta entrega no pretende ser un diff exacto contra aquel ZIP temporal.

## Bocetos que inspiran pantallas implementadas

| Figma | Adaptación en la aplicación existente |
|---|---|
| 01 Onboarding | Ilustración original del usuario (recorte sin textos), mensaje central y CTA naranja |
| 02 Registro por tipo de usuario | Dos tarjetas seleccionables para Estudiante / Organización-ONG |
| 03 Iniciar sesión | Formularios claros, color institucional y controles de idioma y tema |
| 04–07 Perfil y preferencias | Encabezado de perfil, tarjetas con bordes, controles editables y colores dinámicos |
| 08–09 Discovery y detalle | Búsqueda real por texto, filtros por causa y tarjetas de convocatorias con CTA naranja |
| 10–16 Postulaciones / organización | Colores de estados y navegación coherentes con bocetos, **sin inventar formularios de ONG que la app aún no tiene** |
| 17–21 Actividades y asistencia | Colores de estados, formularios y superficies adaptables |
| 22–25 Logros, certificados y feedback | Pestañas, contrastes y tarjetas ajustados a claro/oscuro |
| 26–27 Notificaciones | Colores de tarjetas, indicadores y encabezado de marca |

**No se simulan funciones de backend ausentes.** Tampoco se adjuntan fotos falsas a convocatorias cuyo modelo original no proporciona una imagen: las tarjetas muestran un icono según la causa real.

## Controles que se conservaron

- **♫ música**: mismo `BackgroundMusicState` y el MP3 original `res/raw/theme.mp3`.
- **☾ / ☀**: estado persistente en `SharedPreferences`, invierte el protagonismo de los colores y la superficie.
- **EN / ES**: preferencia de idioma persistente, reinicia la Activity para aplicar el nuevo idioma. La mayoría de etiquetas literales de las vistas actuales utilizan `bvText`; los textos variables y mensajes del backend se mantienen en el idioma en que llegan.
- **Atrás**, **Cerrar sesión** y navegación original se preservan.

## Instalación segura en tu rama `devDiego`

1. Crea un commit o respaldo de tus últimos cambios en la rama `devDiego`.
2. Cierra Android Studio.
3. Cambia el nombre de tu carpeta `app` actual por `app_respaldo` fuera del repositorio (por ejemplo en el Escritorio).
4. Descomprime `BlockVoluntariado_Bocetos_Figma_APP_Solo.zip`, copia **solo `app`** dentro del proyecto que ya tiene `.git`, `gradle` y `settings.gradle.kts`.
5. Abre **tu proyecto original** en Android Studio, deja sincronizar y ejecuta **Build > Rebuild Project**.
6. Verifica Pixel 8: onboarding → registro → login → discovery → detalle → postulaciones → actividades → perfil → logout. Prueba también música, EN/ES y modo oscuro.
7. Si el build falla, abre Build Output y corrige antes de hacer un commit.
8. Crea el commit: `git add app` y `git commit -m "style(ui): bring BlockVoluntariado closer to Figma TB1 mockups"` y `git push origin devDiego`.

## Comprobaciones realizadas

- Revisión de sintaxis con compilador Kotlin (diagnósticos de parser; sin errores sintácticos encontrados).
- Integridad de XML (incluidos recursos en inglés).
- Conservación de `test`, `androidTest` y de la música.
- **No se pudo compilar ni ejecutar Android aquí**: faltan SDK y dependencias Gradle, por lo que deberás ejecutar `Build > Rebuild Project` en tu máquina.

## Carpeta del proyecto completo

`BlockVoluntariado_Bocetos_Figma_Proyecto.zip` es una copia de revisión que NO incluye `.git`, `.gradle`, `.idea`, `build` ni `local.properties` para evitar repositorios Git anidados o rutas locales inválidas. Si ya tienes el repositorio clonado, **es más seguro usar solo el ZIP de `app`**.
