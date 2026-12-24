plugins {
    id("template.android.library")
    id("template.hilt")
}

android {
    namespace = "com.ngoctientnt.template.core.common"
}

dependencies {
    api(libs.androidx.lifecycle.viewmodel.ktx)
    api(libs.kotlinx.coroutines.core)
    testImplementation(project(":core:testing"))
}
