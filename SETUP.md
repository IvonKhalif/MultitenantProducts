# 🛠️ Setup & Installation Guide

Complete guide for setting up and running the MultitenantProducts Desktop Application.

---

## 📋 System Requirements

### Minimum Requirements
- **Operating System**: 
  - macOS 10.14+ (Mojave or later)
  - Windows 10/11
  - Linux (Ubuntu 20.04+, Debian 10+, or equivalent)
- **JDK**: Version 17 or higher
- **RAM**: 4 GB minimum (8 GB recommended)
- **Disk Space**: 500 MB for app + dependencies
- **Internet**: Required for initial setup and synchronization

### Recommended Development Environment
- **IDE**: IntelliJ IDEA 2024.1+ (Community or Ultimate)
- **Gradle**: 8.14.3 (included via wrapper)
- **Git**: For version control

---

## 🔧 Installation Steps

### Step 1: Install JDK

#### macOS
```bash
# Using Homebrew
brew install openjdk@17

# Verify installation
java -version
```

#### Windows
1. Download JDK 17 from: https://adoptium.net/
2. Run installer
3. Add to PATH:
   - Open "Environment Variables"
   - Add `JAVA_HOME` pointing to JDK installation
   - Add `%JAVA_HOME%\bin` to PATH

```cmd
# Verify installation
java -version
```

#### Linux (Ubuntu/Debian)
```bash
# Install JDK 17
sudo apt update
sudo apt install openjdk-17-jdk

# Verify installation
java -version
```

### Step 2: Clone Repository

```bash
# Clone the repository
git clone [repository-url]
cd MultitenantProducts

# Or download ZIP and extract
```

### Step 3: Configure Application

#### Set Your User ID
Edit `composeApp/src/commonMain/kotlin/com/multitenantproducts/data/remote/ApiConfig.kt`:

```kotlin
object ApiConfig {
    const val BASE_URL = "https://multitenant-apis-production.up.railway.app"
    const val USER_ID = "your-user-id-here"  // ← Change this
    
    // Rest of the file...
}
```

**Important:** Replace `"your-user-id-here"` with your actual user ID from the API provider.

#### Verify API Connection (Optional)
Test the API manually:
```bash
curl https://multitenant-apis-production.up.railway.app/products/your-user-id
```

---

## 🚀 Running the Application

### Option A: Using Command Line (Fastest)

#### macOS/Linux
```bash
# Navigate to project directory
cd MultitenantProducts

# Make gradlew executable (first time only)
chmod +x gradlew

# Run the application
./gradlew composeApp:run
```

#### Windows
```cmd
# Navigate to project directory
cd MultitenantProducts

# Run the application
gradlew.bat composeApp:run
```

**First run takes longer** (~2-5 minutes) as Gradle downloads dependencies.

### Option B: Using IntelliJ IDEA (Recommended for Development)

1. **Open Project**
   - Launch IntelliJ IDEA
   - File → Open
   - Select `MultitenantProducts` folder
   - Click OK

2. **Wait for Gradle Sync**
   - IDE will automatically sync Gradle
   - Wait for progress bar to complete
   - May take 2-5 minutes on first sync

3. **Run Application**
   - Click ▶️ (Run) button in toolbar, OR
   - Right-click `composeApp` → Run, OR
   - Use run configuration dropdown → Select `composeApp:run`

4. **Application Window Opens**
   - Wait for Compose Desktop window
   - Initial sync may take a few seconds

### Option C: Build Standalone Executable

#### Create Distributable Package
```bash
# Build for your current OS
./gradlew composeApp:packageDistributionForCurrentOS

# Find the executable in:
# composeApp/build/compose/binaries/main/app/
```

#### Run the Executable
- **macOS**: `MultitenantProducts.app` (double-click)
- **Windows**: `MultitenantProducts.exe` (double-click)
- **Linux**: `MultitenantProducts` (run from terminal)

