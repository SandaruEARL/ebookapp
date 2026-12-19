# EbookApp

[![](https://img.shields.io/badge/-Contents:-696969.svg)](#contents) [![](https://img.shields.io/badge/-Function-F5F5F5.svg)](#function) [![](https://img.shields.io/badge/-Download-F5F5F5.svg)](#download) [![](https://img.shields.io/badge/-Setup-F5F5F5.svg)](#setup) [![](https://img.shields.io/badge/-API-F5F5F5.svg)](#api) [![](https://img.shields.io/badge/-Other-F5F5F5.svg)](#other) [![](https://img.shields.io/badge/-Grateful-F5F5F5.svg)](#grateful) [![](https://img.shields.io/badge/-Interface-F5F5F5.svg)](#interface)

EbookApp is a free Android client for browsing and searching a public-domain ebook catalogue.

Backend: [SandaruEARL/ebooks](https://github.com/SandaruEARL/ebooks)

> **New user?**
>
> The app needs the backend running to load books. Start the [backend](https://github.com/SandaruEARL/ebooks) first, then follow [Setup](#setup).

## Function

1. Browse the catalogue in a two-column grid with cover art.
2. Search by title or author.
3. Guest mode: browse without an account.
4. Account features through protected user endpoints.
5. Selective authentication: tokens are sent only to protected routes, so an expired session never breaks public browsing.
6. Persistent login session stored on the device.

## Download

### Android

- Releases: coming soon
- Or [build from source](#setup)

## Setup

### Requirements

- Android Studio (latest stable)
- JDK 17+
- Android emulator or device
- Running [backend](https://github.com/SandaruEARL/ebooks) (JDK 21, PostgreSQL)

### Backend

```bash
git clone https://github.com/SandaruEARL/ebooks.git
cd ebooks
./gradlew bootRun
```

### App

```bash
git clone https://github.com/SandaruEARL/ebookapp.git
cd ebookapp
```

Set the base URL in `app/src/main/java/com/earlixlabs/ebookapp/di/AppContainer.kt`:

| Target | Base URL |
|---|---|
| Emulator | `http://10.0.2.2:<PORT>/` |
| Physical device (same Wi-Fi) | `http://<PC_LAN_IP>:<PORT>/` |
| Production | `https://<YOUR_DOMAIN>/` |

Build and install:

```bash
./gradlew assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Windows: use `gradlew.bat`.

## API

- The app talks to the [EbookApp backend](https://github.com/SandaruEARL/ebooks) over REST.
- Public routes (books, auth): no token sent.
- Protected routes (`/api/v1/me/**`): `Authorization: Bearer <token>` added by `AuthInterceptor`.
- Reason: the server rejects an expired token even on public routes.

## Other

### Project structure

```
app/src/main/java/com/earlixlabs/ebookapp/
├── data/
│   ├── local/    # SessionStorage
│   └── remote/   # API, AuthInterceptor
├── di/           # AppContainer
└── ui/
```

### Troubleshooting

- Empty list: backend not running or wrong base URL.
- `CLEARTEXT communication not permitted`: use HTTPS, or allow cleartext in a debug-only config.
- Device cannot connect: same Wi-Fi, open the backend port, use the PC's LAN IP.

### Author

Sandaru Lashan, [EarlixLabs](https://github.com/SandaruEARL)

## Grateful

- [Project Gutenberg](https://www.gutenberg.org): book content and covers
- [com.squareup.okhttp3:okhttp](https://github.com/square/okhttp)
- [Spring Boot](https://spring.io/projects/spring-boot): backend

## Interface

<img src="docs/screenshots/home.png" width="280" alt="Home" />
