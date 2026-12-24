plugins {
    id("template.android.feature")
}

android {
    namespace = "com.ngoctientnt.template.feature.profile"
}

dependencies {
    implementation(project(":core:auth"))
    implementation(project(":core:settings"))
}
