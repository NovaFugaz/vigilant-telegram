import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
    jacoco
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(17))
    }
}

android {
    namespace = "com.bexai.bexaiinventory"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.bexai.bexaiinventory"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        create("release") {
            val keystorePropertiesFile = rootProject.file("keystore.properties")
            if (keystorePropertiesFile.exists()) {
                val properties = Properties().apply {
                    load(keystorePropertiesFile.inputStream())
                }
                val storeFilePath = properties.getProperty("storeFile") ?: "release-key.jks"
                storeFile = if (file(storeFilePath).exists()) file(storeFilePath) else rootProject.file(storeFilePath)
                storePassword = properties.getProperty("storePassword")
                keyAlias = properties.getProperty("keyAlias")
                keyPassword = properties.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        debug {
            enableUnitTestCoverage = true
        }
        release {
            signingConfig = signingConfigs.getByName("release")
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        compose = true
    }

    testOptions {
        unitTests.isReturnDefaultValues = true
        unitTests.isIncludeAndroidResources = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.text)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.material3)
    implementation(libs.play.services.mlkit.barcode.scanning)
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)

    // Navegación
    // Este me tiró error pero estaba bien, tuve que tirar un sync project with gradle files
    // y/o siempre puedes invalidar caches o reiniciar el android studio.
    // Las caché son horribles, las odio. (Nacchi)
    implementation(libs.androidx.navigation.compose)

    // Esto es exclusivamente porque los íconos, heavy sigh
    // Este error no nos lo sacamos todavía, pero voy a buscar alternativas.
    // Por último tiro los íconos que usaremos a los resources.
    implementation(libs.androidx.compose.material.icons.extended)

    // Hilt
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.androidx.hilt.navigation.compose)

    // Room
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    // CameraX
    implementation(libs.androidx.camera.core)
    implementation(libs.androidx.camera.camera2)
    implementation(libs.androidx.camera.lifecycle)
    implementation(libs.androidx.camera.view)
    implementation(libs.androidx.camera.mlkit.vision)

    // Red (Retrofit & OkHttp)
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging.interceptor)

    // Fecha-Hora
    implementation(libs.kotlinx.datetime)
    implementation(libs.kotlinx.coroutines.android)

    // Testing Stack (JUnit 5, Kotest, MockK, Turbine, Coroutines-Test, Robolectric)
    testImplementation(libs.junit.jupiter)
    testImplementation(libs.junit.vintage)
    testImplementation(libs.kotest.runner)
    testImplementation(libs.kotest.assertions)
    testImplementation(libs.mockk)
    testImplementation(libs.turbine)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.core)
    testImplementation(libs.androidx.compose.ui.test.junit4)

    androidTestImplementation(libs.mockk)
    androidTestImplementation(libs.kotlinx.coroutines.test)
}

tasks.withType<Test> {
    useJUnitPlatform()
    extensions.configure<JacocoTaskExtension> {
        isIncludeNoLocationClasses = true
        excludes = listOf("jdk.internal.*")
    }
}

tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile>().configureEach {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

tasks.register<JacocoReport>("jacocoReporte") {
    dependsOn("testDebugUnitTest")

    reports {
        html.required.set(true)
        xml.required.set(true)
    }

    val excluir = listOf(
        "**/R.class",
        "**/R$*.class",
        "**/BuildConfig.*",
        "**/Manifest*.*",
        "**/MainActivity*",
        "**/BexAIInventoryApp*",
        "**/*_Factory*",
        "**/*_HiltModules*",
        "**/Hilt_*",
        "**/*_MembersInjector*",
        "**/dagger/hilt/**",
        "**/hilt_aggregated_deps/**",
        "**/*_Impl*",
        "**/*_Impl$*",
        "**/*Dao*",
        "**/*Database*",
        "**/*DataBase*",
        "**/data/local/AppDataBase*",
        "**/data/local/AppDatabase*",
        "**/data/local/entity/**",
        "**/*Entity*",
        "**/data/remote/dto/**",
        "**/*Dto*",
        "**/*Dto$*",
        "**/*DTO*",
        "**/domain/model/**",
        "**/di/**",
        "**/presentation/ui/view/**",
        "**/presentation/navigation/**",
        "**/*ComposableSingletons*",
        "**/data/remote/api/**",
        "**/data/local/seed/**",
        "**/util/GerenciaPdfExporter*",
        "**/util/VibrationHelper*",
        "**/presentation/ui/components/CameraPreview*"
    )

    val kotlinClassesDir = layout.buildDirectory.dir("tmp/kotlin-classes/debug").get().asFile
    val builtInKotlincDir = layout.buildDirectory.dir("intermediates/built_in_kotlinc/debug/compileDebugKotlin/classes").get().asFile
    val javacDir = layout.buildDirectory.dir("intermediates/javac/debug/compileDebugJavaWithJavac/classes").get().asFile

    val primaryKotlinDir = if (kotlinClassesDir.exists() && kotlinClassesDir.list()?.isNotEmpty() == true) {
        kotlinClassesDir
    } else {
        builtInKotlincDir
    }

    classDirectories.setFrom(
        fileTree(primaryKotlinDir) { exclude(excluir) },
        fileTree(javacDir) { exclude(excluir) }
    )

    sourceDirectories.setFrom(files("src/main/java", "src/main/kotlin"))

    executionData.setFrom(
        fileTree(layout.buildDirectory.dir("outputs/unit_test_code_coverage")) {
            include("**/*.exec", "**/*.ec")
        },
        fileTree(layout.buildDirectory.dir("jacoco")) {
            include("**/*.exec", "**/*.ec")
        }
    )
}
