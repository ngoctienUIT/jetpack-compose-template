plugins {
    id("template.android.library")
    id("template.hilt")
}

android {
    namespace = "com.ngoctientnt.template.core.notification"
}

dependencies {
    implementation(project(":core:common"))
    implementation(project(":core:network"))
    implementation(platform(libs.firebase.bom))
    implementation(libs.androidx.core.ktx)
    implementation(libs.firebase.messaging)
}
