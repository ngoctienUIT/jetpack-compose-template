import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.artifacts.ProjectDependency
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.project
import org.gradle.kotlin.dsl.withType

/** Everything a feature needs to draw a screen, inject a ViewModel and navigate. */
class AndroidFeatureConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("template.android.compose")
        pluginManager.apply("template.hilt")

        dependencies {
            add("implementation", project(":core:common"))
            add("implementation", project(":core:designsystem"))
            add("implementation", project(":core:navigation"))
            add("implementation", libs.library("androidx-hilt-navigation-compose"))
            add("implementation", libs.library("androidx-lifecycle-runtime-compose"))
            add("implementation", libs.library("androidx-lifecycle-viewmodel-compose"))
            add("testImplementation", project(":core:testing"))
        }

        configurations.configureEach {
            dependencies.withType<ProjectDependency>().configureEach {
                check(!path.startsWith(":feature:") || path == target.path) {
                    "${target.path} must not depend on $path. Navigate through a route in :core:navigation instead."
                }
            }
        }
    }
}
