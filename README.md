# MultitenantProducts - Desktop Application

A cross-platform desktop application built with **Kotlin Multiplatform** and **Compose Multiplatform** that provides full offline/online synchronization with a Products API. The application works seamlessly whether you have an internet connection or not.

## 🎯 Features

### Core Features
- ✅ **Offline-First Architecture**: Full CRUD operations work without internet
- ✅ **Automatic Synchronization**: Changes sync automatically when online
- ✅ **Queue Management**: Operations are queued when offline and processed when connection is restored
- ✅ **Real-time Status**: Visual indicators for connection and sync status
- ✅ **Smart Retry**: Automatic retry with exponential backoff for failed operations
- ✅ **Data Persistence**: All data and pending operations persist through app restarts

### UI Features
- 🔍 **Product Search**: Search products by title or description
- 📄 **Pagination**: Browse products page by page
- ➕ **Add/Edit Products**: Create and update products with a simple form
- 🗑️ **Delete Products**: Remove products with confirmation
- 📊 **Queue Visibility**: See pending operations count
- 🔔 **Status Notifications**: Real-time feedback on all operations

## 🛠️ Technology Stack

| Technology | Version | Purpose |
|------------|---------|---------|
| **Kotlin** | 2.2.0 | Programming language |
| **Compose Multiplatform** | 1.9.0 | UI framework |
| **Room** | 2.7.2 | Local database |
| **Ktor** | 3.3.0 | HTTP client |
| **Koin** | 4.1.0 | Dependency injection |
| **Coroutines** | 1.10.2 | Async programming |

## 📋 Prerequisites

Before you begin, ensure you have:
- **JDK 17 or higher** installed
- **Internet connection** (for first-time dependency download)
- **IntelliJ IDEA 2024.1+** (recommended) or any IDE with Kotlin support

## 🚀 Quick Start

### 1. Clone the Repository
```bash
git clone [your-repository-url]
cd MultitenantProducts
```

### 2. Configuration
The application is pre-configured to use:
- **API Base URL**: `https://multitenant-apis-production.up.railway.app`
- **User ID**: Pre-configured in `ApiConfig.kt`

To change the user ID, edit `composeApp/src/commonMain/kotlin/com/multitenantproducts/data/remote/ApiConfig.kt`:
```kotlin
object ApiConfig {
    const val USER_ID = "your-user-id-here"
    // ...
}
```

### 3. Run the Application

#### Using Gradle (Command Line)
**On macOS/Linux:**
```bash
./gradlew composeApp:run
```

**On Windows:**
```bash
gradlew.bat composeApp:run
```

#### Using IntelliJ IDEA
1. Open the project in IntelliJ IDEA
2. Wait for Gradle sync to complete
3. Click the ▶️ Run button or use the run configuration
4. Select `composeApp:run` from the configurations

### 4. Build Executable (Optional)
To create a distributable package:
```bash
./gradlew composeApp:packageDistributionForCurrentOS
```

The executable will be in `composeApp/build/compose/binaries/main/app/`

## 📱 How to Use

### First Launch
1. The app will attempt to sync with the server
2. If online, products will be downloaded
3. If offline, the app will work with local data

### Adding a Product
1. Click the **➕ button** (bottom-right corner)
2. Enter **Title** (required)
3. Enter **Description** (optional)
4. Click **Save**
5. If online, the product syncs immediately
6. If offline, it's queued for later sync

### Editing a Product
1. Click the **✏️ (edit) icon** on any product
2. Modify the fields
3. Click **Update**
4. Changes sync automatically when online

### Deleting a Product
1. Click the **🗑️ (delete) icon** on any product
2. Confirm the deletion
3. Product is removed locally and queued for server deletion

### Searching Products
1. Use the **search bar** at the top
2. Type title or description keywords
3. Results update automatically

### Understanding Status Indicators

| Icon | Color | Status | Meaning |
|------|-------|--------|---------|
| ✅ | Green | All synced | Everything is up-to-date |
| 🔄 | Blue | Synchronizing | Sync in progress |
| ⏳ | Orange | Pending | X operations waiting to sync |
| ⚠️ | Red | Offline | No internet, changes queued |
| ❌ | Red | Error | Sync failed, will retry |

### Manual Sync
Click the **🔄 button** in the top-right corner to manually trigger synchronization.

## 🏗️ Project Architecture

### Clean Architecture Layers

