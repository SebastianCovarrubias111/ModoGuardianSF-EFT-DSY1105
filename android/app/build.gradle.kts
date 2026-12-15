import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    jacoco
}

// --- Configuración local (NO se sube a GitHub) ---------------------------------
// local.properties   -> api.host=10.0.2.2  (emulador) o la IP de tu PC (celular físico)
// keystore.properties -> datos de la firma del APK (ver README, sección "APK firmado")
val localProps = Properties().apply {
    val f = rootProject.file("local.properties")
    if (f.exists()) f.inputStream().use { load(it) }
}
val apiHost: String = localProps.getProperty("api.host", "10.0.2.2")

val keystoreProps = Properties().apply {
    val f = rootProject.file("keystore.properties")
    if (f.exists()) f.inputStream().use { load(it) }
}

/**
 * Genera res/xml/network_security_config.xml: HTTPS obligatorio para todo (incluida la API externa)
 * y HTTP permitido SOLO hacia el host del backend local configurado en api.host.
 */
abstract class GenerarNetworkConfig : DefaultTask() {
    @get:Input abstract val hosts: ListProperty<String>
    @get:OutputDirectory abstract val salida: DirectoryProperty

    @TaskAction
    fun generar() {
        val dominios = hosts.get().distinct().joinToString("\n") { "        <domain includeSubdomains=\"false\">$it</domain>" }
        val xml = salida.get().dir("xml").asFile.apply { mkdirs() }.resolve("network_security_config.xml")
        xml.writeText(
            """<?xml version="1.0" encoding="utf-8"?>
<network-security-config>
    <base-config cleartextTrafficPermitted="false" />
    <domain-config cleartextTrafficPermitted="true">
$dominios
    </domain-config>
</network-security-config>
"""
        )
    }
}

val generarNetworkConfig = tasks.register<GenerarNetworkConfig>("generarNetworkConfig") {
    hosts.set(listOf("10.0.2.2", "localhost", apiHost))
}

androidComponents {
    onVariants { variant ->
        variant.sources.res?.addGeneratedSourceDirectory(generarNetworkConfig, GenerarNetworkConfig::salida)
    }
}

android {
    namespace = "cl.duoc.modoguardian"
    compileSdk = 35

    defaultConfig {
        applicationId = "cl.duoc.modoguardian"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        buildConfigField("String", "USUARIOS_URL", "\"http://$apiHost:8081/\"")
        buildConfigField("String", "OPERACIONES_URL", "\"http://$apiHost:8082/\"")
        buildConfigField("String", "MINDICADOR_URL", "\"https://mindicador.cl/\"")
    }

    signingConfigs {
        create("release") {
            if (keystoreProps.isNotEmpty()) {
                storeFile = rootProject.file(keystoreProps.getProperty("storeFile"))
                storePassword = keystoreProps.getProperty("storePassword")
                keyAlias = keystoreProps.getProperty("keyAlias")
                keyPassword = keystoreProps.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        debug {
            enableUnitTestCoverage = true
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            if (keystoreProps.isNotEmpty()) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    testOptions {
        unitTests.isReturnDefaultValues = true
    }
}

ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons)
    implementation(libs.androidx.navigation.compose)

    // Room (persistencia local)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    // Retrofit (backend propio + API externa)
    implementation(libs.retrofit)
    implementation(libs.retrofit.gson)
    implementation(libs.okhttp.logging)

    // Coroutines + GPS
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.kotlinx.coroutines.play.services)
    implementation(libs.play.services.location)
    implementation(libs.coil.compose)

    testImplementation(libs.junit)
    testImplementation(libs.mockk)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.okhttp.mockwebserver)

    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    debugImplementation(libs.androidx.compose.ui.tooling)
}

// ---------------------------------------------------------------------------------
// Reporte de cobertura: ./gradlew jacocoTestReport
// Mide la LÓGICA de la app (domain, repository, viewmodel, utils puros, mapeos de red).
// Se excluyen pantallas Compose, código generado (Room, BuildConfig) y clases Android puras.
// ---------------------------------------------------------------------------------
val coverageExclusions = listOf(
    "**/R.class", "**/R$*.class", "**/BuildConfig.*", "**/Manifest*.*",
    "**/*_Impl*", "**/*Dao_Impl*", "**/AppDatabase*",
    "**/presentation/ui/**", "**/presentation/navigation/**",
    "**/MainActivity*", "**/ModoGuardianApp*", "**/AppContainer*",
    "**/utils/CameraUtils*", "**/utils/LocationHelper*", "**/utils/ImageUtils*",
    "**/data/network/RetrofitProvider*", "**/*ComposableSingletons*", "**/*\$Companion*Factory*"
)

tasks.register<JacocoReport>("jacocoTestReport") {
    dependsOn("testDebugUnitTest")
    group = "verification"
    description = "Genera el reporte de cobertura de las pruebas unitarias (HTML y XML)."
    reports {
        xml.required.set(true)
        html.required.set(true)
    }
    val kotlinClasses = fileTree("${layout.buildDirectory.get().asFile}/tmp/kotlin-classes/debug") { exclude(coverageExclusions) }
    classDirectories.setFrom(kotlinClasses)
    sourceDirectories.setFrom(files("src/main/java"))
    executionData.setFrom(fileTree(layout.buildDirectory.get().asFile) {
        include("outputs/unit_test_code_coverage/debugUnitTest/testDebugUnitTest.exec")
    })
}
