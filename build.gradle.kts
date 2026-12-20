import io.gitlab.arturbosch.detekt.Detekt

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.detekt)
}

// detekt запускається один раз на весь код (TASK-01.03). Плагін не підключається
// до Android-модулів напряму: detekt 1.23 не підтримує API варіантів AGP 9.
detekt {
    buildUponDefaultConfig = true
    config.setFrom(files("config/detekt/detekt.yml"))
    source.setFrom(
        files(
            "core/src/main/kotlin",
            "core/src/test/kotlin",
            "platform/src/main/java",
            "platform/src/main/kotlin",
            "platform/src/test/java",
            "app/src/main/java",
            "app/src/main/kotlin",
            "app/src/test/java",
            "app/src/androidTest/java",
        ),
    )
    parallel = true
}

tasks.withType<Detekt>().configureEach {
    jvmTarget = "17"
    reports {
        html.required.set(true)
        sarif.required.set(false)
        xml.required.set(false)
        txt.required.set(true)
        md.required.set(false)
    }
}

// Власний аналізатор detekt працює на Kotlin, під який його зібрано.
configurations.matching { it.name == "detekt" }.configureEach {
    resolutionStrategy.eachDependency {
        if (requested.group == "org.jetbrains.kotlin") {
            useVersion(libs.versions.detektKotlin.get())
            because("detekt 1.23.8 зібрано під Kotlin 2.0.21")
        }
    }
}
