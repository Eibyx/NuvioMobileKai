# Sincronización con el oficial y con luqman (23-dic-2026)

Dos fusiones en `kai-sync-beta10`, sin rebase: primero el **oficial** (`cmp-rewrite`, 1.1.0-beta.10; 14 conflictos) y después **luqman** (`enhanced`, 1.1.0-beta.10; 20 conflictos, casi todos de su propia fusión del oficial). Release 4.8.0.

## Decisiones

| Tema | Qué se hizo |
|---|---|
| Panel de sincronización de subtítulos | Se conecta en el reproductor de Kai: pulsación larga en un subtítulo de la lista abre el panel; pulsación larga en el botón de subtítulos (barra configurable y botones clásicos) los activa o desactiva. `selectAddonSubtitleByUser` delega en `selectAddonSubtitle` de Kai (archivos locales y biblioteca de subtítulos). |
| ASS externo en ExoPlayer | Se mantiene la ruta de Kai (`aiostreamsAss`, libmpv sobre ExoPlayer); la pista externa de libass del oficial no se usa para ASS. |
| Inicio | El héroe sigue siendo el de Kai (el oficial quitó el botón "Ver detalles" del suyo). Esqueleto de carga de Kai. |
| Capítulos | Créditos de hasta 15 min (oficial) y endings sin límite (Kai). |
| Fuentes | Pulsación larga: nube de Kai y fuentes de servidor que necesitan preparación (oficial). |
| Visto (luqman) | Se aplica "no borrar el historial del tracker cuando sale un episodio nuevo" también en las llamadas propias de Kai (`importedHits`). |
| Vista previa de la barra | Sigue siendo la de Kai; la tira de fotogramas en el diseño clásico de luqman no se conecta. |
| Strings en español | 25 traducciones nuevas en `values-es/strings_sync_beta10.xml`. |

## Arreglos propios de esta versión

- `StarvationSafeLoadControl`: ExoPlayer sigue cargando con menos de 5 s por delante aunque el tope de bytes esté lleno (el búfer de atrás del modo "búfer de mpv" lo llenaba y se quedaba cargando para siempre).
- Read-ahead: un cierre de conexión antes del final del archivo es un error (ExoPlayer reabre), no un fin de archivo.
- `PlaybackReopenSession`: tras dos reaperturas más en el mismo punto (±10 s) se muestra el error en lugar de repetir el trozo en bucle.
- MPV: tras añadir un subtítulo local o de la carpeta a mitad del video, salto exacto a la posición actual para que se dibuje la línea que ya estaba en pantalla; mpvlib 1.1.11.8 (mpv 0.42, sin cambios de API).

# Sincronización con el oficial y con luqman (16-dic-2026)

Dos fusiones en `kai-sync-beta9`, sin rebase: **luqman** (`enhanced`, 1.1.0-beta.8; 23 conflictos) y después el **oficial** (`cmp-rewrite`, 1.1.0-beta.9; 35 conflictos). Release 4.7.0.

## Decisiones

| Tema | Qué se hizo |
|---|---|
| Splash | El oficial movió los estilos a `values/themes.xml` (`Theme.SplashScreen`). Las variantes Light/System/Gold de Kai van ahí; `values-v31/themes.xml` se borra. `MainActivity` sigue siendo la de Kai (solo se añade `TraktSyncStorage`). |
| Fuente | `AppFont` de luqman pasa a llamarse `CustomAppFont` (choca con el enum de Kai). Si hay fuente instalada, gana sobre Nuvio/Sistema. La fila va en Apariencia → Texto. |
| Ajustes | Se mantiene la organización de Kai: Catálogos (nueva página) y Colecciones en Diseño. |
| Vista previa de la barra | Controlador, overlay y `PlayerTimeline` de Kai; la tira de fotogramas de luqman (sobre todo iOS) no se conecta. |
| AniList | Enlaces por temporada de Kai + búsqueda por título de luqman cuando no hay IDs. |
| Calificaciones | Se quedan los proveedores de Kai (`TraktRatingsProvider`, `SimklRatingsProvider`); se borran `TraktRatings.kt`, su test y el selector de "fuente de calificaciones" del oficial. |
| Trakt | `TraktProgressRepository` se borra (el oficial lo cambió por el motor de instantáneas). `TraktHistoryService` recibe los ítems mapeados con `TrackingAnimeIdMapper`. |
| Simkl | Se mantiene la deduplicación por Simkl ID de Kai en `mergeDelta`. |
| Detalles | `MetaDetailsScreen` es el de Kai; se portan a mano re-vistas, `showUnairedNextUp`, orden de calificaciones y `preferredProviderId`. |
| Botón de saltar | Siempre "Skip" (`player_skip`, también en español). |
| Textos | 82 traducciones nuevas en `values-es/strings_sync_beta9.xml`. |

