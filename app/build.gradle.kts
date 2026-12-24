import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.firebase.crashlytics)
    alias(libs.plugins.firebase.performance)
    alias(libs.plugins.google.services)
    alias(libs.plugins.kotlin.compose)
    id("template.hilt")
    id("template.quality")
}

val signingPropertiesFile = rootProject.file("secrets/signing.properties")
val signingProperties = Properties().apply {
    if (signingPropertiesFile.exists()) {
        signingPropertiesFile.reader().use { load(it) }
    }
}

val brandProperties = Properties().apply {
    rootProject.file("config/brand.properties").reader().use { load(it) }
}

data class BrandConfig(
    val applicationId: String,
    val appNameProduction: String,
    val appNameStaging: String,
    val stagingApplicationIdSuffix: String,
    val stagingVersionNameSuffix: String,
    val splashDelayMs: Long,
    val imageDiskCacheDir: String,
) {
    val stagingApplicationId: String
        get() = applicationId + stagingApplicationIdSuffix
}

fun brandConfig(): BrandConfig {
    fun required(key: String): String =
        brandProperties.getProperty(key)?.trim()?.takeIf { it.isNotEmpty() }
            ?: error("Missing '$key' in brand config")

    fun optional(key: String, default: String): String =
        brandProperties.getProperty(key)?.trim()?.takeIf { it.isNotEmpty() } ?: default

    return BrandConfig(
        applicationId = required("application_id"),
        appNameProduction = required("app_name_production"),
        appNameStaging = required("app_name_staging"),
        stagingApplicationIdSuffix = optional("staging_application_id_suffix", ".staging"),
        stagingVersionNameSuffix = optional("staging_version_name_suffix", "-staging"),
        splashDelayMs = optional("splash_delay_ms", "1500").toLong(),
        imageDiskCacheDir = optional("image_disk_cache_dir", "image_cache"),
    )
}

val brand = brandConfig()

fun loadEnvProperties(flavorName: String): Properties {
    val envFile = rootProject.file("secrets/env.$flavorName.properties")
    val exampleFile = rootProject.file("secrets/env.$flavorName.properties.example")
    val fileToLoad = envFile.takeIf { it.exists() }
        ?: exampleFile.takeIf { it.exists() }
        ?: error(
            "Missing secrets/env.$flavorName.properties. " +
                "Copy secrets/env.$flavorName.properties.example and fill in your values.",
        )

    return Properties().apply {
        fileToLoad.reader().use { load(it) }
    }
}

fun String.toBuildConfigString(): String = "\"${replace("\\", "\\\\").replace("\"", "\\\"")}\""

// Unescaped, an apostrophe breaks the build and a leading @ or ? is read as a resource reference.
fun String.toStringResource(): String = replace("'", "\\'").replace("\"", "\\\"").replace(Regex("^[@?]"), "\\\\$0")

data class EnvConfig(
    val apiBaseUrl: String,
    val googleWebClientId: String,
    val facebookAppId: String,
    val facebookClientToken: String,
) {
    val facebookAppIdRes: String get() = facebookAppId.ifBlank { "0" }
    val facebookClientTokenRes: String get() = facebookClientToken.ifBlank { "0" }
    val fbLoginProtocolScheme: String get() = "fb$facebookAppIdRes"

    companion object {
        fun placeholder() = EnvConfig(
            apiBaseUrl = "https://unused.local/",
            googleWebClientId = "",
            facebookAppId = "",
            facebookClientToken = "",
        )
    }
}

fun envConfig(flavorName: String): EnvConfig {
    val props = loadEnvProperties(flavorName)
    fun optional(key: String, default: String = ""): String {
        return props.getProperty(key)?.trim()?.takeIf { it.isNotEmpty() } ?: default
    }
    fun required(key: String): String {
        return optional(key).ifEmpty {
            error("Missing '$key' in secrets/env.$flavorName.properties")
        }
    }

    return EnvConfig(
        apiBaseUrl = required("API_BASE_URL"),
        googleWebClientId = optional("GOOGLE_WEB_CLIENT_ID"),
        facebookAppId = optional("FACEBOOK_APP_ID"),
        facebookClientToken = optional("FACEBOOK_CLIENT_TOKEN"),
    )
}

private val envCache = mutableMapOf<String, EnvConfig>()

fun flavorsInCurrentTask(): Set<String>? =
    gradle.startParameter.taskNames
        .asSequence()
        .map { it.substringAfterLast(':').lowercase() }
        .flatMap { task ->
            buildList {
                if ("staging" in task) add("staging")
                if ("production" in task) add("production")
            }
        }
        .toSet()
        .takeIf { it.isNotEmpty() }

fun envFor(flavor: String): EnvConfig = envCache.getOrPut(flavor) {
    val activeFlavors = flavorsInCurrentTask()
    when {
        activeFlavors == null -> envConfig(flavor)
        flavor in activeFlavors -> envConfig(flavor)
        else -> EnvConfig.placeholder()
    }
}

