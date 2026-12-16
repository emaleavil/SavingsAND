plugins {
    id(
        libs.plugins.custom.android.library
            .get()
            .pluginId,
    )
}

android {
    namespace = "com.eeema.android.data"
}

dependencies {
    implementation(project(":domain"))

    implementation(libs.koin.core)
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.kotlinx.coroutines.play.services)

    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.auth)
    implementation(libs.firebase.database)

    testImplementation(libs.junit)
}
