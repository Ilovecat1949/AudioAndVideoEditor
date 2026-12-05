plugins {
//    id("com.android.application")
//    id("org.jetbrains.kotlin.android")
//    id("com.google.devtools.ksp")
//    id("com.google.gms.google-services")
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.ksp)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.kotlin.parcelize)
//    id("org.jetbrains.kotlin.plugin.serialization")
}

android {
    namespace = "com.lovecatstack.audioandvideoeditor"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.lovecatstack.audioandvideoeditor"
        minSdk = 24
        targetSdk = 36
        versionCode = 14
        versionName = "1.0.14"
        ndkVersion="25.1.8937393"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
//        ndk{
//            abiFilters.addAll(arrayOf("arm64-v8a", "x86"))
//        }
        splits {
            abi {
                // 启用 ABI 分割
                isEnable = true
                // 清除默认包含的 ABI（如果有的话）
                reset()
                // 指定你想要包含的 ABI。
                // 建议包含 arm64-v8a 和 armeabi-v7a，因为它们覆盖了绝大多数设备。
                // 如果你的应用在模拟器上运行，或者需要支持一些较老的Intel设备，可以加上 x86 和 x86_64。"armeabi-v7a", "arm64-v8a", "x86", "x86_64"
                include("arm64-v8a","x86_64")
                // 设置为 false，表示生成多个 ABI 特定的 APK，而不是一个包含所有 ABI 的通用 APK
                isUniversalApk = false
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        compose = true
        aidl=true
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
    externalNativeBuild {
        cmake {
            path =file("src/main/cpp/CMakeLists.txt")
            version = "3.22.1"
        }
    }
}

dependencies {




    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)


    implementation(libs.androidx.documentfile)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.paging.compose)

    implementation(libs.androidx.room.runtime)
    ksp(libs.androidx.room.compiler)
    implementation(libs.androidx.room.ktx)

    implementation(libs.androidx.media3.exoplayer)
    implementation(libs.androidx.media3.exoplayer.dash)
    implementation(libs.androidx.media3.ui)

    implementation(libs.kotlinx.serialization.json)
}