# Sincronización con el oficial y con luqman (10-dic-2026)

Dos fusiones en `kai-sync-beta7`, sin rebase: **luqman** (`enhanced`, su 1.1.0-beta.6, unos 50 commits propios más el oficial que traía) y después el **oficial** (`cmp-rewrite`, 1.1.0-beta.7, 2 commits más). 24 archivos en conflicto con luqman y 2 con el oficial. Release 4.6.0.

## Qué entró

| Cambio | De | Notas |
|---|---|---|
| Calendario de episodios (mes y agenda), avisos de estreno, estrenos en Continuar viendo | Oficial | |
| «¿Sigues viendo?» tras varios episodios automáticos | Oficial | |
| Precarga del siguiente episodio antes del botón de créditos; vigilancia del arranque de libmpv; reintento con otro User-Agent ante 403/428 | Oficial | Llevado al mpv de Kai (mpvRx); `idle` ya es `yes` por defecto en libmpv. |
| ClearKey DRM (ExoPlayer y mpv) | Oficial | |
| Inicio: marca de «En la biblioteca» y seguir el orden de los add-ons; reordenar add-ons arrastrando | Oficial | La tarjeta compacta de Kai cambia las flechas por el asa de arrastre. |
| Subtítulos de la respuesta de streams, orden como en TV, «solo idiomas preferidos» sin vaciar la lista | Oficial | La selección de mis carpetas sigue antes que la de add-ons. |
| Tráilers con enlace directo | Oficial | |
| Descargas de servidores de medios desde el archivo original | Oficial | Añadido al manejador de descargas de Kai (nube, debrid, servidores). |
| WebDAV en Integraciones y en la biblioteca Nube | luqman | |
| Última fuente usada marcada en Streams | luqman | |
| Descargas inteligentes con alcance de fuentes | luqman | |
| Cualquier reproductor instalado como externo; evitar notch opcional; zoom con dos dedos continuo | luqman | |
| Memoria: caché de metadatos limitada (30 títulos / 1.500 episodios), cachés liberadas con poca memoria, plugins acotados en tiempo y concurrencia, aviso antes de 4K con poca memoria | luqman | |
| Página para probar proveedores de plugins | luqman | |
| Icono dorado | Oficial | Con sus variantes claro/sistema de la pantalla de inicio de Kai. |
| Traducciones | Ambos | En español manda Kai; los textos nuevos están en `strings_sync_beta7.xml`. |

## Qué se quedó de Kai

| Kai | Notas |
|---|---|
| mpv de mpvRx (`mpvlib` 1.1.3) y `MpvSurfaceView` borrado | El oficial pasa a `mpv-android-lib` 0.2.2. |
| AAR de Media3 de Kai | No entra `lib-extractor-release.aar` del oficial. |
| Opciones de subtítulos y fuentes de mpv (carpetas de subtítulos, `embeddedfonts`, `sub-codepage`) | Sin los márgenes fijos de luqman ni sus `glsl-shaders`. |
| Modo nocturno | Se queda el nivel de los ajustes (luqman quitó el botón de la barra). |
| Capítulos de ExoPlayer activados por defecto, transparencia del glass de Streams 0.55 | |

# Sincronización con el oficial y con luqman (17-nov-2026)

Dos fusiones en `kai-sync-110`, sin rebase: **luqman** (`enhanced`, su 1.1.0-beta.1) y después el **oficial** (`cmp-rewrite`, después de su 1.0.0). 11 archivos en conflicto con luqman y 3 con el oficial. Primera release sin `-beta`: 4.0.0.

## Qué entró

