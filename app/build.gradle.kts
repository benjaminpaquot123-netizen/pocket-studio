import java.time.LocalDate
import java.time.ZoneOffset

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.roborazzi)
}

// CI passes the workflow run number so every build installs over the previous one.
val envVersionCode = System.getenv("VERSION_CODE")?.toIntOrNull()
val ciVersionCode = envVersionCode ?: 1
val phase = 22
val releaseChannel = System.getenv("RELEASE_CHANNEL") ?: "dev"
val signingPassword: String? = System.getenv("SIGNING_PASSWORD")?.takeIf { it.isNotBlank() }
val signingStore = rootProject.file("signing/release.p12")
// A release APK must install over the published one: same key, higher versionCode. Without the
// secret and VERSION_CODE, a release build fails (checkReleaseSigning) unless it is asked for:
// -PunsignedRelease (CI: signed by apksigner in the publish job, the only one with the secret) or
// -PallowDebugSigning (a local check that the release builds; that APK must never reach the phone).
val unsignedRelease = providers.gradleProperty("unsignedRelease").isPresent
val allowDebugSigning = providers.gradleProperty("allowDebugSigning").isPresent
// The phone is arm64-v8a; x86_64 is only added for CI emulator smoke tests (-PemulatorAbi).
val abis = listOf("arm64-v8a") + if (providers.gradleProperty("emulatorAbi").isPresent) listOf("x86_64") else emptyList()
// « BenStudio Test » (docs/PLAN-TEST-APK.md, T0): -PbenTest builds the app with its robot inside, beside the real one
// (another applicationId, name and icon colour). No flavours: without the property, every task and the APK are unchanged,
// and the robot's sources (src/journey, src/benTest) only reach the unit tests. Signed with the local debug key, never
// with signing/release.p12, and R8-optimised like the real release (its measures must hold for the real app).
val benTest = providers.gradleProperty("benTest").isPresent
val benTestCommit: String = if (!benTest) "" else runCatching {
    providers.exec { commandLine("git", "rev-parse", "--short", "HEAD") }.standardOutput.asText.get().trim()
}.getOrDefault("?")

