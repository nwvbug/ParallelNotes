import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// Code shared between platforms. Only an Android target for now; iOS gets added once
// commonMain has no Android-only code left (see AGENTS.md, multiplatform migration).
plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.library)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.kotlin.compose)
}

kotlin {
    androidTarget {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_11)
        }
    }

    sourceSets {
        commonMain.dependencies {
            // api: the shared code's public signatures use Compose types (TextFieldValue, ImageVector).
            api(libs.jetbrains.compose.runtime)
            api(libs.jetbrains.compose.ui)
            // Fonts and icons in src/commonMain/composeResources; the app uses Res too.
            api(libs.jetbrains.compose.components.resources)
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
        }
    }
}

compose.resources {
    packageOfResClass = "com.nvemuri.parallelnotes.resources"
    publicResClass = true
}

android {
    namespace = "com.nvemuri.parallelnotes.shared"
    compileSdk = 36
    defaultConfig {
        minSdk = 24
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}
