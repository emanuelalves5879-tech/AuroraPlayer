plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

kotlin {
    jvm("desktop")
    jvmToolchain(21)

    sourceSets {
        val desktopMain by getting

        commonMain.dependencies {
            implementation(libs.compose.material3)
            implementation(libs.compose.foundation)
            implementation(libs.compose.animation)
        }
        desktopMain.dependencies {
            implementation(compose.desktop.currentOs)
            implementation(libs.jna)
            implementation(libs.sqlite)
            implementation(libs.serialization.json)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
}

compose.desktop {
    application {
        mainClass = "com.aurora.player.MainKt"

        nativeDistributions {
            packageName = "AuroraPlayer"
            packageVersion = "1.7.0"
            appResourcesRootDir.set(project.layout.projectDirectory.dir("resources"))
            // jdk.crypto.ec é necessário para conexões HTTPS no runtime reduzido.
            modules("jdk.unsupported", "java.sql", "jdk.crypto.ec")
            description = "Aurora Player"
            windows {
                iconFile.set(project.file("icon.ico"))
            }
        }
    }
}
