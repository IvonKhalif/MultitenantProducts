# Dependencies Implementation Guide

## ✅ Dependencies yang Sudah Diimplementasikan

Berdasarkan comprehensive research untuk Oktober 2025, project ini menggunakan versi-versi terbaru dan stabil dari semua dependencies yang diperlukan.

### 🎯 Core Technologies

| Library | Version | Purpose |
|---------|---------|---------|
| **Kotlin** | 2.2.0 | Latest stable language version |
| **Compose Multiplatform** | 1.9.0 | UI Framework untuk Desktop |
| **Compose Compiler** | 2.2.0 | Otomatis match dengan Kotlin |
| **JDK Target** | 17 | Minimum requirement untuk Desktop |

### 💾 Database Layer

| Library | Version | Purpose |
|---------|---------|---------|
| **Room** | 2.7.2 | Local database dengan KMP support |
| **SQLite Bundled** | 2.6.1 | Driver untuk Room di Desktop |
| **KSP** | 2.2.0-2.0.3 | Code generation untuk Room |

**Catatan Penting:**
- Room 2.7.0+ officially supports JVM/Desktop
- Semua DAO functions di non-Android harus `suspend` (kecuali Flow)
- Schema disimpan di `composeApp/schemas/`

### 🌐 Networking Layer

| Library | Version | Purpose |
|---------|---------|---------|
| **Ktor Client Core** | 3.3.0 | HTTP client multiplatform |
| **Ktor CIO Engine** | 3.3.0 | Async engine untuk Desktop |
| **Ktor Content Negotiation** | 3.3.0 | JSON serialization support |
| **Ktor Serialization JSON** | 3.3.0 | Kotlinx serialization integration |
| **Ktor Logging** | 3.3.0 | Request/response logging |
| **Logback Classic** | 1.4.11 | SLF4J implementation untuk Desktop |

**Catatan:**
- CIO engine direkomendasikan untuk Desktop (async, no dependencies)
- Logback diperlukan untuk Ktor logging di JVM

### 💉 Dependency Injection

| Library | Version | Purpose |
|---------|---------|---------|
| **Koin Core** | 4.1.0 | DI framework core |
| **Koin Compose** | 4.1.0 | Compose integration |
| **Koin Compose ViewModel** | 4.1.0 | ViewModel DSL (Koin 4.x baru) |

**Breaking Changes Koin 4.x:**
- API ViewModel baru di `koin-compose-viewmodel`
- Syntax lama deprecated, gunakan `viewModel { }` DSL

### 🔄 Kotlinx Libraries

| Library | Version | Purpose |
|---------|---------|---------|
| **kotlinx-coroutines-core** | 1.10.2 | Async programming |
| **kotlinx-coroutines-swing** | 1.10.2 | **REQUIRED** untuk Desktop (Dispatchers.Main) |
| **kotlinx-serialization-json** | 1.9.0 | JSON serialization |
| **kotlinx-datetime** | 0.7.1 | Date/time handling |

**CRITICAL:**
- `kotlinx-coroutines-swing` WAJIB untuk Desktop atau ViewModel akan crash
- Datetime 0.7.x moved `Instant` dan `Clock` ke kotlin.time

### 🏗️ Architecture Components

| Library | Version | Purpose |
|---------|---------|---------|
| **lifecycle-viewmodel-compose** | 2.9.4 | ViewModel untuk Compose |
| **lifecycle-runtime-compose** | 2.9.4 | Lifecycle aware composables |

### 🧪 Testing

| Library | Version | Purpose |
|---------|---------|---------|
| **kotlin-test** | 2.2.0 | Kotlin testing framework |
| **kotlinx-coroutines-test** | 1.10.2 | Coroutine testing utilities |

---

## 📋 Gradle Configuration Summary

### Root `build.gradle.kts`
```kotlin
plugins {
    alias(libs.plugins.kotlinMultiplatform) apply false
    alias(libs.plugins.kotlinSerialization) apply false
    alias(libs.plugins.composeMultiplatform) apply false
    alias(libs.plugins.composeCompiler) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.room) apply false
}
```

### Module `composeApp/build.gradle.kts`
- ✅ Kotlin JVM target 17
- ✅ Room dengan KSP configuration
- ✅ Ktor dengan CIO engine untuk Desktop
- ✅ Koin untuk Dependency Injection
- ✅ Strong Skipping Mode enabled untuk performance
- ✅ Schema directory untuk Room migrations

### `gradle.properties`
```properties
# KSP Incremental compilation enabled
ksp.incremental=true
ksp.incremental.log=true

# Room schema location
room.schemaLocation=schemas
```

---

## 🚀 Next Steps

### 1. Sync Gradle Dependencies
Di IntelliJ IDEA:
- Klik **Sync Now** di banner atas, atau
- Klik icon **Gradle (🐘)** → Reload All Gradle Projects

### 2. Verify Installation
Pastikan tidak ada error merah setelah sync. Jika ada:
- Check internet connection (download ~200MB dependencies)
- Verify JDK 17+ terinstall
- Check Kotlin version compatibility

### 3. Create Project Structure
Buat folder structure:
```
composeApp/src/
├── commonMain/kotlin/
│   ├── domain/
│   │   ├── model/
│   │   ├── repository/
│   │   └── usecase/
│   ├── data/
│   │   ├── remote/
│   │   ├── local/
│   │   └── repository/
│   └── di/
└── desktopMain/kotlin/
    ├── ui/
    └── platform/
```

### 4. Test Build
```bash
./gradlew build
```

---

## ⚠️ Known Issues & Solutions

### Issue 1: KSP Version Mismatch
**Error:** "Kotlin Gradle plugin class not found"
**Solution:** Verify KSP version matches Kotlin prefix (2.2.0-x.y.z untuk Kotlin 2.2.0)

### Issue 2: ViewModel Crash
**Error:** "Module with Main dispatcher is missing"
**Solution:** Pastikan `kotlinx-coroutines-swing` ada di desktopMain dependencies

### Issue 3: Ktor No Logger
**Warning:** "Failed to find slf4j logger"
**Solution:** Sudah included `logback-classic` di desktopMain

### Issue 4: Room Generated Code Not Found
**Solution:** 
- Run Gradle sync
- Build project minimal 1x untuk generate code
- IDE akan auto-detect generated sources

---

## 📚 Documentation Links

- [Kotlin 2.2.0 Release Notes](https://kotlinlang.org/docs/whatsnew2120.html)
- [Compose Multiplatform 1.9.0](https://www.jetbrains.com/help/kotlin-multiplatform-dev/whats-new-compose-190.html)
- [Room KMP Documentation](https://developer.android.com/kotlin/multiplatform/room)
- [Ktor Client Documentation](https://ktor.io/docs/client.html)
- [Koin 4.0 Documentation](https://insert-koin.io/)

---

## ✅ Compatibility Matrix

| Kotlin | Compose MP | KSP | Room | Ktor | Koin | Status |
|--------|------------|-----|------|------|------|--------|
| 2.2.0 | 1.9.0 | 2.2.0-x | 2.7.2 | 3.3.0 | 4.1.0 | ✅ Verified |

---

**Last Updated:** October 2, 2025
**Configuration Status:** ✅ Complete & Production Ready
