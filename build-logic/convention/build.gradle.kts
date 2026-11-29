import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    `kotlin-dsl`
    alias(libs.plugins.android.lint)
}

group = "com.eeema.android.buildlogic"

java {
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_21
    }
}

tasks {
    validatePlugins {
        enableStricterValidation = true
        failOnWarning = true
    }
}


dependencies {
    compileOnly(libs.android.gradlePlugin)
    compileOnly(libs.compose.gradlePlugin)
    compileOnly(libs.kotlin.gradlePlugin)
    compileOnly(libs.spotless.gradlePlugin)
    compileOnly(libs.detekt.gradlePlugin)
    compileOnly(libs.google.services.gradlePlugin)
    compileOnly(libs.crashlytics.gradlePlugin)
    lintChecks(libs.androidx.lint.gradle)
}

gradlePlugin {
    plugins {
        register("spotless") {
            id = libs.plugins.custom.spotless.get().pluginId
            implementationClass = "com.eeema.android.buildlogic.SpotlessConventionPlugin"
        }
        register("detekt") {
            id = libs.plugins.custom.detekt.get().pluginId
            implementationClass = "com.eeema.android.buildlogic.DetektConventionPlugin"
        }
        register("androidLibrary") {
            id = libs.plugins.custom.android.library.get().pluginId
            implementationClass = "com.eeema.android.buildlogic.AndroidLibraryConventionPlugin"
        }
        register("androidLibraryCompose") {
            id = libs.plugins.custom.android.libraryCompose.get().pluginId
            implementationClass = "com.eeema.android.buildlogic.AndroidLibraryComposeConventionPlugin"
        }
        register("androidLint") {
            id = libs.plugins.custom.android.lint.get().pluginId
            implementationClass = "com.eeema.android.buildlogic.AndroidLintConventionPlugin"
        }
        register("firebaseCrashlytics") {
            id = libs.plugins.custom.firebase.crashlytics.get().pluginId
            implementationClass = "com.eeema.android.buildlogic.FirebaseCrashlyticsConventionPlugin"
        }
    }
}