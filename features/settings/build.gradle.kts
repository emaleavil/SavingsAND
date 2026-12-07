plugins {
    id(
        libs.plugins.custom.android.libraryCompose
            .get()
            .pluginId,
    )
}

android {
    namespace = "com.eeema.android.settings"
}

dependencies {
    implementation(project(":domain"))
    api(project(":features:login-api"))
    api(project(":features:settings-api"))
    api(project(":ui:components"))
    api(project(":ui:theme"))

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    implementation(libs.koin.androidx.compose)

    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
}
