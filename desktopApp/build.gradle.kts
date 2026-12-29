import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    alias(libs.plugins.kotlinJvm)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

dependencies {
    implementation(project(":shared"))

    implementation(libs.compose.ui)
    implementation(libs.kotlinx.coroutinesSwing)

    implementation(libs.compose.uiToolingPreview)
}

compose.desktop {
    application {
        mainClass = "com.example.linkedinnewyearhelper.MainKt"

        nativeDistributions {
            targetFormats(TargetFormat.Dmg)
            packageName = "LinkedInNewYearHelper"
            packageVersion = "1.0.0"
            modules("java.instrument", "java.sql", "jdk.unsupported") // java.sql is needed by Commons CSV
        }
    }
}
