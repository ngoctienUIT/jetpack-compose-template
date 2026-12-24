plugins {
    id("template.android.library")
    id("template.hilt")
}

android {
    namespace = "com.ngoctientnt.template.core.security"
}

dependencies {
    api(libs.androidx.datastore.preferences)
    implementation(project(":core:common"))
    implementation(libs.androidx.datastore.tink)
    // Legacy EncryptedSharedPreferences migration only, see LegacyEncryptedSharedPreferencesMigration.kt
    implementation(libs.androidx.security.crypto)
    testImplementation(project(":core:testing"))
}
