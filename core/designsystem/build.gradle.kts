plugins {
    id("template.android.compose")
}

android {
    namespace = "com.ngoctientnt.template.core.designsystem"
}

dependencies {
    api(project(":core:settings"))
    api(platform(libs.androidx.compose.bom))
    api(libs.androidx.compose.material3)
    api(libs.androidx.compose.material.icons.extended)
    api(libs.androidx.compose.ui)
    api(libs.androidx.compose.ui.tooling.preview)
    implementation(project(":core:common"))
    implementation(libs.androidx.core.ktx)
    implementation(libs.coil.compose)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
