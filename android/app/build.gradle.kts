plugins {
    id("com.android.application") version "9.5.0"
}

// 앱은 저장소 맨 위의 index.html을 그대로 담는다. 게임을 고치면 앱에도 반영된다.
abstract class CopyGame : DefaultTask() {
    @get:InputFile
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val html: RegularFileProperty

    @get:OutputDirectory
    abstract val outputDir: DirectoryProperty

    @TaskAction
    fun copy() {
        html.get().asFile.copyTo(outputDir.file("index.html").get().asFile, overwrite = true)
    }
}

val copyGame = tasks.register<CopyGame>("copyGame") {
    html.set(rootProject.layout.projectDirectory.file("../index.html"))
}

androidComponents {
    onVariants { variant ->
        variant.sources.assets?.addGeneratedSourceDirectory(copyGame, CopyGame::outputDir)
    }
}

val keystorePath: String? = System.getenv("KEYSTORE_FILE")
val buildNumber = System.getenv("BUILD_NUMBER")?.toInt() ?: 1

android {
    namespace = "io.github.soonbum.windowsgames"
    compileSdk = 36

    defaultConfig {
        applicationId = "io.github.soonbum.windowsgames"
        minSdk = 26
        targetSdk = 36
        versionCode = buildNumber
        versionName = "1.0.$buildNumber"
    }

    signingConfigs {
        if (keystorePath != null) {
            create("release") {
                storeFile = file(keystorePath)
                // 키 파일 자체를 GitHub Secret으로 숨기므로 이 비밀번호는 비밀이 아니다.
                storePassword = "windowsgames"
                keyAlias = "windowsgames"
                keyPassword = "windowsgames"
            }
        }
    }

    buildTypes {
        release {
            // 서명 키가 없으면 테스트용 디버그 키로 서명한다.
            signingConfig = signingConfigs.getByName(if (keystorePath != null) "release" else "debug")
        }
    }
}
