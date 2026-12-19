# EbookApp

[![](https://img.shields.io/badge/-Contents:-696969.svg)](#contents) [![](https://img.shields.io/badge/-Function-F5F5F5.svg)](#function) [![](https://img.shields.io/badge/-Download-F5F5F5.svg)](#download) [![](https://img.shields.io/badge/-Setup-F5F5F5.svg)](#setup) [![](https://img.shields.io/badge/-Architecture-F5F5F5.svg)](#architecture) [![](https://img.shields.io/badge/-Security-F5F5F5.svg)](#security) [![](https://img.shields.io/badge/-API-F5F5F5.svg)](#api) [![](https://img.shields.io/badge/-Other-F5F5F5.svg)](#other) [![](https://img.shields.io/badge/-Grateful-F5F5F5.svg)](#grateful) [![](https://img.shields.io/badge/-Interface-F5F5F5.svg)](#interface)

![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?logo=kotlin&logoColor=white) ![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-4285F4?logo=jetpackcompose&logoColor=white) ![Android](https://img.shields.io/badge/Android-3DDC84?logo=android&logoColor=white)

EbookApp is a free Android app for browsing, searching and reading public-domain ebooks, with a built-in offline EPUB reader. Book content comes from [Project Gutenberg](https://www.gutenberg.org).

Backend: [SandaruEARL/ebooks](https://github.com/SandaruEARL/ebooks)

> **New user?**
>
> The app loads its catalogue from the backend, so start the [backend](https://github.com/SandaruEARL/ebooks) first, then follow [Setup](#setup).

## Function

1. Browse the catalogue as a paged grid with cover art.
2. Search by title, author or category.
3. Book detail screen, then open the book in the built-in EPUB reader with chapter navigation.
4. Offline reading: a book is downloaded and unpacked once, then opens without a connection.
5. Guest mode: on first launch, register, sign in, or continue as a guest.
6. Secure sessions: tokens are encrypted with a key held in the Android Keystore.
7. Automatic token refresh: an expired access token is swapped transparently and the request is retried once.

## Download

### Android

- Releases: coming soon
- Or [build from source](#setup)

## Setup

### Requirements

- Android Studio (latest stable)
- JDK 17+ (the bundled JBR works)
- Android emulator or device
- Running [backend](https://github.com/SandaruEARL/ebooks)

### 1. Start the backend

```bash
git clone https://github.com/SandaruEARL/ebooks.git
cd ebooks
# set JWT_SECRET and database settings, see the backend README
./gradlew bootRun
```

### 2. Clone the app

```bash
git clone https://github.com/SandaruEARL/ebookapp.git
cd ebookapp
```

### 3. Set the API base URL

The app reads `BuildConfig.BASE_URL`. Define it in `app/build.gradle.kts`. The URL **must end with `/`** (Retrofit requirement).

```kotlin
android {
    buildFeatures { buildConfig = true }

    buildTypes {
        debug {
            buildConfigField("String", "BASE_URL", "\"http://10.0.2.2:8080/\"")
        }
        release {
            buildConfigField("String", "BASE_URL", "\"https://your-domain.example/\"")
        }
    }
}
```

| Target | Base URL |
|---|---|
| Emulator | `http://10.0.2.2:8080/` |
| Physical device (same Wi-Fi) | `http://<PC_LAN_IP>:8080/` |
| Production | `https://<YOUR_DOMAIN>/` |

Cleartext `http://` works in **debug builds only** (`src/debug/res/xml/network_security_config.xml`). Release builds are HTTPS-only.

### 4. Build and run

Android Studio: sync Gradle and press **Run**. Or:

```bash
./gradlew assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Windows: use `gradlew.bat`.

## Architecture

Clean Architecture with manual dependency injection (`AppContainer`).

```
app/src/main/java/com/earlixlabs/ebookapp/
├── presentation/
│   ├── auth/         # AuthScreen, AuthViewModel, SessionViewModel
│   ├── list/         # BookListScreen, BookListViewModel (search + paging)
│   ├── detail/       # BookDetailScreen, BookDetailViewModel
│   ├── reader/       # ReaderScreen, ReaderViewModel
│   ├── navigation/   # AppNavGraph
│   └── theme/
├── domain/
│   ├── model/        # Book, BookPage, Session, User
│   ├── repository/   # BookRepository, AuthRepository (interfaces)
│   └── usecase/      # GetBooks, GetBook, Login, Register, Logout, ...
├── data/
│   ├── remote/       # BooksApi, AuthApi, AuthInterceptor, TokenAuthenticator
│   ├── repository/   # BookRepositoryImpl, AuthRepositoryImpl
│   ├── local/        # SessionStorage (Keystore AES-GCM)
│   └── epub/         # EpubLoader
└── di/               # AppContainer
```

| Layer | Responsibility |
|---|---|
| `presentation` | Jetpack Compose screens, ViewModels, navigation |
| `domain` | Models, repository interfaces and use cases. No Android or network code. |
| `data` | Retrofit APIs, repository implementations, encrypted session store, EPUB loader |
| `di` | `AppContainer` wires clients, repositories and use cases |

## Security

- **Encrypted session.** Access token, refresh token and user info are stored encrypted with AES-GCM. The key lives in the Android Keystore. If a value cannot be decrypted (for example after a restore on a new phone), the user simply becomes a guest.
- **Selective auth.** `AuthInterceptor` attaches `Authorization: Bearer <token>` only to paths under `/api/v1/me`. Public endpoints never get a token, because the server rejects an expired token even on public routes.
- **Refresh on 401.** `TokenAuthenticator` swaps the single-use refresh token for a new pair and retries once. Concurrent requests are serialised with a lock so only one refresh runs. If the refresh token is rejected, the user is signed out. If the device is offline, the session is kept.
- **Refresh client isolation.** Token refresh uses a plain client with no authenticator, so it can never loop on itself.
- **Hardened EPUB unpacking.** Archive entries that escape the target folder (zip-slip) are rejected, unpacked size is capped at 200 MB, and package paths are validated.
- **Transport.** Release builds block cleartext traffic. Trust anchors are the system CAs plus a bundled SSL.com TLS RSA root.

## API

Endpoints the app calls on the [backend](https://github.com/SandaruEARL/ebooks):

| Method | Path | Auth |
|---|---|---|
| GET | `/api/v1/books?q=&page=&size=` | No |
| GET | `/api/v1/books/{id}` | No |
| GET | `/api/v1/books/{id}/download` | No |
| POST | `/api/v1/auth/register` | No |
| POST | `/api/v1/auth/login` | No |
| POST | `/api/v1/auth/refresh` | No |
| POST | `/api/v1/auth/logout` | No |
| GET | `/api/v1/me` | Bearer token |

## Other

### Troubleshooting

| Symptom | Fix |
|---|---|
| Empty catalogue | Backend not running, no books imported, or wrong `BASE_URL` |
| `CLEARTEXT communication not permitted` | Use a debug build, or switch to HTTPS |
| Device cannot reach backend | Same Wi-Fi, open the port in the PC firewall, use the LAN IP |
| Retrofit error: base URL must end in `/` | Add the trailing slash to `BASE_URL` |
| Signed out unexpectedly | Refresh token expired or already used; sign in again |

### Author

Sandaru Lashan, [EarlixLabs](https://github.com/SandaruEARL)

## Grateful

- **[Project Gutenberg](https://www.gutenberg.org)**: all book content and covers
- [Jetpack Compose](https://developer.android.com/jetpack/compose)
- [Retrofit](https://github.com/square/retrofit) and [OkHttp](https://github.com/square/okhttp)
- [Gson](https://github.com/google/gson)

## Interface

<img src="docs/screenshots/home.png" width="280" alt="Home" />
