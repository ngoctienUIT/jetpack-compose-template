plugins {
    id("template.android.library")
    id("template.hilt")
}

android {
    namespace = "com.ngoctientnt.template.core.settings"
}

dependencies {
    implementation(project(":core:common"))
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.datastore.preferences)
}