fun com.android.build.api.dsl.ApplicationProductFlavor.applyEnv(
    environment: String,
    env: EnvConfig,
    appName: String,
    applicationIdSuffix: String? = null,
    versionNameSuffix: String? = null,
) {
    dimension = "environment"
    applicationIdSuffix?.let { this.applicationIdSuffix = it }
    versionNameSuffix?.let { this.versionNameSuffix = it }
    resValue("string", "app_name", appName.toStringResource())
    buildConfigField("String", "ENVIRONMENT", "\"$environment\"")
    buildConfigField("String", "API_BASE_URL", env.apiBaseUrl.toBuildConfigString())
    buildConfigField("String", "GOOGLE_WEB_CLIENT_ID", env.googleWebClientId.toBuildConfigString())
    buildConfigField("String", "FACEBOOK_APP_ID", env.facebookAppId.toBuildConfigString())
    buildConfigField("String", "FACEBOOK_CLIENT_TOKEN", env.facebookClientToken.toBuildConfigString())
    resValue("string", "facebook_app_id", env.facebookAppIdRes)
    resValue("string", "facebook_client_token", env.facebookClientTokenRes)
    resValue("string", "fb_login_protocol_scheme", env.fbLoginProtocolScheme)
}

android {
    namespace = brand.applicationId
    compileSdk = libs.versions.compileSdk.get().toInt()

    defaultConfig {
        applicationId = brand.applicationId
        minSdk = libs.versions.minSdk.get().toInt()
        targetSdk = libs.versions.targetSdk.get().toInt()
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        buildConfigField("long", "SPLASH_DELAY_MS", "${brand.splashDelayMs}L")
        buildConfigField("String", "IMAGE_DISK_CACHE_DIR", brand.imageDiskCacheDir.toBuildConfigString())

        vectorDrawables {
            useSupportLibrary = true
        }
    }

    signingConfigs {
        create("release") {
            if (signingPropertiesFile.exists()) {
                storeFile = rootProject.file(signingProperties.getProperty("storeFile"))
                storePassword = signingProperties.getProperty("storePassword")
                keyAlias = signingProperties.getProperty("keyAlias")
                keyPassword = signingProperties.getProperty("keyPassword")
            }
        }
    }

    flavorDimensions += "environment"
    productFlavors {
        create("staging") {
            applyEnv(
                environment = "staging",
                env = envFor("staging"),
                appName = brand.appNameStaging,
                applicationIdSuffix = brand.stagingApplicationIdSuffix,
                versionNameSuffix = brand.stagingVersionNameSuffix,
            )
        }
        create("production") {
            applyEnv(
                environment = "production",
                env = envFor("production"),
                appName = brand.appNameProduction,
            )
        }
    }

    buildTypes {
        debug {
            versionNameSuffix = "-debug"
            isMinifyEnabled = false
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
            if (signingPropertiesFile.exists()) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlin {
        jvmToolchain(17)
    }

    buildFeatures {
        buildConfig = true
        compose = true
        resValues = true
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }

    lint {
        abortOnError = true
        checkDependencies = true
        warningsAsErrors = true
        disable += setOf(
            "AndroidGradlePluginVersion",
            "GradleDependency",
            "NewerVersionAvailable",
            "OldTargetApi",
        )
    }
}

dependencies {
    implementation(project(":core:appinfo"))
    implementation(project(":core:auth"))
    implementation(project(":core:common"))
    implementation(project(":core:database"))
    implementation(project(":core:designsystem"))
    implementation(project(":core:navigation"))
    implementation(project(":core:network"))
    implementation(project(":core:notification"))
    implementation(project(":core:settings"))

    // Feature modules. `make gen-feature` adds a line here.
    implementation(project(":feature:auth"))
    implementation(project(":feature:explore"))
    implementation(project(":feature:home"))
    implementation(project(":feature:profile"))

    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.compose.adaptive.navigation)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.hilt.navigation.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.viewmodel.navigation3)
    implementation(libs.androidx.navigation3.ui)
    implementation(libs.coil.compose)
    // FacebookActivity and CustomTabActivity are declared in the app manifest.
    implementation(libs.facebook.login)

    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.analytics)
    implementation(libs.firebase.config)
    implementation(libs.firebase.crashlytics)
    implementation(libs.firebase.perf)

    testImplementation(project(":core:testing"))
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    debugImplementation(libs.androidx.compose.ui.tooling)
}

val validateProductionFirebase by tasks.registering(Exec::class) {
    group = "verification"
    description = "Fails before a production release while Firebase is a placeholder or still the template's."
    workingDir = rootProject.projectDir
    commandLine("python3", "scripts/brand_lib/cli.py", "validate", "--production")
}

val validateProductionSigning by tasks.registering {
    group = "verification"
    description = "Fails before a production release when signing credentials are missing."
    // Read here, not in doLast: the configuration cache cannot store references to this script.
    val isConfigured = signingPropertiesFile.exists()
    val missingKeys = listOf("storeFile", "storePassword", "keyAlias", "keyPassword")
        .filter { signingProperties.getProperty(it).isNullOrBlank() }
    val keyStore = signingProperties.getProperty("storeFile")?.let { rootProject.file(it) }
    doLast {
        check(isConfigured) {
            "Production release signing is not configured. Copy " +
                "secrets/signing.properties.example to secrets/signing.properties and provide a release keystore."
        }
        check(missingKeys.isEmpty()) {
            "Missing release signing properties: ${missingKeys.joinToString()}"
        }
        check(keyStore?.isFile == true) { "Release keystore does not exist: $keyStore" }
    }
}

// Guard the tasks that write the APK and the bundle, so install, sign and store-publishing tasks cannot
// skip the checks.
tasks.configureEach {
    if (name == "packageProductionRelease" || name == "packageProductionReleaseBundle") {
        dependsOn(validateProductionFirebase, validateProductionSigning)
    }
}
