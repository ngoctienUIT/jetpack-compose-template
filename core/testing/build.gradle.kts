plugins {
    id("template.android.library")
}

android {
    namespace = "com.ngoctientnt.template.core.testing"
}

dependencies {
    api(libs.junit)
    api(libs.kotlinx.coroutines.test)
}
