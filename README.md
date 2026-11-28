# Telegram Drive Bot

A Telegram bot that saves the files you send it to **your own Google Drive**, with a small menu to rename, delete (to trash) and share them.

Built with **Java 21 and Spring Boot 4**. [Leer en español](README.es.md)

> [!NOTE]
> **Work in progress.** This is a learning project and the first one I build in Java and Spring Boot. See [Status](#status) for what works today and what is only planned.

## About

My first Java and Spring Boot project, built to learn the ecosystem coming from .NET (9+ years of experience) and as a portfolio piece.

## Status

| Milestone | Scope | State |
|---|---|---|
| 0 | Spike: Docker Compose, local Telegram Bot API server, Spring Boot app talking to it | In progress |
| 1 | Project skeleton: PostgreSQL, Flyway, externalized messages | Planned |
| 2 | Encryption of secrets (AES-256-GCM) with tests | Planned |
| 3 | Google OAuth: `/login`, `/logout` | Planned |
| 4 | File upload: queue, worker, resumable upload, progress | Planned |
| 5 | File menu: rename, delete to trash, sharing links | Planned |
| 6 | `/list`, trash, `/storage`, `/unlink` | Planned |
| 7 | Tests, CI, documentation | Planned |

**Working today:** `telegram-bot-api` and the Spring Boot app run together in Docker Compose. On startup the app calls `getMe` on the local Bot API server and logs the bot's username. Secrets are read from files, both from `secrets/` (IDE) and `/run/secrets/` (Docker).

**Not implemented yet:** everything else in this README that describes behavior, including the webhook, uploads and the Drive integration.

## Planned features (v1)

- Accepts audio, video, documents and images (not voice notes, stickers or round video messages).
- Uploads to a `TelegramBot` folder in the user's Drive, with progress in 0 / 25 / 50 / 75 / 100 %.
- Resumable uploads that survive network failures and bot restarts.
- Per-file menu: **Rename**, **Delete** (to trash first), **Download** (link sharing on/off, view and download links).
- Commands: `/start`, `/help`, `/login`, `/logout`, `/unlink`, `/storage`, `/list`.
- One-step Google authorization.
- Personal use first (a single allowed Telegram user), structured so other users can connect their own Drive later.

## Architecture

```text
Telegram ⇄ telegram-bot-api (local mode) ──webhook (internal HTTP)──► app-drive-bot (Spring Boot)
                  │                                                        │
                  └── shared volume (same path in both containers) ────────┤
                                                                           ├──► Google Drive API
                                                    PostgreSQL (planned) ◄─┤
User's browser ──► /oauth/callback (app-drive-bot) ◄── Google
```

Planned module layout (package `com.aledrivebot.driveupbot`):

| Package | Responsibility |
|---|---|
| `telegram` | Webhook, commands, keyboards, messages. Knows nothing about Google types |
| `drive` | A `DriveGateway` interface and its Google Drive API v3 implementation |
| `auth` | OAuth state, callback, code exchange |
| `security` | Encryption of tokens and sensitive fields |
| `jobs` | Upload queue and worker |
| `source` | Where a file comes from (Telegram in v1) |
| `domain` / `persistence` | Entities and repositories |

Only `telegram` exists today. Packages are created when their milestone starts.

## Technology

| Area | Choice | Notes |
|---|---|---|
| Language / framework | Java 21, Spring Boot 4.2.0, Maven | |
| Telegram client | [pengrad `java-telegram-bot-api`](https://github.com/pengrad/java-telegram-bot-api) 10.3.0 | |
| Telegram server | `telegram-bot-api` in local mode, via the community image `aiogram/telegram-bot-api` | Local mode lifts the file size limit to 2 GB. The image is not official |
| Database (planned) | PostgreSQL, Spring Data JPA, Flyway | |
| Drive (planned) | Google Drive API v3 | |
| Encryption (planned) | AES-256-GCM (JCA) | |
| Containers | Docker, Docker Compose | |

All of these are free and open source, or free to use.

## Design decisions

- **Local Bot API server instead of the cloud API**, to receive files up to 2 GB.
- **Webhook from the start**, over Docker's internal network, validated with a secret token.
- **Secrets as files, not environment variables.** They are mounted under `/run/secrets/` and read through Spring's `configtree`. `.env` only holds non-sensitive configuration plus the Telegram API credentials that the server image requires as environment variables.
- **One shared volume**, mounted at the same path in both containers, because the local server returns absolute file paths.
- **The app container runs as `101:101`**, the user that owns the server's files, so it can read and delete them.
- **Telegram and Drive talk only through application services**, so the Telegram layer never depends on Google types.

## Getting started

You need Docker (with Compose), a Telegram account, and a development bot.

1. **Get Telegram credentials.**
   - Create a bot with [@BotFather](https://t.me/BotFather) and keep its token.
   - Get an `api_id` and `api_hash` at [my.telegram.org](https://my.telegram.org).
   - If the bot was already used with the cloud Bot API, it must be logged out of it once before using a local server (per Telegram's Bot API server documentation).
2. **Create your local config from the examples.** Neither `.env` nor `secrets/` is versioned.

   ```text
   cp .env.example .env
   cp -r secrets.example secrets
   ```

   On Windows PowerShell use `Copy-Item` instead of `cp`.
3. **Fill in the values.**
   - `.env`: `TELEGRAM_API_ID` and `TELEGRAM_API_HASH`.
   - `secrets/bot_token`: the BotFather token, on a single line.
4. **Start everything.**

   ```text
   docker compose up -d --build
   ```

   The first build is slow because Maven downloads all dependencies. Later builds reuse that layer until `pom.xml` changes.
5. **Check it works.**

   ```text
   docker compose logs app-drive-bot
   ```

   You should see `Conectado como @<your bot>` (the message is in Spanish).

To rebuild after changing code: `docker compose up -d --build app-drive-bot`. You can also run the app from your IDE, but stop the container first because both use port 8080.

> [!WARNING]
> Never commit `.env` or anything under `secrets/`, and never paste a bot token anywhere public. If a token leaks, revoke it in BotFather first.

## Coming from .NET

| Spring Boot | ASP.NET Core |
|---|---|
| `@RestController` | Controller |
| `@ConfigurationProperties` | `IOptions<T>` |
| `application-{profile}.yml` | `appsettings.{Environment}.json` |
| `configtree` | `AddKeyPerFile` |
| `ApplicationRunner` | Code run at startup / `IHostedService` |
| Spring Data JPA | EF Core |
| Flyway | EF Core migrations |
| `MessageSource` | `IStringLocalizer` |

## Roadmap

After v1: open the bot to other users (quotas, terms of use, Google verification for the `drive` scope), HTTPS deployment on a VPS behind a reverse proxy, `rclone` as an alternative `DriveGateway`, and downloading from direct URLs with SSRF protection.

## Author

**Alejandro Varona**, senior .NET developer looking for opportunities in Spain and Europe.

- LinkedIn: _add your link_
- GitHub: _add your link_

## License

To be decided.