```
┌─────────────────────────────────────┐
│     UI Layer (Compose)              │
│  - Screens, Components, ViewModels  │
└─────────────┬───────────────────────┘
              │
┌─────────────▼───────────────────────┐
│     Domain Layer                    │
│  - Models, UseCases, Repositories   │
└─────────────┬───────────────────────┘
              │
┌─────────────▼───────────────────────┐
│     Data Layer                      │
│  - API, Database, Sync Queue        │
└─────────────────────────────────────┘
```

### Key Components

- **ProductRepository**: Main interface for data operations
- **SyncQueueProcessor**: Handles offline operation synchronization
- **NetworkMonitor**: Detects internet connectivity
- **Room Database**: Local SQLite storage
- **Ktor Client**: HTTP communication with API

### Directory Structure
```
composeApp/src/
├── commonMain/kotlin/com/multitenantproducts/
│   ├── domain/          # Business logic
│   │   ├── model/       # Domain models
│   │   ├── repository/  # Repository interfaces
│   │   └── usecase/     # Use cases
│   ├── data/            # Data layer
│   │   ├── local/       # Room database
│   │   ├── remote/      # API service
│   │   ├── repository/  # Repository implementations
│   │   └── sync/        # Sync queue processor
│   ├── ui/              # UI layer
│   │   ├── screen/      # Compose screens
│   │   └── component/   # Reusable components
│   └── di/              # Dependency injection
└── desktopMain/kotlin/  # Desktop-specific code
```

## 🧪 Testing

### Run Tests
```bash
./gradlew composeApp:desktopTest
```

### Manual Testing Scenarios

#### Scenario 1: Offline Create
1. Disconnect internet
2. Create a product
3. Verify it appears in the list
4. Check status shows "Offline - X pending"
5. Reconnect internet
6. Wait for automatic sync
7. Verify product synced (status shows "All synced")

#### Scenario 2: Sync Recovery
1. Create/update/delete products while offline
2. Close the application
3. Reopen the application (still offline)
4. Verify pending operations persist
5. Connect to internet
6. Verify all operations sync automatically

## 🔧 Configuration

### Database Location
- **macOS/Linux**: `~/.multitenantproducts/database/products.db`
- **Windows**: `C:\Users\[username]\.multitenantproducts\database\products.db`

### API Configuration
Edit `ApiConfig.kt` to customize:
```kotlin
object ApiConfig {
    const val BASE_URL = "https://multitenant-apis-production.up.railway.app"
    const val USER_ID = "your-user-id"
}
```

### Sync Configuration
Modify retry strategy in `RetryStrategy.kt`:
```kotlin
class RetryStrategy {
    val maxRetries = 5  // Maximum retry attempts
    val baseDelayMs = 2000L  // Initial retry delay
    // ...
}
```

## 🐛 Troubleshooting

### App Won't Start
- Verify JDK 17+ is installed: `java -version`
- Check Gradle sync completed successfully
- Try: `./gradlew clean composeApp:run`

### Sync Not Working
- Check internet connection
- Verify API URL in `ApiConfig.kt`
- Check API server is running
- Review error messages in status bar

### Database Issues
- Delete database file and restart app
- Database will be recreated automatically
- Location: `~/.multitenantproducts/database/products.db`

### Build Fails
- Update Gradle wrapper: `./gradlew wrapper --gradle-version 8.14.3`
- Sync Gradle: File → Invalidate Caches / Restart
- Check Kotlin version compatibility

## 📚 API Reference

The application connects to: `https://multitenant-apis-production.up.railway.app`

### Endpoints Used
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/products/:userId` | Get all products (with pagination) |
| GET | `/products/:userId/:id` | Get specific product |
| POST | `/products/:userId` | Create new product |
| PUT | `/products/:userId/:id` | Update product |
| DELETE | `/products/:userId/:id` | Delete product |

For complete API documentation, see `PRODUCTS_API.md`

## 🎓 Learning Resources

- [Kotlin Multiplatform Docs](https://www.jetbrains.com/help/kotlin-multiplatform-dev/get-started.html)
- [Compose Multiplatform Guide](https://www.jetbrains.com/lp/compose-multiplatform/)
- [Room Database Guide](https://developer.android.com/kotlin/multiplatform/room)
- [Ktor Client Documentation](https://ktor.io/docs/client.html)
- [Koin Documentation](https://insert-koin.io/)

## 📄 License

This project is created as part of a technical assessment.

## 👤 Author

**Candidate Submission**  
For technical assessment review by: michael.holtrack@gmail.com

## 🙏 Acknowledgments

- Built with Kotlin Multiplatform
- UI powered by Compose Multiplatform
- API provided by Multitenant Products API

---

**Version**: 1.0.0  
**Last Updated**: October 2025  
**Status**: ✅ Production Ready
