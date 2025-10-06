#!/bin/bash

# MultitenantProducts - Development Helper Script

echo "🚀 MultitenantProducts Development Helper"
echo "========================================="
echo ""

# Check if we're in the correct directory
if [ ! -f "build.gradle.kts" ]; then
    echo "❌ Error: Please run this script from the project root directory"
    exit 1
fi

# Function to show menu
show_menu() {
    echo "Select an option:"
    echo "1) Sync Gradle Dependencies"
    echo "2) Clean Build"
    echo "3) Build Project"
    echo "4) Run Application"
    echo "5) Generate Room Schema"
    echo "6) Run Tests"
    echo "7) Create Distribution Package"
    echo "8) Check Dependency Versions"
    echo "9) Exit"
    echo ""
}

# Function to sync gradle
sync_gradle() {
    echo "📦 Syncing Gradle dependencies..."
    ./gradlew --refresh-dependencies
    echo "✅ Gradle sync complete!"
}

# Function to clean build
clean_build() {
    echo "🧹 Cleaning build..."
    ./gradlew clean
    echo "✅ Clean complete!"
}

# Function to build project
build_project() {
    echo "🔨 Building project..."
    ./gradlew build
    echo "✅ Build complete!"
}

# Function to run application
run_app() {
    echo "▶️  Running application..."
    ./gradlew :composeApp:run
}

# Function to generate room schema
generate_schema() {
    echo "📊 Generating Room schema..."
    ./gradlew kspCommonMainKotlinMetadata
    echo "✅ Schema generated in composeApp/schemas/"
}

# Function to run tests
run_tests() {
    echo "🧪 Running tests..."
    ./gradlew test
    echo "✅ Tests complete!"
}

# Function to create distribution
create_distribution() {
    echo "📦 Creating distribution package..."
    echo "Select target format:"
    echo "1) DMG (macOS)"
    echo "2) MSI (Windows)"
    echo "3) DEB (Linux)"
    echo "4) All platforms"
    read -p "Enter choice [1-4]: " dist_choice
    
    case $dist_choice in
        1)
            ./gradlew :composeApp:packageDmg
            ;;
        2)
            ./gradlew :composeApp:packageMsi
            ;;
        3)
            ./gradlew :composeApp:packageDeb
            ;;
        4)
            ./gradlew :composeApp:packageDistributionForCurrentOS
            ;;
        *)
            echo "❌ Invalid choice"
            return
            ;;
    esac
    echo "✅ Distribution created!"
}

# Function to check versions
check_versions() {
    echo "📋 Current Dependency Versions:"
    echo "================================"
    cat gradle/libs.versions.toml | grep "^kotlin = " | head -1
    cat gradle/libs.versions.toml | grep "^composeMultiplatform = " | head -1
    cat gradle/libs.versions.toml | grep "^room = " | head -1
    cat gradle/libs.versions.toml | grep "^ktor = " | head -1
    cat gradle/libs.versions.toml | grep "^koin = " | head -1
    echo ""
}

# Main loop
while true; do
    show_menu
    read -p "Enter your choice [1-9]: " choice
    echo ""
    
    case $choice in
        1)
            sync_gradle
            ;;
        2)
            clean_build
            ;;
        3)
            build_project
            ;;
        4)
            run_app
            ;;
        5)
            generate_schema
            ;;
        6)
            run_tests
            ;;
        7)
            create_distribution
            ;;
        8)
            check_versions
            ;;
        9)
            echo "👋 Goodbye!"
            exit 0
            ;;
        *)
            echo "❌ Invalid choice. Please select 1-9."
            ;;
    esac
    
    echo ""
    read -p "Press Enter to continue..."
    clear
done
