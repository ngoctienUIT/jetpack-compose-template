plugins {
    id("template.android.library")
    id("template.hilt")
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.ngoctientnt.template.core.network"
}

dependencies {
    api(project(":core:common"))
    api(libs.androidx.paging.runtime)
    api(libs.kotlinx.serialization.json)
    api(libs.okhttp)
    api(libs.retrofit)
    implementation(project(":core:appinfo"))
    implementation(libs.converter.kotlinx.serialization)
    implementation(libs.logging.interceptor)
    testImplementation(project(":core:testing"))
}
