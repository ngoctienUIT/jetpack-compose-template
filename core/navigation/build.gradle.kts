plugins {
    id("template.android.compose")
    id("template.hilt")
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.ngoctientnt.template.core.navigation"
}

dependencies {
    api(libs.androidx.navigation3.runtime)
    implementation(libs.kotlinx.serialization.json)
    testImplementation(project(":core:testing"))
}