| Cambio | De | Notas |
|---|---|---|
| Plex Media Server y Silo como servidores | Oficial | En el mismo sistema de servidores que TeraBox y Drive. |
| Biblioteca: lista y tipo recordados por perfil; filtros de género, año y visto | Oficial | |
| Addons de seguimiento de Stremio (reproducción y biblioteca) | Oficial | Con aviso de consentimiento. |
| Subtítulos con estilo: colores, nueve posiciones, cursiva/negrita/subrayado y grosor del contorno | Oficial | |
| Siguiente fuente si falla también para el episodio siguiente; controles de abajo sin los márgenes de gestos | Oficial | |
| TorBox: respuestas de caché por hash alternativo | Oficial | |
| Descargas por temporada, cola de descargas y almacenamiento | luqman (Ronak Sanpui) | Ya no hay modo descarga en Streams: la búsqueda de subtítulos de mis carpetas se hace siempre. |
| «Más como esto» al terminar una película y TMDB si Simkl no tiene; imagen de la serie si falla la del episodio | luqman | |
| Traducciones: ucraniano, chino simplificado, portugués de Brasil, hebreo, urdu | Oficial | |

## Qué se quedó de Kai

| Kai | Notas |
|---|---|
| mpv de mpvRx (`mpvlib` 1.1.3) | El oficial pasa a `mpv-android-lib` 0.2.1, otra librería. |
| Publicación (`mobile-release.yml`, `release-metadata.sh`), versión, README, `store.json` | Desde la 4.0.0 la etiqueta y la versión son la versión sola (`4.0.0`, no `4.0.0-beta`); las notas siguen empezando tras la 3.5.1-beta. |
| Portada de Ajustes (organización de Kai) | Descargas sigue donde estaba en Kai. |
| `combinedSeriesPrimaryAction` (AniList) en la ficha | |

# Sincronización con el oficial y con luqman (15-nov-2026)

Dos fusiones en `kai-sync-100`, sin rebase: **luqman** (`enhanced`, su 0.6.13) y después el **oficial** (`cmp-rewrite`, su 1.0.0). 12 archivos en conflicto con luqman y 4 con el oficial (solo publicación).

## Qué entró

| Cambio | De | Notas |
|---|---|---|
| Pantalla de carga del reproductor: cada paso del arranque (crear el reproductor, abrir el stream, cargar) | Oficial | Con «Mostrar estado de carga». En mpv sobre el `MPVLib` de mpvRx. |
| Inicio: menos recomposiciones al arrancar | Oficial | Lo de `HomeScreen`; la carga de catálogos sigue siendo la de Kai. |
| Logo de la app decodificado en segundo plano | Oficial | Con el logo del tema claro de Kai. |
| Cuadrículas de pósters: 6 por fila en horizontal, 7 en tablets | luqman | Sustituye el cálculo de columnas propio de Kai en las carpetas. |
| Simkl como fuente de «Más como esto» | luqman | |
| Traducciones (francés, vietnamita), iOS (Dolby Vision en PiP, MPVKit) | Oficial / luqman | |

## Qué se quedó de Kai

| Kai | Notas |
|---|---|
| Publicación: `mobile-release.yml`, `release-metadata.sh` (etiqueta `-beta`), versión y `store.json` | El oficial pasa a releases estables y beta con `CURRENT_PROJECT_VERSION`; `android-release.yml` y `update-store-source.yml` siguen fuera. |
| Carga del inicio (`HomeRepository`) y aspecto cinemático de Streams | Como en la 3.5.0: la fusión suave de la cabecera de episodio de luqman no entra. |
| Atajos de teclado | luqman añadió también el volumen; queda una sola vez. |

# Sincronización con el oficial y con luqman (14-nov-2026)

Dos fusiones en `kai-sync-0612` (después en `kai`), sin rebase: primero **luqman** (`enhanced`, hasta el 14-nov, con el oficial hasta su 0.6.12-beta) y después los 12 commits del **oficial** (`cmp-rewrite`) que luqman aún no tenía. 15 archivos en conflicto con luqman y 7 con el oficial.

## Qué entró

