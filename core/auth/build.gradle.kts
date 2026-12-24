plugins {
    id("template.android.library")
    id("template.hilt")
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.ngoctientnt.template.core.auth"
}

dependencies {
    api(project(":core:network"))
    implementation(project(":core:navigation"))
    implementation(project(":core:security"))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.credentials)
    implementation(libs.androidx.credentials.play.services.auth)
    implementation(libs.facebook.login)
    implementation(libs.googleid)
    testImplementation(project(":core:testing"))
}
