plugins {
    kotlin("jvm") version "2.2.21"
    id("org.jetbrains.compose") version "1.9.3"
    id("org.jetbrains.kotlin.plugin.compose") version "2.2.21"
}

group = "com.auroraplayer"
version = "0.1.0"

dependencies {
    implementation(compose.desktop.currentOs)
    implementation(compose.material3)
    implementation(compose.foundation)
    implementation(compose.ui)
    implementation(compose.runtime)

    testImplementation(kotlin("test"))
}

kotlin {
    jvmToolchain(17)
}

compose.desktop {
    application {
        mainClass = "com.auroraplayer.MainKt"

        nativeDistributions {
            targetFormats(org.jetbrains.compose.desktop.application.dsl.TargetFormat.Exe)
            packageName = "Aurora Player"
            packageVersion = "0.1.0"
            description = "Modern local media player for Windows 11"
            vendor = "Aurora Player Project"

            windows {
                menuGroup = "Aurora Player"
                shortcut = true
                perUserInstall = true
            }
        }
    }
}

tasks.test {
    useJUnitPlatform()
}
