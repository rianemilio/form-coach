import java.net.URI

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

/** Fetches the pose models at build time so binaries stay out of git. */
abstract class DownloadPoseModels : DefaultTask() {
    @get:Input
    abstract val modelUrls: MapProperty<String, String>

    @get:OutputDirectory
    abstract val outputDir: DirectoryProperty

    @TaskAction
    fun download() {
        modelUrls.get().forEach { (fileName, url) ->
            val target = outputDir.file(fileName).get().asFile
            val partial = File(target.path + ".part")
            URI(url).toURL().openStream().use { input ->
                partial.outputStream().use { input.copyTo(it) }
            }
            partial.renameTo(target)
        }
    }
}

val downloadPoseModels = tasks.register<DownloadPoseModels>("downloadPoseModels") {
    val base = "https://storage.googleapis.com/mediapipe-models/pose_landmarker"
    for (tier in listOf("lite", "full")) {
        val name = "pose_landmarker_$tier"
        modelUrls.put("$name.task", "$base/$name/float16/1/$name.task")
    }
    outputDir.set(layout.buildDirectory.dir("generated/poseModels"))
}

androidComponents {
    onVariants { variant ->
        variant.sources.assets?.addGeneratedSourceDirectory(
            downloadPoseModels,
            DownloadPoseModels::outputDir,
        )
    }
}

android {
    namespace = "dev.formcoach.app"
    compileSdk {
        version = release(37) { minorApiLevel = 2 }
    }

    defaultConfig {
        applicationId = "dev.formcoach.app"
        minSdk = 28
        targetSdk = 36
        // CI injects these; local builds fall back to dev values.
        versionCode = System.getenv("VERSION_CODE")?.toInt() ?: 1
        versionName = System.getenv("VERSION_NAME") ?: "0.0.0-dev"
        // Phones are ARM; x86 builds only matter for emulators and add ~45 MB.
        ndk { abiFilters += listOf("arm64-v8a", "armeabi-v7a") }
    }

    signingConfigs {
        val keystorePath = System.getenv("SIGNING_KEYSTORE_PATH")
        if (keystorePath != null) {
            create("release") {
                storeFile = file(keystorePath)
                storePassword = System.getenv("SIGNING_KEYSTORE_PASSWORD")
                keyAlias = System.getenv("SIGNING_KEY_ALIAS")
                keyPassword = System.getenv("SIGNING_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = signingConfigs.findByName("release")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    androidResources {
        // MediaPipe memory-maps models, which needs them stored uncompressed.
        noCompress += "task"
    }

    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(project(":domain"))
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.material3)
    implementation(libs.androidx.activity.compose)
    implementation(libs.camera.camera2)
    implementation(libs.camera.view)
    implementation(libs.mediapipe.tasks.vision)
}
