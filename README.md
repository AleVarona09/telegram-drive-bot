# Telegram Drive Bot

A Telegram bot that saves the files you send it to **your own Google Drive**, with a small menu to rename, delete and share them.

Built with **Java 21 and Spring Boot 4**, as a learning project coming from .NET. [Leer en español](README.es.md)

## Features

- Accepts audio, video, documents and images, up to 2 GB per file.
- Uploads to a `TelegramBot` folder in the user's Drive, with progress and resumable uploads.
- Per-file menu: **Rename**, **Delete** (to trash first) and **Download** (link sharing on/off, view and download links).
- Commands: `/start`, `/help`, `/login`, `/logout`, `/unlink`, `/storage`, `/list`.
- One-step Google authorization. Tokens are encrypted at rest.

## Architecture

```mermaid
flowchart LR
    TG["Telegram"] <--> API["telegram-bot-api<br/>(local mode)"]
    API -- "webhook (internal HTTP)" --> APP["app-drive-bot<br/>(Spring Boot)"]
    API --- VOL[("Shared volume")]
    APP --- VOL
    APP --> GD["Google Drive API"]
    APP --> DB[("PostgreSQL")]
    BR["User's browser"] -- "/oauth/callback" --> APP
```

## Technology

| Area | Choice |
|---|---|
| Language / framework | Java 21, Spring Boot 4.2.0, Maven |
| Telegram client | [pengrad `java-telegram-bot-api`](https://github.com/pengrad/java-telegram-bot-api) 10.3.0 |
| Telegram server | `telegram-bot-api` in local mode, via the community image `aiogram/telegram-bot-api` |
| Database | PostgreSQL, Spring Data JPA, Flyway |
| Drive | Google Drive API v3 |
| Encryption | AES-256-GCM (JCA) |
| Containers | Docker, Docker Compose |
