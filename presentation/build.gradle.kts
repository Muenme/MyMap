import java.util.Properties
plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.hilt)
    alias(libs.plugins.ksp)
    alias(libs.plugins.kover)
}
val localProps =
    Properties().apply {
        val file = rootProject.file("local.properties")
        if (file.exists()) file.inputStream().use { load(it) }
    }
android {
    namespace = "com.example.presentation"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        minSdk = 24

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        buildConfigField("String", "TWO_GIS_KEY", "\"${localProps.getProperty("TWO_GIS_KEY", "")}\"")
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(project(":domain")) // зависит от domain слоя
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.core.ktx)
    implementation(libs.material)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.turbine)

    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)

    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)

    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.hilt.navigation.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.androidx.compose.material.icons.extended)

    implementation(libs.androidx.compose.material.icons.core)

    implementation(libs.osmdroid.android)
}
kover {
    reports {
        // По требованию считается только логика presentation (ViewModel и состояния).
        // Compose-экраны проверяются UI-тестами, поэтому из метрики исключаются.
        filters {
            excludes {
                classes(
                    "*Screen*",
                    "*ComposableSingletons*",
                    "*.ui.*",
                    "*.navigation.*",
                    "*.permission.*",
                    "*.splash.*",
                    "hilt_aggregated_deps.*",
                    "*_HiltModules*",
                    "*_HiltComponents*",
                    "*_Factory*",
                    "*_MembersInjector*",
                    "dagger.hilt.*",
                )
            }
        }
        verify {
            rule {
                minBound(60)
            }
        }
    }
}
