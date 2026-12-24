plugins {
    `kotlin-dsl`
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(17))
}

/** Plugin marker coordinates, so versions live only in gradle/libs.versions.toml. */
fun marker(plugin: Provider<PluginDependency>) =
    plugin.map { "${it.pluginId}:${it.pluginId}.gradle.plugin:${it.version}" }

dependencies {
    implementation(marker(libs.plugins.android.application))
    implementation(marker(libs.plugins.kotlin.compose))
    implementation(marker(libs.plugins.kotlin.serialization))
    implementation(marker(libs.plugins.hilt))
    implementation(marker(libs.plugins.ksp))
    implementation(marker(libs.plugins.detekt))
    implementation(marker(libs.plugins.kover))
    implementation(marker(libs.plugins.ktlint))
}

gradlePlugin {
    plugins {
        register("androidLibrary") {
            id = "template.android.library"
            implementationClass = "AndroidLibraryConventionPlugin"
        }
        register("androidCompose") {
            id = "template.android.compose"
            implementationClass = "AndroidComposeConventionPlugin"
        }
        register("androidFeature") {
            id = "template.android.feature"
            implementationClass = "AndroidFeatureConventionPlugin"
        }
        register("hilt") {
            id = "template.hilt"
            implementationClass = "HiltConventionPlugin"
        }
        register("quality") {
            id = "template.quality"
            implementationClass = "QualityConventionPlugin"
        }
    }
}