| Cambio | De | Notas |
|---|---|---|
| Siguiente fuente si una falla: si la fuente elegida automáticamente falla o no arranca a tiempo, se prueba la siguiente | Oficial | En Reproducción. No se puede activar a la vez que «Cambiar de motor automáticamente si falla la reproducción». |
| Búsqueda de streams compartida entre la pantalla de streams y el panel de fuentes del reproductor; caché de debrid comprobada una vez por búsqueda | Oficial | Incluye las fuentes de servidor, y con ellas TeraBox y Drive. Los registros `Streams/AddonFetch` y `Streams/PluginFetch` de Kai pasan a `StreamSearchSessions`. |
| Enlaces de debrid con token reutilizados y vueltos a resolver al caducar | Oficial | |
| Seguir viendo: «Al elegir» (stream, ficha o ficha solo para próximos) y quitar de «A continuación» por id | Oficial | |
| Teclado: volumen con las flechas arriba y abajo | Oficial | Sobre los atajos de Kai (`PlayerKeyboardShortcuts`), no los del oficial. |
| Capítulos en mpv y título del capítulo; errores de ExoPlayer y mpv como NuvioTV, con el estado HTTP | Oficial | Capítulos activados por defecto, como en Kai. `MpvErrorLog` usa el `MPVLib` de mpvRx. |
| Blu-ray en bruto en ExoPlayer (títulos del disco) | luqman (chrisk325) | |
| TV en directo: carga infinita y pantalla negra; selector de calidad HLS | luqman | |
| Simkl OAuth v2, botón de IMDb de Discord, marcas de stream sincronizadas antes de la descarga | luqman | |
| Preferencias de subtítulos por dispositivo | luqman | Con exportación de ajustes y borrado de perfil. |
| Cristal estático con la imagen de la serie en la pantalla de streams | luqman | Sobre el cristal de Kai. |
| Afinado de líneas de Anime4K en ExoPlayer más fuerte, iOS, traducciones | luqman / oficial | |

## Qué se quedó de Kai

| Kai | Notas |
|---|---|
| Aspecto cinemático y claro de la ficha (móvil y tablet) y de Streams | luqman lo cambió (sin difuminado, velo 0.36); Kai mantiene el suyo. |
| Miniaturas de la barra (`SeekPreviewController`) | Las de luqman (precarga, pausa al cargar) chocan con el índice de Kai. |
| Carga del inicio (`HomeRepository`) | Kai ya evita el parpadeo del destacado («el destacado nunca se queda vacío»); el arreglo del oficial es para lo mismo. |
| Opacidad del cristal de los streams (0.55) | luqman la bajó a 0.45. |

# Sincronización con el oficial y con luqman (10-nov-2026)

Una sola fusión en `kai`, sin rebase: **luqman** (`enhanced`) ya había fusionado el **oficial** (`cmp-rewrite`) hasta su 0.6.11-beta, así que con luqman entra todo: unos 129 commits (de luqman, del oficial y de sus colaboradores). Hubo 15 archivos en conflicto.

## Qué entró

