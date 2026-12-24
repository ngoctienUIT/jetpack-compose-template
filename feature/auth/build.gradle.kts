plugins {
    id("template.android.feature")
}

android {
    namespace = "com.ngoctientnt.template.feature.auth"
}

dependencies {
    implementation(project(":core:auth"))
    implementation(libs.androidx.activity.compose)
}
