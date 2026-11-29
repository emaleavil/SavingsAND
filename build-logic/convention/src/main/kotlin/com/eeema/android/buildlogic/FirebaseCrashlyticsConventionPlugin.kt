package com.eeema.android.buildlogic

import com.eeema.android.buildlogic.extensions.implementation
import com.eeema.android.buildlogic.extensions.libs
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.apply
import org.gradle.kotlin.dsl.dependencies

class FirebaseCrashlyticsConventionPlugin : Plugin<Project> {

    override fun apply(target: Project) {
        target.configure()
    }

    private fun Project.configure() {
        apply(plugin = "com.google.gms.google-services")
        apply(plugin = "com.google.firebase.crashlytics")

        dependencies {
            implementation(platform(libs.findLibrary("firebase-bom").get()))
            implementation(libs.findLibrary("firebase-crashlytics").get())
            implementation(libs.findLibrary("firebase-analytics").get())
        }
    }
}
