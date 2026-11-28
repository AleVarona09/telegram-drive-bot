# Telegram Drive Bot

Un bot de Telegram que guarda los archivos que le envías en **tu propio Google Drive**, con un pequeño menú para renombrarlos, borrarlos (a la papelera) y compartirlos.

Hecho con **Java 21 y Spring Boot 4**. [Read in English](README.md)

> [!NOTE]
> **Proyecto en desarrollo.** Es un proyecto de aprendizaje y el primero que construyo en Java y Spring Boot. En [Estado](#estado) está lo que funciona hoy y lo que solo está planificado.

## Sobre el proyecto

Mi primer proyecto en Java y Spring Boot, hecho para aprender el ecosistema viniendo de .NET (más de 9 años de experiencia) y como pieza de portafolio.

## Estado

| Hito | Alcance | Estado |
|---|---|---|
| 0 | Spike: Docker Compose, servidor local de Telegram Bot API, app Spring Boot conectada a él | En curso |
| 1 | Esqueleto: PostgreSQL, Flyway, mensajes externalizados | Planificado |
| 2 | Cifrado de secretos (AES-256-GCM) con pruebas | Planificado |
| 3 | OAuth de Google: `/login`, `/logout` | Planificado |
| 4 | Subida de archivos: cola, worker, subida reanudable, progreso | Planificado |
| 5 | Menú del archivo: renombrar, borrar a la papelera, enlaces | Planificado |
| 6 | `/list`, papelera, `/storage`, `/unlink` | Planificado |
| 7 | Pruebas, CI, documentación | Planificado |

**Funciona hoy:** `telegram-bot-api` y la app Spring Boot corren juntos en Docker Compose. Al arrancar, la app llama a `getMe` en el servidor local de Bot API y escribe el nombre de usuario del bot en el log. Los secretos se leen desde archivos, tanto de `secrets/` (IDE) como de `/run/secrets/` (Docker).

**Aún no implementado:** todo lo demás que este README describe como comportamiento, incluidos el webhook, las subidas y la integración con Drive.

## Funciones planificadas (v1)

- Acepta audio, video, documentos e imágenes (no notas de voz, stickers ni notas de video redondas).
- Sube a una carpeta `TelegramBot` del Drive del usuario, con progreso en 0 / 25 / 50 / 75 / 100 %.
- Subidas reanudables que sobreviven a cortes de red y a reinicios del bot.
- Menú por archivo: **Rename**, **Delete** (primero a la papelera), **Download** (compartir con enlace activado o desactivado, enlaces de vista y de descarga).
- Comandos: `/start`, `/help`, `/login`, `/logout`, `/unlink`, `/storage`, `/list`.
- Autorización de Google en un solo paso.
- Uso personal primero (un único usuario de Telegram permitido), con una estructura que permita que otros usuarios conecten su propio Drive más adelante.

## Arquitectura

```text
Telegram ⇄ telegram-bot-api (modo local) ──webhook (HTTP interno)──► app-drive-bot (Spring Boot)
                  │                                                        │
                  └── volumen compartido (misma ruta en ambos) ────────────┤
                                                                           ├──► API de Google Drive
                                                  PostgreSQL (planificado) ◄┤
Navegador del usuario ──► /oauth/callback (app-drive-bot) ◄── Google
```

Estructura de módulos planificada (paquete `com.aledrivebot.driveupbot`):

| Paquete | Responsabilidad |
|---|---|
| `telegram` | Webhook, comandos, teclados, mensajes. No conoce tipos de Google |
| `drive` | Interfaz `DriveGateway` y su implementación con la API v3 de Google Drive |
| `auth` | Estado de OAuth, callback, intercambio del código |
| `security` | Cifrado de tokens y campos sensibles |
| `jobs` | Cola y worker de subidas |
| `source` | De dónde viene un archivo (Telegram en v1) |
| `domain` / `persistence` | Entidades y repositorios |

Hoy solo existe `telegram`. Los paquetes se crean cuando empieza su hito.

## Tecnología

| Área | Elección | Notas |
|---|---|---|
| Lenguaje / framework | Java 21, Spring Boot 4.2.0, Maven | |
| Cliente de Telegram | [pengrad `java-telegram-bot-api`](https://github.com/pengrad/java-telegram-bot-api) 10.3.0 | |
| Servidor de Telegram | `telegram-bot-api` en modo local, con la imagen de la comunidad `aiogram/telegram-bot-api` | El modo local sube el límite de archivo a 2 GB. La imagen no es oficial |
| Base de datos (planificada) | PostgreSQL, Spring Data JPA, Flyway | |
| Drive (planificado) | API v3 de Google Drive | |
| Cifrado (planificado) | AES-256-GCM (JCA) | |
| Contenedores | Docker, Docker Compose | |

Todo es gratuito y de código abierto, o de uso gratuito.

## Decisiones de diseño

- **Servidor local de Bot API en lugar de la API en la nube**, para recibir archivos de hasta 2 GB.
- **Webhook desde el inicio**, por la red interna de Docker y validado con un token secreto.
- **Secretos como archivos, no como variables de entorno.** Se montan en `/run/secrets/` y se leen con `configtree` de Spring. El `.env` solo guarda configuración no sensible y las credenciales de la API de Telegram, que la imagen del servidor exige como variables de entorno.
- **Un único volumen compartido**, montado en la misma ruta en ambos contenedores, porque el servidor local devuelve rutas absolutas.
- **El contenedor de la app corre como `101:101`**, el usuario dueño de los archivos del servidor, para poder leerlos y borrarlos.
- **Telegram y Drive se comunican solo mediante servicios de aplicación**, así la capa de Telegram nunca depende de tipos de Google.

## Primeros pasos

Necesitas Docker (con Compose), una cuenta de Telegram y un bot de desarrollo.

1. **Consigue las credenciales de Telegram.**
   - Crea un bot con [@BotFather](https://t.me/BotFather) y guarda su token.
   - Obtén un `api_id` y un `api_hash` en [my.telegram.org](https://my.telegram.org).
   - Si el bot ya se usó con la API en la nube, hay que cerrar su sesión en ella una vez antes de usar un servidor local (según la documentación del servidor de la Bot API de Telegram).
2. **Crea tu configuración local a partir de los ejemplos.** Ni `.env` ni `secrets/` se versionan.

   ```text
   cp .env.example .env
   cp -r secrets.example secrets
   ```

   En PowerShell de Windows usa `Copy-Item` en lugar de `cp`.
3. **Rellena los valores.**
   - `.env`: `TELEGRAM_API_ID` y `TELEGRAM_API_HASH`.
   - `secrets/bot_token`: el token de BotFather, en una sola línea.
4. **Arranca todo.**

   ```text
   docker compose up -d --build
   ```

   La primera construcción es lenta porque Maven descarga todas las dependencias. Las siguientes reutilizan esa capa hasta que cambie el `pom.xml`.
5. **Comprueba que funciona.**

   ```text
   docker compose logs app-drive-bot
   ```

   Deberías ver `Conectado como @<tu bot>`.

Para reconstruir tras cambiar código: `docker compose up -d --build app-drive-bot`. También puedes ejecutar la app desde tu IDE, pero detén antes el contenedor porque ambos usan el puerto 8080.

> [!WARNING]
> Nunca subas `.env` ni nada de `secrets/`, y nunca pegues un token de bot en un sitio público. Si un token se filtra, revócalo primero en BotFather.

## Si vienes de .NET

| Spring Boot | ASP.NET Core |
|---|---|
| `@RestController` | Controlador |
| `@ConfigurationProperties` | `IOptions<T>` |
| `application-{perfil}.yml` | `appsettings.{Entorno}.json` |
| `configtree` | `AddKeyPerFile` |
| `ApplicationRunner` | Código al arrancar / `IHostedService` |
| Spring Data JPA | EF Core |
| Flyway | Migraciones de EF Core |
| `MessageSource` | `IStringLocalizer` |

## Hoja de ruta

Después de la v1: abrir el bot a otros usuarios (cuotas, términos de uso, verificación de Google para el scope `drive`), despliegue con HTTPS en un VPS detrás de un proxy inverso, `rclone` como `DriveGateway` alternativo y descarga desde URL directa con protección SSRF.

## Autor

**Alejandro Varona**, desarrollador .NET senior que busca oportunidades en España y Europa.

- LinkedIn: _añade tu enlace_
- GitHub: _añade tu enlace_

## Licencia

Por decidir.