android {
    namespace = "com.pocketstudio.app"
    compileSdk = 37
    ndkVersion = "30.0.16248370"

    defaultConfig {
        applicationId = if (benTest) "com.pocketstudio.test" else "com.pocketstudio"
        minSdk = 31
        targetSdk = 37
        versionCode = ciVersionCode
        versionName = "0.$phase.$ciVersionCode"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        buildConfigField("String", "GITHUB_REPO", "\"benjaminpaquot123-netizen/pocket-studio\"")
        buildConfigField("String", "RELEASE_CHANNEL", "\"$releaseChannel\"")
        ndk {
            abiFilters += abis
        }
        if (benTest) resValue("string", "bentest_commit", benTestCommit)
    }

    signingConfigs {
        if (signingPassword != null && signingStore.exists()) {
            create("release") {
                storeFile = signingStore
                storeType = "PKCS12"
                storePassword = signingPassword
                keyAlias = "pocketstudio"
                keyPassword = signingPassword
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            if (benTest) proguardFiles("src/benTest/proguard-bentest.pro")
            signingConfig = when {
                benTest -> signingConfigs.getByName("debug")
                unsignedRelease -> null
                else -> signingConfigs.findByName("release") ?: signingConfigs.getByName("debug")
            }
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
        // BenStudio Test's commit (bentest_commit); off for the real app, as before.
        resValues = benTest
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    // The users' paths (docs/TESTS-REELS.md): one copy for the emulator's tests and Robolectric's.
    // BenStudio Test: the paths' robot (src/journey: Journey and its driver interface) and the in-app robot (src/benTest)
    // are in the app with -PbenTest only; otherwise the unit tests compile them, so that they are proven at every run.
    sourceSets {
        getByName("test").kotlin.srcDir("src/sharedTest/java")
        getByName("androidTest").kotlin.srcDir("src/sharedTest/java")
        if (benTest) {
            getByName("main").kotlin.srcDir("src/journey/java")
            getByName("main").kotlin.srcDir("src/benTest/java")
            getByName("main").res.srcDir("src/benTest/res")
        } else {
            getByName("test").kotlin.srcDir("src/journey/java")
            getByName("test").kotlin.srcDir("src/benTest/java")
            getByName("androidTest").kotlin.srcDir("src/journey/java")
        }
    }

    testOptions {
        unitTests {
            isIncludeAndroidResources = true
            all {
                it.systemProperty("robolectric.pixelCopyRenderMode", "hardware")
                // Robolectric's Android jar from Google's Maven Central mirror: repo1.maven.org rate-limits it
                // (429, 2026-11-24, every Robolectric class failed). CI prefetches it too (scripts/ci/robolectric-jar.sh).
                it.systemProperty(
                    "robolectric.dependency.repo.url",
                    (project.findProperty("robolectric.repo") as String?)
                        ?: "https://maven-central.storage-download.googleapis.com/maven2",
                )
                // Audit ultra round 1 (n° 17): file names in UTF-8 as on a phone (a POSIX locale made « ó » a « ? » on the bench).
                it.environment("LC_ALL", "C.UTF-8")
                // SDK 36 Robolectric needs JDK internals on JDK 21+.
                it.jvmArgs(
                    "--add-exports=java.base/jdk.internal.access=ALL-UNNAMED",
                    "--add-opens=java.base/java.io=ALL-UNNAMED",
                    // StrictMode in the tests (MainThreadIo): stacks deep enough to reach the app's frame under Compose.
                    "-XX:FlightRecorderOptions:stackdepth=512",
                )
                // The song bench (scripts/song-bench.sh): SongBenchExport records only when given -Pbench.out
                // (LiveSongRecorder, scripts/live-bench.sh: with -Pbench.live; -Pbench.loop for the soak).
                // (bench.sublayers=1: the bass music subs as layers of their bass, G1b SubLayers.)
                // (bench.guide=accept: each song followed to the end of its Guide's parcours first, G6.)
                // RealProjectsTest (docs/TESTS-REELS.md): -Preal.projects, -Preal.out, -Preal.live, -Preal.render.
                // The « testeur humain » bench (scripts/human-tester.sh): -Phuman.dir, its seats side by side.
                for (key in listOf("bench.out", "bench.profiles", "bench.render", "bench.styles", "bench.guide", "bench.live", "bench.seconds", "bench.listen", "bench.packs", "bench.loop", "bench.sublayers", "real.projects", "real.out", "real.live", "real.render", "human.dir", "human.moteur", "persona.dir", "tuto.langs", "audit", "strict")) {
                    providers.gradleProperty(key).orNull?.let { value -> it.systemProperty("ps.$key", value) }
                }
                if (providers.gradleProperty("human.dir").isPresent) it.maxParallelForks = 4
                // Tour 6, lot « stable »: -Pshuffle=<seed> runs the whole suite in one JVM in an order drawn from the seed
                // (ShuffledOrderTest, a suite of every test class): each class meets other neighbours than the alphabetical ones.
                providers.gradleProperty("shuffle").orNull?.let { seed ->
                    it.systemProperty("ps.shuffle", seed)
                    it.filter.includeTestsMatching("com.pocketstudio.app.ShuffledOrderTest")
                }
                // PLAN-RESTE 4.3: a run's JUnit XML in a folder of its own (-Ptest.results.dir), so that two self-tests (or two
                // passes of one) never read or wipe each other's results in the shared build/test-results.
                providers.gradleProperty("test.results.dir").orNull?.let { d -> it.reports.junitXml.outputLocation.set(file(d)) }
                // CI shards (scripts/ci/shards.py): -Pshard.classes=<file> runs only the top-level classes listed there (one per
                // line; a nested class follows its outer class). The CI checks that the shards' lists make the whole suite.
                providers.gradleProperty("shard.classes").orNull?.let { path ->
                    val mine = rootProject.file(path).readLines().map { l -> l.trim() }.filter { l -> l.isNotEmpty() }.toSet()
                    it.inputs.property("shard.classes", mine.sorted().joinToString(","))
                    it.exclude(org.gradle.api.specs.Spec<org.gradle.api.file.FileTreeElement> { e ->
                        !e.isDirectory && e.name.endsWith(".class") &&
                            e.path.removeSuffix(".class").substringBefore('$').replace('/', '.') !in mine
                    })
                }
                // Every style's song in one run (or every preview, PreviewLevelBench): more room than the tests need.
                // The suite itself (audit stage 1, flaky tests): a worker runs hundreds of Robolectric classes, more than one
                // sandbox at a time; at Gradle's default 512 MB its old generation filled up (99.9 %, 500 full GCs): tests
                // ran out of heap or out of their wall-clock waits, and the last worker crawled on for half an hour.
                it.maxHeapSize = if (listOf("bench.live", "bench.out", "bench.render").any { k -> providers.gradleProperty(k).isPresent }) "3g" else "2g"
            }
        }
    }

    packaging {
        jniLibs.useLegacyPackaging = false
    }
}

// BenStudio Test's own launcher, name and icon (its manifest merged over the app's).
if (benTest) {
    androidComponents {
        onVariants { variant -> variant.sources.manifests.addStaticManifestFile("src/benTest/AndroidManifest.xml") }
    }
}

val checkReleaseSigning = tasks.register("checkReleaseSigning") {
    val signed = signingPassword != null && signingStore.exists()
    val hasVersionCode = envVersionCode != null
    val unsigned = unsignedRelease
    // BenStudio Test installs beside the app, never over it: the local debug key, no published versionCode to beat.
    val debugAllowed = allowDebugSigning || benTest
    // G12 (PLAN-TOUR-10 § 9.2): no APK without Benjamin asking. Outside CI, a release build needs an open, dated line
    // of his in docs/PROMESSES.md (« - [ ] <date of the last 7 days> … APK | release | BenStudio Test … »).
    val inCi = System.getenv("CI") == "true" || System.getenv("GITHUB_ACTIONS") == "true"
    val promises = providers.gradleProperty("promessesFile").map { file(it) }.getOrElse(rootProject.file("docs/PROMESSES.md"))
    val request = Regex("""^\s*- \[ ] (\d{4}-\d{2}-\d{2})\b.*\b(APK|release|BenStudio Test)\b""", RegexOption.IGNORE_CASE)
    val today = LocalDate.now(ZoneOffset.UTC)
    val asked = inCi || (promises.isFile && promises.readLines().any { line ->
        request.find(line)?.let { runCatching { LocalDate.parse(it.groupValues[1]) }.getOrNull() }
            ?.let { !it.isBefore(today.minusDays(7)) && !it.isAfter(today.plusDays(1)) } == true
    })
    doLast {
        if (!asked) throw GradleException(
            "Compilation release refusée hors CI : aucune demande datée de Benjamin dans docs/PROMESSES.md. " +
                "Une APK ne se fait que sur sa demande : écrire sa ligne « - [ ] <date du jour> APK … demandée par Benjamin » " +
                "(moins de 7 jours), ou laisser la CI la construire.",
        )
        val problems = buildList {
            if (!signed && !unsigned && !debugAllowed) add("no SIGNING_PASSWORD: the APK would be signed with the debug key and refuse to install over the published app")
            if (!hasVersionCode && !debugAllowed) add("no VERSION_CODE: versionCode would be 1, lower than every published version")
        }
        if (problems.isNotEmpty()) throw GradleException(
            "Release build refused: " + problems.joinToString("; ") +
                ". Set SIGNING_PASSWORD and VERSION_CODE (scripts/local-release.sh), or pass -PunsignedRelease (CI, signed later)" +
                " or -PallowDebugSigning (local check only, never install that APK).",
        )
    }
}
tasks.matching { it.name == "preReleaseBuild" }.configureEach { dependsOn(checkReleaseSigning) }

roborazzi {
    outputDir.set(file("screenshots"))
}

dependencies {
    implementation(project(":engine"))
    implementation(project(":separation"))
    implementation(project(":ui-components"))
    implementation(project(":project-model"))
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.compose.material.icons.extended)
    implementation(libs.kotlinx.coroutines.android)
    debugImplementation(libs.compose.ui.tooling)
    debugImplementation(libs.compose.ui.test.manifest)

    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
    testImplementation(libs.roborazzi)
    testImplementation(libs.roborazzi.compose)
    testImplementation(libs.roborazzi.junit.rule)
    testImplementation(libs.compose.ui.test.junit4)
    testImplementation(libs.androidx.test.core)

    androidTestImplementation(platform(libs.compose.bom))
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.rules)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.compose.ui.test.junit4)
}
