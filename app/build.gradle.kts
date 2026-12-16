import java.util.Properties
import org.gradle.kotlin.dsl.KotlinClosure2

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.metrik.app"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.metrik.app"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "0.1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // URL de la API: se define al compilar en local.properties (metrik.api.url=https://.../api/v1/).
        // No se muestra ni se edita en la app.
        val localProps = Properties().apply {
            rootProject.file("local.properties").takeIf { it.exists() }?.inputStream()?.use { load(it) }
        }
        val apiUrl = (localProps.getProperty("metrik.api.url") ?: "http://10.0.2.2:8000/api/v1/").trimEnd('/') + "/"
        buildConfigField("String", "API_BASE_URL", "\"$apiUrl\"")
    }

    buildTypes {
        debug {
            // Cobertura de las pruebas JVM (JaCoCo): solo si se pide con -Pcobertura (./gradlew :app:createDebugUnitTestCoverageReport -Pcobertura)
            enableUnitTestCoverage = providers.gradleProperty("cobertura").isPresent
        }
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    // Pruebas organizadas como en el backend: tests/{unit,integration,functional,smoke,load,whitebox,support} + tests/fixtures.
    // Las clases ya existentes siguen en app/src/test; lo nuevo puede ir en cualquiera de estas carpetas.
    sourceSets.getByName("test") {
        listOf("unit", "integration", "functional", "smoke", "load", "whitebox", "support").forEach { kotlin.srcDir("../tests/$it") }
        resources.srcDir("../tests/fixtures")
    }
    testOptions {
        unitTests.isReturnDefaultValues = true
        unitTests.isIncludeAndroidResources = true // capturas de pantalla con Robolectric/Roborazzi
        unitTests.all {
            it.testLogging { events("passed", "failed"); showStandardStreams = true }
            it.systemProperty("roborazzi.test.record", "true")
            // Robolectric en JDK 17+: acceso a internals de java.io / java.lang
            it.jvmArgs("--add-opens=java.base/java.io=ALL-UNNAMED", "--add-opens=java.base/java.lang=ALL-UNNAMED", "--add-opens=java.base/java.util=ALL-UNNAMED")

            // Cada vez que se corren las pruebas, Gradle escribe build/pruebas-json/corrida.json con el
            // resultado real de CADA prueba (estado, tiempo, mensaje de fallo). No se edita a mano.
            val registro = mutableListOf<String>()
            fun q(s: String?): String {
                val t = (s ?: "").filter { c -> c >= ' ' }.replace("\\", "\\\\").replace("\"", "\\\"")
                return "\"" + t + "\""
            }
            // Log de cada prueba: lo que imprimió durante su ejecución (consola estándar y de error), como texto JSON
            val salida = mutableMapOf<String, StringBuilder>()
            fun ql(s: String?): String {
                val t = (s ?: "").take(20000).replace("\\", "\\\\").replace("\"", "\\\"").replace("\r", "").replace("\n", "\\n").replace("\t", "\\t")
                return "\"" + t.filter { c -> c >= ' ' } + "\""
            }
            it.onOutput(KotlinClosure2<TestDescriptor, TestOutputEvent, Unit>({ d, e ->
                salida.getOrPut("${d.className}::${d.name}") { StringBuilder() }.append(e.message)
                Unit
            }))
            it.afterTest(KotlinClosure2<TestDescriptor, TestResult, Unit>({ d, r ->
                val estado = when (r.resultType) {
                    TestResult.ResultType.SUCCESS -> "aprobada"
                    TestResult.ResultType.SKIPPED -> "omitida"
                    else -> "fallida"
                }
                val msg = r.exception?.message?.take(500)
                registro += "{\"clase\":${q(d.className)},\"metodo\":${q(d.name)},\"estado\":${q(estado)}," +
                    "\"tiempo_ms\":${r.endTime - r.startTime},\"inicio_ms\":${r.startTime},\"mensaje_fallo\":${q(msg)}," +
                    "\"log\":${ql(salida.remove("${d.className}::${d.name}")?.toString())}}"
                Unit
            }))
            it.afterSuite(KotlinClosure2<TestDescriptor, TestResult, Unit>({ d, r ->
                if (d.parent == null) { // suite raíz: toda la corrida
                    val dir = project.layout.buildDirectory.dir("pruebas-json").get().asFile
                    dir.mkdirs()
                    File(dir, "corrida.json").writeText(
                        "{\"tarea\":${q(it.path)},\"inicio_ms\":${r.startTime},\"fin_ms\":${r.endTime}," +
                            "\"total\":${r.testCount},\"aprobadas\":${r.successfulTestCount},\"fallidas\":${r.failedTestCount}," +
                            "\"omitidas\":${r.skippedTestCount},\"pruebas\":[" + registro.joinToString(",") + "]}",
                    )
                    registro.clear()
                }
                Unit
            }))
        }
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)

    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)
    implementation(libs.androidx.datastore.preferences)

    implementation(libs.retrofit)
    implementation(libs.retrofit.kotlinx.serialization)
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.kotlinx.coroutines.play.services)

    implementation(libs.arcore)
    implementation(libs.play.services.location)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.turbine)
    testImplementation(libs.okhttp.mockwebserver)
    testImplementation(libs.robolectric)
    testImplementation(libs.roborazzi)
    testImplementation(libs.roborazzi.compose)
    testImplementation(platform(libs.androidx.compose.bom))
    testImplementation(libs.androidx.compose.ui.test.junit4)

    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.test.core)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.rules)
    androidTestImplementation(libs.androidx.test.junit)
    androidTestImplementation(libs.androidx.room.testing)
    androidTestImplementation(libs.kotlinx.coroutines.test)
    androidTestImplementation(libs.okhttp.mockwebserver)
}
