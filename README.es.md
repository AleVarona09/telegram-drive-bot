# Telegram Drive Bot

Un bot de Telegram que guarda los archivos que le envías en **tu propio Google Drive**, con un pequeño menú para renombrarlos, borrarlos y compartirlos.

Hecho con **Java 21 y Spring Boot 4**, como proyecto de aprendizaje viniendo de .NET. [Read in English](README.md)

## Funcionalidades

- Acepta audio, video, documentos e imágenes, de hasta 2 GB por archivo.
- Sube a una carpeta `TelegramBot` del Drive del usuario, con progreso y subidas reanudables.
- Menú por archivo: **Rename**, **Delete** (primero a la papelera) y **Download** (link sharing activado o no, enlaces de vista y de descarga).
- Comandos: `/start`, `/help`, `/login`, `/logout`, `/unlink`, `/storage`, `/list`.
- Autorización de Google en un solo paso. Los tokens se guardan cifrados.

## Arquitectura

Telegram <-> telegram-bot-api (local mode)
                  |
                  | webhook (internal HTTP)
                  v
           app-drive-bot (Spring Boot)
                  |
                  +--> Google Drive API
                  +--> PostgreSQL
                  +--> shared volume (with telegram-bot-api)

User's browser --> /oauth/callback --> app-drive-bot

User's browser ──► /oauth/callback (app-drive-bot)

## Tecnología

| Área | Elección |
|---|---|
| Lenguaje / framework | Java 21, Spring Boot 4.2.0, Maven |
| Cliente de Telegram | [pengrad `java-telegram-bot-api`](https://github.com/pengrad/java-telegram-bot-api) 10.3.0 |
| Servidor de Telegram | `telegram-bot-api` en modo local, con la imagen comunitaria `aiogram/telegram-bot-api` |
| Base de datos | PostgreSQL, Spring Data JPA, Flyway |
| Drive | API de Google Drive v3 |
| Cifrado | AES-256-GCM (JCA) |
| Contenedores | Docker, Docker Compose |
