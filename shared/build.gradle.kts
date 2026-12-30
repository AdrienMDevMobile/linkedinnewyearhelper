plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

kotlin {
    jvm()
    sourceSets {
        // Desktop (JVM) only, see docs/adr/0001: everything lives in jvmMain because it needs java.io, AWT and Commons CSV.
        jvmMain.dependencies {
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.ui)
            implementation(libs.compose.components.resources)
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.androidx.lifecycle.viewmodelCompose)
            implementation(libs.kotlinx.coroutinesCore)
            implementation(libs.commons.csv)
        }
        jvmTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.kotlinx.coroutinesTest)
        }
    }
}

// "auto" only checks commonMain's implementation/api for components-resources; this module keeps everything in jvmMain (ADR 0001)
compose.resources { generateResClass = always }
