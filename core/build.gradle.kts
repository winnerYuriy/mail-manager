import org.gradle.api.tasks.testing.logging.TestExceptionFormat
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// Чистий Kotlin/JVM (DEC-001, ADR-001): жодних залежностей від Android SDK і AndroidX.
plugins {
    alias(libs.plugins.kotlin.jvm)
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
        allWarningsAsErrors.set(true)
    }
}

dependencies {
    testImplementation(kotlin("test"))
    testImplementation(platform(libs.junit.bom))
    testImplementation(libs.junit.jupiter)
    testImplementation(libs.kotlinx.coroutines.test)
    // Локальний IMAPS/POP3S-сервер лише для тестів. Поштова бібліотека застосунку ще не вибрана (DEC-004),
    // тому протокольні тести-зразки говорять із сервером напряму через TLS-сокет.
    testImplementation(libs.greenmail)
    testRuntimeOnly(libs.junit.platform.launcher)
}

tasks.withType<Test>().configureEach {
    testLogging {
        events("passed", "failed", "skipped")
        exceptionFormat = TestExceptionFormat.FULL
    }
}

// Звичайні тести: без тих, що потребують Dovecot у контейнері.
tasks.test {
    useJUnitPlatform { excludeTags("dovecot") }
}

// Тести проти Dovecot: лише там, де запущено контейнер (test-servers/dovecot/start.sh, workflow test.yml).
val dovecotTest by tasks.registering(Test::class) {
    description = "Протокольні тести проти Dovecot у контейнері."
    group = "verification"
    testClassesDirs = sourceSets.test.get().output.classesDirs
    classpath = sourceSets.test.get().runtimeClasspath
    useJUnitPlatform { includeTags("dovecot") }
}
