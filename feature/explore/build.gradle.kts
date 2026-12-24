plugins {
    id("template.android.feature")
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.ngoctientnt.template.feature.explore"
}

dependencies {
    implementation(project(":core:network"))
    implementation(libs.androidx.paging.compose)
}
