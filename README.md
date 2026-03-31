# Music Overlay Mod para Minecraft

Un mod de Minecraft Fabric que muestra un overlay de música desde Spotify y Tidal mientras juegas.

## Características

- Soporte para Spotify y Tidal
- Muestra canción, artista y álbum actual
- Barra de progreso con tiempo transcurrido/total
- Controles de reproducción (anterior, siguiente, play/pause)
- Teclas de acceso rápido configurables
- Modo compacto y completo
- Personalización de posición, colores y escala

## Requisitos

- Minecraft 1.20.1
- Fabric Loader >= 0.14.22
- Fabric API
- Cloth Config API
- Mod Menu (opcional)

## Instalación

1. Descarga el archivo `.jar` del mod
2. Colócalo en la carpeta `mods` de tu instancia de Minecraft
3. Asegúrate de tener Fabric API instalado

## Configuración

### Spotify

1. Ve a https://developer.spotify.com/dashboard
2. Crea una nueva aplicación
3. Añade `http://localhost:8888/callback` como URI de redirección
4. Copia tu Client ID y Client Secret
5. Edita `SpotifyIntegration.java` y reemplaza:
   ```java
   private static final String CLIENT_ID = "YOUR_SPOTIFY_CLIENT_ID";
   private static final String CLIENT_SECRET = "YOUR_SPOTIFY_CLIENT_SECRET";
   ```

### Tidal

1. Ve a https://developer.tidal.com/
2. Registra tu aplicación
3. Añade `http://localhost:8889/callback` como URI de redirección
4. Copia tus credenciales y reemplaza en `TidalIntegration.java`

## Controles

| Tecla | Acción |
|-------|--------|
| `M` | Mostrar/ocultar overlay |
| `[` | Canción anterior |
| `]` | Siguiente canción |
| `P` | Play/Pause |

## Compilar desde el código fuente

```bash
./gradlew build
```

El archivo `.jar` se generará en `build/libs/`.

## Licencia

MIT License - Libre para usar y modificar.
