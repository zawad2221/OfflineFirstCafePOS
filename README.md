# Offline-First Cafe POS System

An offline-first Android Point of Sale (POS) application designed for cafe environments, featuring continuous offline operation, local Room database persistence, background server synchronization, Java terminal SDK integration, and Jetpack Compose UI.

---

## Project Architecture & Modularization

The project follows Modern Android Architecture (Clean Architecture + MVVM) with a multi-module structure:

```
OfflineFirstCafePOS/
├── core/                           # Pure Kotlin JVM Module
│   ├── models/ (Models.kt)        # Catalog, Product, Modifier, Rule, Order & Pricing Data Models
│   ├── utils/ (Utils.kt)          # POS Validation logic & Pricing calculation (Poisha rounding)
│   └── fakeData/ (FakeCatalog.kt) # Sample catalog data & fake data providers
│
└── app/                            # Android Application Module
    ├── data/
    │   ├── db/                     # Room DB (PosDatabase, PosDao, SummaryDao, Entities)
    │   ├── remote/                 # Remote API (PosApi, FakePosApi, Dto models, OrderEvent)
    │   ├── repo/                   # Repositories 
    │                 
    ├── di/                         # Hilt DI Modules 
    ├── payment/                    # Payment integration 
    ├── sync/                       # Background sync via WorkManager 
    ├── time/                       # Time synchronization helper (ServerClock)
    ├── ui/                         # Jetpack Compose UI (POS Main Screen, Live Order Board, Daily Summary)
    └── utils/                      # NetworkHelper, Money formatting extension helpers
```

### Tech Stack:
- **Language**: Kotlin + Java (`LegacyCardTerminal.java`)
- **UI Framework**: Jetpack Compose with Material 3 & Edge-to-Edge support
- **Dependency Injection**: Hilt (Dagger)
- **Local Persistence**: Room Database (with KSP annotation processing)
- **Asynchronous / Reactivity**: Kotlin Coroutines & `StateFlow` / `SharedFlow`
- **Background Operations**: WorkManager (`HiltWorker`)
- **JSON Serialization**: Gson
- **Desugaring**: Core Library Desugaring (`desugar_jdk_libs:2.1.4`)
- **Testing**: JUnit 4 & MockK

---

## Setup & Build Instructions

### Prerequisites
- **Android Studio**: Android Studio Ladybug (2024.2+) or newer.
- **JDK**: Java 11 or Java 17 toolchain.
- **Android SDK**: `compileSdk = 37`, `minSdk = 24`, `targetSdk = 36`.

### Building from Source
1. Clone the repository:
   ```bash
   git clone https://github.com/user/OfflineFirstCafePOS.git
   cd OfflineFirstCafePOS
   ```
2. Build Debug APK:
   ```bash
   ./gradlew assembleDebug
   ```
3. Run Unit Tests:
   ```bash
   ./gradlew test
   ```
   Or run module-specific unit tests:
   ```bash
   ./gradlew :core:test
   ./gradlew :app:testDebugUnitTest
   ```
---