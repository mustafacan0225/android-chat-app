import com.android.build.api.variant.LibraryAndroidComponentsExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.tasks.testing.Test
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.findByType
import org.gradle.kotlin.dsl.register
import org.gradle.kotlin.dsl.withType
import org.gradle.testing.jacoco.plugins.JacocoPluginExtension
import org.gradle.testing.jacoco.plugins.JacocoTaskExtension
import org.gradle.testing.jacoco.tasks.JacocoReport
import java.util.Locale

class JacocoConventionPlugin : Plugin<Project> {

    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("jacoco")

            extensions.configure<JacocoPluginExtension> {
                toolVersion = "0.8.10"
            }

            tasks.withType<Test>().configureEach {
                configure<JacocoTaskExtension> {
                    isIncludeNoLocationClasses = true
                    excludes = listOf("jdk.internal.*")
                }
            }

            val jacocoTestReport = tasks.register("jacocoTestReport")

            val components = extensions.findByType<LibraryAndroidComponentsExtension>()
            if (components != null) {
                components.onVariants(components.selector().all()) { variant ->
                    val unitTestTaskName = "test${variant.name.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString() }}UnitTest"

                    val reportTask = tasks.register("jacoco${unitTestTaskName.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString() }}Report", JacocoReport::class) {
                        dependsOn(unitTestTaskName)

                        reports {
                            xml.required.set(true)
                            html.required.set(true)
                        }

                        classDirectories.setFrom(
                            fileTree("${layout.buildDirectory.get()}/tmp/kotlin-classes/${variant.name}") {
                                exclude(
                                    "**/R.class",
                                    "**/R$*.class",
                                    "**/BuildConfig.*",
                                    "**/Manifest*.*"
                                )
                            }
                        )

                        sourceDirectories.setFrom(files("$projectDir/src/main/java", "$projectDir/src/main/kotlin"))
                        executionData.setFrom(file("${layout.buildDirectory.get()}/jacoco/$unitTestTaskName.exec"))
                    }

                    jacocoTestReport.get().dependsOn(reportTask)
                }
            }
        }
    }
}
