import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.compose.compiler.gradle.ComposeFeatureFlag

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.kotlinSerialization)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.ksp)
    alias(libs.plugins.room)
}

kotlin {
    jvm("desktop") {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
            // Allow experimental time API
            freeCompilerArgs.add("-opt-in=kotlin.time.ExperimentalTime")
        }
    }
    
    sourceSets {
        commonMain.dependencies {
            // Compose
            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation(compose.material3)
            implementation(compose.ui)
            implementation(compose.components.resources)
            implementation(compose.components.uiToolingPreview)
            
            // Room Database
            implementation(libs.room.runtime)
            implementation(libs.sqlite.bundled)
            
            // Ktor Client
            implementation(libs.ktor.client.core)
            implementation(libs.ktor.client.content.negotiation)
            implementation(libs.ktor.serialization.kotlinx.json)
            implementation(libs.ktor.client.logging)
            
            // Koin Dependency Injection
            implementation(libs.koin.core)
            implementation(libs.koin.compose)
            implementation(libs.koin.compose.viewmodel)
            
            // Kotlinx Libraries
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.kotlinx.datetime)
            
            // Lifecycle & ViewModel
            implementation(libs.androidx.lifecycle.viewmodel.compose)
            implementation(libs.androidx.lifecycle.runtime.compose)
        }
        
        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.kotlinx.coroutines.test)
        }
        
        val desktopMain by getting {
            dependencies {
                implementation(compose.desktop.currentOs)
                
                // Desktop-specific
                implementation(libs.ktor.client.cio)
                implementation(libs.kotlinx.coroutines.swing)
                implementation(libs.logback.classic)
            }
        }
    }
}

// KSP configuration for Room
dependencies {
    add("kspDesktop", libs.room.compiler)
}

// Room schema directory
room {
    schemaDirectory("$projectDir/schemas")
}

// Compose Desktop application configuration
compose.desktop {
    application {
        mainClass = "com.multitenantproducts.MainKt"

        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb)
            packageName = "MultitenantProducts"
            packageVersion = "1.0.0"
            
            macOS {
                bundleID = "com.multitenantproducts.app"
            }
        }
    }
}

// Compose compiler options
composeCompiler {
    // StrongSkipping is enabled by default in Kotlin 2.2.0+
    // No need to explicitly enable it
}


// Fix KSP task dependencies with Compose resource generation
tasks.configureEach {
    if (name == "kspKotlinDesktop") {
        mustRunAfter(
            "generateComposeResClass",
            "generateResourceAccessorsForCommonMain",
            "generateResourceAccessorsForDesktopMain",
            "generateExpectResourceCollectorsForCommonMain",
            "generateActualResourceCollectorsForDesktopMain"
        )
    }
}