| Cambio | De | Notas |
|---|---|---|
| Anime4K en ExoPlayer: escalado 2x y afinado de líneas (#337) | luqman | En Reproducción → Vídeo, sección Mejora de anime. Solo con ExoPlayer; con mpv siguen los Shaders de Kai. |
| Velocidad de descarga en la pantalla de carga | luqman | ExoPlayer cuenta los bytes de la red; mpv lee `cache-speed`. |
| Detalle de los errores de mpv en la pantalla de error | Oficial | Las tres últimas líneas de error de mpv, sin URLs, junto al error del archivo. |
| Logo del título en el reproductor, fondos de cristal de los controles y botones de saltar opcionales | luqman | En Reproducción → Interfaz. |
| AutoSync sin idioma preferido, subtítulos forzados y AutoSync activados por defecto | Oficial | Textos en español de luqman. |
| Transición suave de la cabecera de la ficha (fondo de color dominante) | luqman | Dentro de la condición de Kai: con el fondo cinemático no hay banda. |
| nuvio-libass en ExoPlayer: modos de renderizado (superposición, efecto de vídeo), resolución, reconstrucción del reproductor al elegir un ASS y AutoSync de subtítulos ASS | luqman | Añadido después de la fusión. Activado por defecto, en Reproducción → Subtítulos → Renderizado de subtítulos. Se combina con Anime4K de ExoPlayer. |
| Encuadre horizontal inteligente del destacado, iOS (memoria, PiP), TV en directo, búsqueda, traducciones | Oficial / luqman | Sin cambios de Kai. |

## Qué se quedó de Kai

| Kai | Notas |
|---|---|
| Detección de anime de Auto (géneros en varios idiomas, japonés, AniList) | El oficial la sacó a `isAnimeContent`; ahora usa las reglas de Kai. |
| libass de libmpv para ASS en ExoPlayer | Se queda como interruptor aparte y experimental (desactivado por defecto). Si está activado, manda sobre nuvio-libass, como en luqman. |
| mpvlib de mpvRx, Shaders, búfer de mpv, registros de mpv | El reproductor mpv sigue siendo el de Kai. |
| Botones de la ficha y fondo de Streams del tema claro, velo cinemático de Kai, versión 3.2.x | En oscuro, los botones usan el color translúcido del oficial sobre el fondo. |

## Qué se descartó y por qué

| Descartado | Por qué |
|---|---|
| Anime4K de luqman en mpv (`glsl-shaders` propios) | Chocaría con los Shaders de Kai, que ya ponen Anime4K en mpv. |
| Velo cinemático del oficial (0.48) | Kai mantiene el suyo por legibilidad. |

# Sincronización con el oficial y con luqman (5-nov-2026)

Una sola fusión en la rama `kai`, sin rebase: **luqman** (`luqmanfadlli/NuvioMobile-Enhanced`, rama `enhanced`) ya había fusionado el **oficial** (`NuvioMedia/NuvioMobile`, rama `cmp-rewrite`) hasta su 0.6.8-beta, así que con luqman entra todo: unos 42 commits propios de luqman y los 20 del oficial. Hubo 25 archivos en conflicto.

## Qué entró

| Cambio | De | Notas |
|---|---|---|
| Retardo del audio en el reproductor (Android), recordado por salida (altavoz, cable, cada Bluetooth) | Oficial | ExoPlayer con su `AudioDelayMediaSource`; mpv con `audio-delay`. Ajuste "Recordar el retardo del audio por dispositivo". |
| Amplificación del audio y downmix con nivel del canal central (Android) | Oficial | En mpv el volumen puede pasar del 100 % (`volume-max=400`), añadido a las opciones de mpv de Kai. |
| Reanudar un torrent cortado en el fotograma donde se paró | Oficial | |
| Si Auto cambia de motor tras un fallo, sigue con la misma fuente; los fallos de carga de mpv se ven en el reproductor | Oficial | El aviso de error de mpv usa el `END_FILE` de mpvRx. |
| Fondo cinemático ya desenfocado en la ficha y en Streams (sin `blur` en tiempo real) | Oficial | Con el velo y el glass de Kai. La imagen de cabecera se funde con el fondo (`featherArtwork`) también en el tema claro, y sustituye al fundido propio que tenía Kai. |
| AutoSync: compara ASS/SSA por sus diálogos, cae a SRT/VTT si ningún ASS encaja y solo avisa cuando el subtítulo no corresponde al vídeo | Oficial | Ver "Descartado". |
| Fondo de la app desde la galería o una URL y **Glass UI (experimental)** con estilos oscuro, equilibrado y vivo | luqman | En Apariencia; desactivado por defecto. Fondo dinámico y acento del catálogo pasan a Diseño → Inicio. |
| TV en directo: pestañas Guía, Deportes y A la carta, vista de cuadrícula o lista, recientes y favoritos | luqman | |
| Desenfoque del contorno de los subtítulos (también nativo en iOS) | luqman | |
| Subtítulos de texto en PiP y en el mini reproductor de iOS; iOS ya no salta unos segundos al abrir el Centro de control | luqman | |
| Arreglos de WeTrakr, Simkl y ajustes de plugins; "Visionado privado" pasa a Seguimiento | luqman | |
| Gradle 9.8.2 y AGP 9.4.0 | luqman | |
| Traducciones | Ambos | En español manda Kai; los textos nuevos están en `strings_sync_068.xml` y el aviso de AutoSync en `autosync_toast_strings.xml`. |

## Qué se quedó de Kai

| Parte | Cómo quedó |
|---|---|
| mpvlib de mpvRx (MPVLib + MpvSession) | El oficial pasa a un `MpvSurfaceView` propio para soltar las superficies en el hilo de mpv. Kai sigue con su vista y su sesión; las funciones nuevas (retardo, amplificación, errores) van sobre ella. |
| Un solo renderizador de ASS en ExoPlayer (libass de libmpv) | Igual que antes. El retardo del audio se aplica en la única ruta de Kai. |
| Tema claro en ficha y Streams | La cabecera del episodio sigue oscura en el claro salvo con fondo cinemático, donde se funde con él y lleva un velo del color de la página. |
| Capítulos visibles por defecto, panel lateral con su tinte, ajustes de Apariencia (modo claro/oscuro, fuente) | Integrados con las filas nuevas de búsqueda de ajustes. |
| Workflows de release y de iOS | Sin cambios: no se toma la opción de saltar fases de Kotlin/Native que luqman añadió a sus workflows. La propiedad de Gradle que la activa entra, pero no hace nada si no se pasa. |
| Versión 2.0.0, `store.json` | Sin cambios. |

## Qué se descartó y por qué

| Descartado | Por qué |
|---|---|
| AutoSync de subtítulos ASS/SSA dibujados por nuvio-libass (`AutoSyncLibassSubtitles`) y la subida de nuvio-libass a 0.0.13 | Depende del nuvio-libass del oficial, que Kai no usa (un solo renderizador de ASS). Con el ASS de Kai, AutoSync sigue dejando el subtítulo tal cual, ahora sin aviso de error. |
| `MpvSurfaceView` del oficial y su test | Va con la librería mpv del oficial (`is.xyz.mpv.MPV`), no con la de mpvRx. |
| Cambios de luqman en `mobile-release.yml` e `ios-test-build.yml` | Release y build de iOS son de Kai. |

---

# Sincronización con el oficial y con luqman (4-nov-2026)

Fusiones en la rama `kai`, sin rebase. Esta vez primero **luqman** y después el **oficial**: luqman ya había fusionado el oficial hasta su 0.6.6 y resuelto sus choques, así que en ese orden salen la mitad de conflictos (22 frente a 47).

1. **luqman**: `luqmanfadlli/NuvioMobile-Enhanced`, rama `enhanced`, hasta su 0.6.6-beta (unos 25 commits propios más los 115 del oficial que traía).
2. **Oficial**: `NuvioMedia/NuvioMobile`, rama `cmp-rewrite`, los 44 commits restantes hasta la 0.6.7.

## Qué entró

| Cambio | De | Notas |
|---|---|---|
| Apariencia de subtítulos: tipografías (también importadas), fondo, sombra, vista previa | Oficial | Para subtítulos de texto en ExoPlayer y mpv. Las fuentes importadas antes en Kai se pasan solas a las nuevas. |
| Ajustes por grupos (Tú, Personalización, Multimedia, Servicios, Sistema), página de Diseño y Reproducción repartida en diez páginas | Oficial | Inicio, Streams, Ficha y la barra de navegación pasan a Diseño. |
| Selección automática de motor (anime a mpv, HDR/Dolby Vision a ExoPlayer) y cambio de motor si falla | Oficial | Ver "Kai": Auto sigue siendo el predeterminado. |
| Segmentos para saltar por capítulos (OP, ED, resumen) | Oficial | Con dos arreglos: las escenas post-créditos nunca se saltan y los créditos largos de una película cuentan como final. Las pruebas del oficial ya lo pedían. |
| El vídeo se redimensiona junto al panel de la fiesta | Oficial | |
| "Marcar como visto" en el menú de Seguir viendo | Oficial | |
| Subtítulos de addons sin las cabeceras del stream | Oficial | Se cargan aparte, así su servidor no recibe el `Authorization` del stream. |
| Títulos "Episodio N" traducidos, insignias de códec mejores, episodios no estrenados marcados | Oficial | |
| Now Playing de iOS solo al cambiar la reproducción | Oficial | |
| Modo noche de audio en mpv (y botón en todos los motores) | luqman | |
| Botones del reproductor clásico personalizables (arriba y abajo) | luqman | El botón Shaders de Kai es uno más, después de Audio. |
| Cuándo aparece "Saltar intro" (antes o después) | luqman | |
| PublicMetaDB como servicio de seguimiento | luqman | |
| Insignias en streams de plugins, panel de capítulos con blur | luqman | |
| Traducciones | Ambos | En español manda Kai; los textos nuevos están traducidos (`strings_sync_066.xml`, `strings_publicmetadb.xml`). |

## Qué se quedó de Kai

| Parte | Cómo quedó |
|---|---|
| Un solo renderizador de ASS en ExoPlayer: el libass de libmpv | luqman vuelve a llevar también el nuvio-libass del oficial con sus modos (superposición, efecto de vídeo) y resolución. Kai sigue con uno solo y un único interruptor, ahora en Reproducción → Subtítulos. |
| Directorio de fuentes para ASS (mpvRx) | En su propia carpeta para `sub-fonts-dir`; aparece en Reproducción → Subtítulos. |
| Shaders | Ajustes en Reproducción → Vídeo; botón en la barra nueva y en la clásica. |
| Estado del dispositivo en el reproductor | Interruptor en Reproducción → Interfaz. |
| Fuente de la app y modo claro/oscuro | En Apariencia. |
| Motor predeterminado Auto | El oficial lo pasó a ExoPlayer. En Kai, Auto manda el anime a mpv (con los shaders) y lo demás a ExoPlayer. Quien ya eligió motor lo conserva. |
| mpvlib de mpvRx, glass, tamaños por clase, modo mini del reproductor | Integrados con los cambios nuevos (panel lateral con glass, controles por clase de tamaño también con el panel de la fiesta, sin modales en el modo mini). |
| Versión 1.0.5, `store.json`, README, MPVKit de luqman en iOS | Sin cambios. |

## Qué se descartó y por qué

| Descartado | Por qué |
|---|---|
| nuvio-libass del oficial (AAR, modos de renderizado, resolución, reconstrucción del reproductor al elegir un ASS) | Un solo renderizador de ASS, como en la sincronización anterior. |
| Caché VOD de ExoPlayer del oficial | luqman tiene la suya (caché en disco) y Kai usa esa. |
| Test del oficial del modo de renderizado ASS | Probaba lo descartado; lo sustituye uno que comprueba el interruptor único. |

---

# Sincronización con el oficial y con luqman (27-oct-2026)

Fusiones en la rama `kai`, en este orden y sin rebase:

1. **Oficial**: `NuvioMedia/NuvioMobile`, rama `cmp-rewrite`, hasta la 0.6.5-beta (91 commits desde la fusión del 21-oct).
2. **luqman**: `luqmanfadlli/NuvioMobile-Enhanced`, rama `enhanced`, hasta su 0.6.5-beta (ya había fusionado el oficial; unos 48 commits propios nuevos).

yesnt10 (`NuvioMobile-Enhanced`, rama `enhanced`) no tiene nada nuevo desde el 2-sep.

**Cómo se resolvieron los conflictos.** En los archivos en los que luqman ya había resuelto el mismo conflicto con el oficial se hizo una fusión a tres: Kai, la base común con luqman y la versión actual de luqman. Así se sigue la resolución de luqman y se conservan los cambios de Kai. En los choques con Kai manda Kai.

## Qué entró del oficial

| Cambio | Notas |
|---|---|
| Compose Multiplatform 1.13.0-beta01, Material 3 1.13.0-beta01, Navigation3 1.2.0, compileSdk 37.1 | Compila sin cambios en el código de Kai. |
| Capítulos del reproductor: marcas en la barra, nombre del capítulo y panel de capítulos | Única implementación de capítulos (ver "Kai"). |
| Valoraciones y clasificación por edad en el destacado de Inicio; logo real de IMDb | Con los colores legibles de Kai en el claro. |
| Diseño para plegables (Duo): vídeo y controles separados en el pliegue, mosaico de controles, brillo y volumen, insignias | Sin efecto en teléfonos normales. |
| Rendimiento: reglas de insignias y filtros de debrid compilados una vez | |
| Debrid: idioma de los streams leído mejor (alias, palabras del título) | |
| Trakt: "Seguir viendo" se mantiene si falla una petición de progreso | |
| Servidores: búsquedas por título que siguen funcionando entre episodios | |
| Motor P2P 0.1.6 | |
| Reproductor en pausa sin el nombre de la fuente | |
| Arreglos de iOS (volumen real, reajuste del vídeo en pausa, Duo) | |
| Traducciones (búlgaro, croata, griego, húngaro, italiano, portugués, vietnamita…) | En español manda la traducción de Kai; se añaden solo las cadenas que Kai no tenía. |

## Qué entró de luqman

| Cambio | Notas |
|---|---|
| Botones del reproductor personalizables (mostrar, ocultar tras la flecha, ordenar) | El botón **Shaders** de Kai es un botón más de la barra, visible por defecto. |
| "Show Chapters" para todos los motores | Activado por defecto en Kai, porque mpv ya mostraba los capítulos. |
| Miniaturas de la barra de progreso nativas en Rust (#265) | Compatibles con nuestro mpvlib 1.1.3 (FFmpeg n9.0.2, avcodec 63, avutil 61). Cargan las librerías sin fijar versión y solo leen el comienzo de `AVFrame`, que no ha cambiado; nuestras librerías exportan todas las funciones que usan. Se compilan solo para las ABI del APK (`-Pnuvio.android.abis`). |
| Decodificador Hi10p / H.264 de 10 bits para ExoPlayer (#247) | Compilado con las cabeceras de FFmpeg **n9.0.2**, las de mpvlib 1.1.3, en lugar de las de 8.0 que traía. Al cargar comprueba las versiones mayores de avcodec, avutil y swscale: si no coinciden, se desactiva sin crashear. |
| DNS sobre HTTPS con selector (NuvioDns) | Único DNS (ver "Descartado"). Se añaden los proveedores que solo tenía Kai y se migra la elección guardada en Kai. |
| Duraciones de retroceso y avance configurables | |
| Hora de fin y tiempo restante sobre la barra; tocar la duración muestra el tiempo restante | |
| Exportar e importar ajustes (copia de seguridad) | |
| Títulos, logos, pósteres y fondos en el idioma original (TMDB) | |
| Selector de tema plegable en Ajustes | Junto al modo claro/oscuro de Kai. |
| Calendario de estrenos que empieza el lunes | |
| Perfil activo como tarjeta con avatar; pestaña seleccionada más visible | |
| Arreglos de relleno de la barra y de las píldoras de tiempo, fundido de los controles, controles a todo el ancho | |
| Discord Rich Presence en iOS | |

## Qué se quedó de Kai

| Parte | Cómo quedó |
|---|---|
| mpvlib 1.1.3 de mpvRx (MPVLib + MpvSession) | Sin cambios; no se vuelve a mpv-android-lib. |
| Shaders y su botón en el reproductor | El botón está en la barra personalizable y en el diseño clásico. |
| Sincronización con AniList (dos sentidos, importación de la lista) | Sin cambios. |
| Glass (kyant backdrop) y tema claro | Sin cambios. |
| Preferencia de ID de anime | Sin cambios. |
| Nombre e ID de la app (`com.eibyx.nuviokai`) | Sin cambios. |
| Versiones 1.0.x (1.0.4 hasta publicar la siguiente) | Se descarta el 0.6.5 / 148 del oficial. |
| Workflows de release y la firma | `mobile-release.yml` igual que en la 1.0.4, más el paso de Rust. `android-release.yml` sigue fuera; `ios-test-build.yml` sigue en macos-26 con Xcode 26.6. |
| Valores por defecto del servidor | Sin cambios. |
| `store.json` de Kai | Sin cambios. |
| Textos en español de Kai | Por delante de las traducciones nuevas del oficial. "Corrientes" pasa a "Streams" y "STREAMS". |
| Ratings centrados de la ficha, navegador de episodios fijo, capa de estado del dispositivo | Integrados con los cambios del oficial y de luqman. |

## Qué se descartó y por qué

| Descartado | Por qué |
|---|---|
| nuvio-libass del oficial (activado por defecto) y peerless2012 (ass-media, ass-kt) | ExoPlayer necesita un solo renderizador de ASS. Se queda el de luqman con el libass que trae libmpv, con un único interruptor activado por defecto. mpv sigue con su propio libass. Se van también los ajustes de "tipo" y "resolución de renderizado". |
| DNS sobre HTTPS de yesnt10 (okhttp-dnsoverhttps, chips en Avanzado) | Había dos. Se queda el de luqman porque tiene selector, caché y vuelve al DNS del sistema si el DoH falla. Se le añaden DNS.WATCH, DNS.SB y Canadian Shield, y la elección guardada se migra. |
| haze 1.7.3 | Kai y luqman no usan haze: el glass va con kyant backdrop. La subida a 1.7.3 no aplica y no se añade una dependencia sin uso. |
| Memoria nativa y caché VOD de ExoPlayer del oficial | luqman ya las había revertido porque tiene su propia versión; sus textos se quedan sin usar. |
| Cambios del oficial y de luqman en los workflows de release | Release y firma son de Kai. Del trabajo de release que luqman cambió sin conflicto (ya no esperaba a iOS) no queda nada. De sus workflows solo se toma la instalación de Rust, y solo para arm64-v8a. |
| Runner `xcode-27` del oficial y de luqman | Es un runner propio de ellos. Kai sigue en macos-26. |
| `store.json` del oficial y de luqman | Son sus releases, no las de Kai. |
