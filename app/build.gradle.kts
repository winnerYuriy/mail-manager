plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "io.github.winneryuriy.mailmanager"
    // Compose BOM (TASK-01.02) вимагає компіляції з API 37.1+; targetSdk лишається 36 (DEC-009).
    compileSdk {
        version = release(37) {
            minorApiLevel = 2
        }
    }

    defaultConfig {
        applicationId = "io.github.winneryuriy.mailmanager"
        minSdk = 29
        targetSdk = 36
        versionCode = 1
        versionName = "0.1.0-alpha"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation(project(":platform"))
}
