plugins {
    id("template.android.compose")
    id("template.hilt")
}

android {
    namespace = "com.ngoctientnt.template.core.appinfo"
}

dependencies {
    implementation(project(":core:common"))
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.okhttp)
    testImplementation(project(":core:testing"))
}
