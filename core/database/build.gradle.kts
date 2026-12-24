plugins {
    id("template.android.library")
    id("template.hilt")
}

android {
    namespace = "com.ngoctientnt.template.core.database"
}

androidComponents {
    // MigrationTestHelper reads the exported schemas as assets.
    onVariants { it.androidTest?.sources?.assets?.addStaticSourceDirectory("schemas") }
}

ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
    arg("room.incremental", "true")
    arg("room.expandProjection", "true")
}

// See README_ROOM.md for adding entities, DAOs and migrations.
dependencies {
    api(libs.androidx.room.runtime)
    api(libs.androidx.paging.runtime)
    implementation(project(":core:common"))
    implementation(project(":core:security"))
    implementation(libs.androidx.room.ktx)
    implementation(libs.androidx.room.paging)
    implementation(libs.sqlcipher.android)
    ksp(libs.androidx.room.compiler)
    testImplementation(project(":core:testing"))
    androidTestImplementation(libs.androidx.arch.core.testing)
    androidTestImplementation(libs.androidx.espresso.core) // Brings AndroidJUnitRunner.
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.room.testing)
    androidTestImplementation(libs.kotlinx.coroutines.test)
}