---

## 🐛 Troubleshooting Setup

### Problem: "JAVA_HOME not set"

**Solution:**
```bash
# macOS/Linux
export JAVA_HOME=$(/usr/libexec/java_home -v 17)  # macOS
export JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64  # Linux

# Windows (PowerShell)
$env:JAVA_HOME="C:\Program Files\Java\jdk-17"
```

### Problem: "Permission Denied" on gradlew

**Solution:**
```bash
chmod +x gradlew
./gradlew composeApp:run
```

### Problem: Gradle Sync Fails

**Solutions:**
1. Check internet connection
2. Delete `.gradle` folder and re-sync:
   ```bash
   rm -rf .gradle
   ./gradlew clean
   ./gradlew composeApp:run
   ```
3. Update Gradle wrapper:
   ```bash
   ./gradlew wrapper --gradle-version 8.14.3
   ```

### Problem: "No Main Manifest Attribute"

**Solution:**
- This error occurs when trying to run JAR directly
- Use `./gradlew composeApp:run` instead
- Or build proper executable: `./gradlew packageDistributionForCurrentOS`

### Problem: "Module with the Main dispatcher is missing"

**Solution:**
- This is a dependency issue
- Verify `kotlinx-coroutines-swing` is in dependencies
- Run: `./gradlew clean build`
- Already fixed in `build.gradle.kts`

### Problem: Room Database Errors

**Solution:**
```bash
# Clean build and regenerate Room code
./gradlew clean
./gradlew composeApp:kspKotlinDesktop
./gradlew composeApp:run
```

### Problem: Slow First Build

**Expected Behavior:**
- First build downloads ~200-300MB of dependencies
- Can take 5-10 minutes depending on internet speed
- Subsequent builds are much faster (30 seconds - 2 minutes)

**Speed it up:**
```bash
# Use Gradle daemon (enabled by default)
echo "org.gradle.daemon=true" >> gradle.properties

# Increase heap size for faster builds
echo "org.gradle.jvmargs=-Xmx4g -XX:MaxMetaspaceSize=1g" >> gradle.properties
```

---

## 🔍 Verifying Installation

### Check 1: Gradle Works
```bash
./gradlew --version
# Should show: Gradle 8.14.3, Kotlin 2.2.0, JVM 17+
```

### Check 2: Build Succeeds
```bash
./gradlew composeApp:build
# Should complete without errors
```

### Check 3: App Runs
```bash
./gradlew composeApp:run
# Should open desktop window
```

### Check 4: Database Created
After first run, check:
- **macOS/Linux**: `~/.multitenantproducts/database/products.db`
- **Windows**: `C:\Users\[username]\.multitenantproducts\database\products.db`

### Check 5: API Connection
In the app:
1. Check status bar at top
2. Should show: ✅ "All synced" (green) if online
3. Or: ⚠️ "Offline" (red) if no internet

---

## 📁 Project Structure After Setup

```
MultitenantProducts/
├── .gradle/                  # Gradle cache (auto-generated)
├── .idea/                    # IntelliJ IDEA config (auto-generated)
├── build/                    # Build outputs (auto-generated)
├── composeApp/
│   ├── build/               # Compiled outputs
│   ├── schemas/             # Room database schemas
│   └── src/
│       ├── commonMain/      # Shared Kotlin code
│       └── desktopMain/     # Desktop-specific code
├── gradle/                   # Gradle wrapper files
├── .gitignore               # Git ignore rules
├── build.gradle.kts         # Build configuration
├── gradle.properties        # Gradle properties
├── gradlew                  # Gradle wrapper (Unix)
├── gradlew.bat              # Gradle wrapper (Windows)
├── settings.gradle.kts      # Project settings
├── README.md                # Main documentation
├── USER_GUIDE.md            # User guide
├── SETUP.md                 # This file
├── DEPENDENCIES.md          # Dependency documentation
└── PRODUCTS_API.md          # API documentation
```

---

## 🎯 Next Steps After Setup

1. **✅ Run the Application**
   ```bash
   ./gradlew composeApp:run
   ```

2. **✅ Read User Guide**
   - Open `USER_GUIDE.md`
   - Learn how to use the app

3. **✅ Test Offline Mode**
   - Disconnect internet
   - Create/edit/delete products
   - Reconnect and verify sync

4. **✅ Explore the Code**
   - Open in IntelliJ IDEA
   - Browse `composeApp/src/commonMain/kotlin/`
   - See clean architecture implementation

---

## 🔄 Updating the Application

### Pull Latest Changes
```bash
git pull origin main
./gradlew clean build
./gradlew composeApp:run
```

### Clear Everything and Start Fresh
```bash
# Clean all build artifacts
./gradlew clean

# Remove Gradle cache
rm -rf .gradle

# Remove local database (will be recreated)
rm -rf ~/.multitenantproducts/database/products.db

# Rebuild and run
./gradlew composeApp:run
```

---

## 🧪 Running Tests

### Run All Tests
```bash
./gradlew composeApp:desktopTest
```

### Run Specific Test
```bash
./gradlew composeApp:desktopTest --tests "ComposeAppDesktopTest"
```

### Test with Coverage
```bash
./gradlew composeApp:desktopTest jacocoTestReport
# Report: composeApp/build/reports/jacoco/test/html/index.html
```

---

## 📦 Building for Distribution

### Package for Current OS
```bash
./gradlew composeApp:packageDistributionForCurrentOS
```

Output location:
- **macOS**: `composeApp/build/compose/binaries/main/app/MultitenantProducts.app`
- **Windows**: `composeApp/build/compose/binaries/main/app/MultitenantProducts/`
- **Linux**: `composeApp/build/compose/binaries/main/app/MultitenantProducts/`

### Create DMG (macOS only)
```bash
./gradlew composeApp:packageDmg
```

### Create MSI (Windows only)
```bash
gradlew.bat composeApp:packageMsi
```

### Create DEB (Linux only)
```bash
./gradlew composeApp:packageDeb
```

---

## 🛡️ Security Notes

### API Key Configuration
- User ID is stored in `ApiConfig.kt`
- Not encrypted (for development)
- **For production**: Use environment variables or secure storage

### Database Security
- SQLite database is unencrypted
- Stored in user's home directory
- Accessible only to current user (OS-level security)

### Network Security
- All API calls use HTTPS
- No sensitive data stored locally

---

## 💡 Development Tips

### Hot Reload (Compose)
- Compose supports hot reload in some cases
- Modify UI code → App may update without restart
- If not working, restart the app

### Debugging
```bash
# Run with debug logging
./gradlew composeApp:run --debug
```

### Performance Profiling
- Use IntelliJ IDEA Profiler
- Run → Profile → composeApp:run

### Database Inspection
```bash
# View database content
sqlite3 ~/.multitenantproducts/database/products.db

# Run queries
sqlite> SELECT * FROM products;
sqlite> SELECT * FROM queued_operations;
sqlite> .exit
```

---

## 📞 Getting Help

### Documentation
- **README.md**: Overview and quick start
- **USER_GUIDE.md**: How to use the app
- **DEPENDENCIES.md**: Technical dependencies
- **PRODUCTS_API.md**: API documentation

### Common Commands Reference
```bash
# Build
./gradlew composeApp:build

# Run
./gradlew composeApp:run

# Clean
./gradlew clean

# Test
./gradlew composeApp:desktopTest

# Package
./gradlew composeApp:packageDistributionForCurrentOS
```

### Support Contact
- **Technical Review**: michael.holtrack@gmail.com

---

**Setup Complete! 🎉**

You're ready to use the MultitenantProducts Desktop Application.

Next: Read `USER_GUIDE.md` to learn how to use the app.
