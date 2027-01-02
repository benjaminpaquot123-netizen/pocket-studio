import java.time.LocalDate
import java.time.ZoneOffset
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URI
import java.security.MessageDigest
import java.util.zip.Inflater
import org.gradle.api.internal.tasks.testing.JvmTestExecutionSpec
import org.gradle.api.internal.tasks.testing.TestExecuter
import org.gradle.api.internal.tasks.testing.TestResultProcessor

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.roborazzi)
    // Réglage 2: jar on the root buildscript classpath (build.gradle.kts).
    id("org.gradle.test-retry")
}

/**
 * -Ptest.retry: keeps the reason of a test skipped by an assumption. Gradle (DefaultTestExecuter) knows test-retry's
 * processor by its class name and hides the assumption failures from it (the plugin would rerun them), so the XML gets
 * a bare <skipped/>. This executer sits between the two: the plugin still never sees an assumption, the report behind
 * it does. Any other event goes through the plugin untouched, so a red test stays its business. Internals of Gradle and
 * of the plugin: if one moves, the reflection fails and the job is red; if the reason is lost, tests-relances.py is red.
 */
class KeepAssumptionReason(private val gradle: TestExecuter<JvmTestExecutionSpec>) : TestExecuter<JvmTestExecutionSpec> {
    override fun execute(spec: JvmTestExecutionSpec, retry: TestResultProcessor) {
        val report = retry.javaClass.getDeclaredField("delegate").apply { isAccessible = true }.get(retry) as TestResultProcessor
        gradle.execute(spec, object : TestResultProcessor by retry {
            override fun failure(testId: Any, result: TestFailure) =
                (if (result.details.isAssumptionFailure) report else retry).failure(testId, result)
        })
    }

    override fun stopNow() = gradle.stopNow()

    companion object {
        /** Before the plugin's own first action, which wraps the executer it finds. */
        @Suppress("UNCHECKED_CAST")
        fun install(test: Test) {
            val create = Test::class.java.getDeclaredMethod("createTestExecuter").apply { isAccessible = true }
            val set = Test::class.java.getDeclaredMethod("setTestExecuter", TestExecuter::class.java).apply { isAccessible = true }
            set.invoke(test, KeepAssumptionReason(create.invoke(test) as TestExecuter<JvmTestExecutionSpec>))
        }
    }
}

// CI passes the workflow run number so every build installs over the previous one.
val envVersionCode = System.getenv("VERSION_CODE")?.toIntOrNull()
val ciVersionCode = envVersionCode ?: 1
// Read by ci.yml for the published release's tag; the app's own number is AppInfo's, below.
val phase = 22
// V1-268: one number, typed in AppInfo alone (« 37.7 »): Android's « À propos », the settings and the news say the same.
val appInfoSource = providers.fileContents(layout.projectDirectory.file("src/main/java/com/pocketstudio/app/AppInfo.kt")).asText.get()
fun appInfo(name: String): String = requireNotNull(Regex("const val $name = (\\d+)").find(appInfoSource)) { "AppInfo.$name not found" }.groupValues[1]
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

// Lot L03 (LOT-BANC-COMPO-1): ps_render for the benches that were not handed one (-Pbench.render), built once
// from engine/bench into build/bench-tools (the same CMake project as scripts/song-bench.sh and scripts/ecoute.sh).
val benchRenderDefault = listOf("bench.out", "bench.live", "human.dir", "persona.dir")
    .any { k -> providers.gradleProperty(k).isPresent } && !providers.gradleProperty("bench.render").isPresent
val benchRenderDir = rootProject.layout.buildDirectory.dir("bench-tools").get().asFile
val benchRenderBinary = File(benchRenderDir, "ps_render")
val benchRenderConfigure = tasks.register<Exec>("benchRenderConfigure") {
    description = "Configures engine/bench (ps_render) for the benches."
    commandLine("cmake", "-S", rootProject.file("engine/bench").absolutePath, "-B", benchRenderDir.absolutePath,
        "-DCMAKE_BUILD_TYPE=Release")
}
val benchRenderTool = tasks.register<Exec>("benchRenderTool") {
    description = "Builds ps_render, the real export of the benches run without -Pbench.render."
    dependsOn(benchRenderConfigure)
    commandLine("cmake", "--build", benchRenderDir.absolutePath, "-j", Runtime.getRuntime().availableProcessors().toString(),
        "--target", "ps_render")
}

android {
    namespace = "com.pocketstudio.app"
    compileSdk = 37
    ndkVersion = "30.0.16248370"

    defaultConfig {
        applicationId = if (benTest) "com.pocketstudio.test" else "com.pocketstudio"
        minSdk = 31
        targetSdk = 37
        versionCode = ciVersionCode
        // BenStudio Test v19 installs over v18 (built locally at 1): its own number, the real app's untouched.
        if (benTest && envVersionCode == null) versionCode = 44
        // The same words as AppInfo.versionName.
        versionName = "${appInfo("NUMBER")}.${appInfo("FIX")}.$versionCode"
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
                // Réglage 2 (CI, -Ptest.retry): a red test is rerun once in the same job (org.gradle.test-retry);
                // green on its rerun = flaky, listed in the job's artifact, not a red CI. Both runs merge into one
                // XML testcase (flakyFailure), so a class still reports once. maxFailures: a real breakage (> 10 reds)
                // is not rerun, so it never lengthens the job.
                if (providers.gradleProperty("test.retry").isPresent) {
                    it.extensions.configure<org.gradle.testretry.TestRetryTaskExtension> {
                        maxRetries.set(1)
                        maxFailures.set(10)
                        failOnPassedAfterRetry.set(false)
                        failOnSkippedAfterRetry.set(true)
                    }
                    it.doFirst { KeepAssumptionReason.install(this as Test) }
                    it.reports.junitXml.mergeReruns.set(true)
                }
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
                // Lot L03 (LOT-BANC-COMPO-1): a bench run without -Pbench.render exported a fixed test tone, not the song.
                // Now a bench (seats, songs) builds ps_render itself and exports through it; an empty
                // -Pbench.render= keeps the stand-in tone on purpose (the CI's unit tests set no bench property).
                if (benchRenderDefault) {
                    it.dependsOn(benchRenderTool)
                    it.systemProperty("ps.bench.render", benchRenderBinary.absolutePath)
                }
                // Lot SONS-D-OFFICE: the benches hear the styles' default sounds with no option (PackStore copies them from
                // the assets); other tests start with no pack. -Pdefault.sounds=0|1 forces it (0: the "before" of a listening).
                val benches = listOf("bench.out", "bench.live", "bench.render", "real.projects", "human.dir", "persona.dir")
                val defaultSoundsOn = providers.gradleProperty("default.sounds").orNull ?: if (benches.any { k -> providers.gradleProperty(k).isPresent }) "1" else "0"
                it.systemProperty("ps.defaultSounds", defaultSoundsOn)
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

// Lot SONS-D-OFFICE: the sounds each style plays by default travel in the app (assets packs-defaut/<pack>/), so a style
// sounds right with no network. They are taken at build time from the published sound packs, file by file (HTTP ranges
// in each zip), checked by SHA-256 and kept in the Gradle cache; never in git. Unreachable: a warning, the build passes,
// DefaultSoundsTest fails. SonReelTest keeps the list equal to what the styles play ("<pack>/<file> <sha256>").
val defaultSoundsRelease = "sons-packs-9"
val defaultSoundsList = """
// default-sounds:begin
acid_techno/kick_01.flac aac8f5fad5ee1e75af7740b32fdcc358bae0b97a6326d12a21e35a03d0c59a9c
acid_techno/stab_06.flac 9dad9ff81f2dfc3dbdb123eb4b2d2ac7bbc3a1cbe130d4315f5aa2a7db74feb6
afro_house/clap_03.flac 4b9962fd61c5e09e87e864d76c06531609afbc5a930269d7d4efcfe6fe96b73a
afro_house/kick_02.flac 5ef9df44854c7d19bef9e6b224590837f23bb247a14e75ba97aa91d03c80c7e5
afro_house/open_hat_01.flac 8c3000ba36bbe76f94b8b088c22a5e16df28ea5fcdc3738ce75b08d9c38cc78b
afrobeats/bass_02.flac a561c91830d4296466722880acfa8d8490aab0129c74be9d1c32d9cfa84f44fe
afrobeats/kick_02.flac f1aa6b0897c0285d2247b8abc61e0d9f00fd1c27d94c1c7bcbf5336501cb3a9c
amapiano/clap_01.flac 68e0a665cda7cd667e1df22087c51ce50256ac6a6b28771b50f236aef29b2381
amapiano/kick_03.flac 9dba2306951b9ce130fc951e01216b699e2c23146e0ad245327f1bf8c2224907
boom_bap/open_hat_01.flac 1d02ba00ea84ccd35e3fe005b8c637e08dad856e917d7edba5a7e5005d721e61
deep_house/hat_02.flac 49618e7560e8bed0c7fd2348f01d7b413140e7ed69df901f35562affdaa2a12d
detroit/kick_01.flac cc52cdecf476aa1e6da2df434657be18529126dc9b92a275fc58bc392ca4da05
detroit/open_hat_05.flac 67788dba2bcdaff6b61a51c79a11efcd4ee633aace04bf80c2c1e8fffb23d78f
detroit/perc_01.flac 728040862e98a02fd556ecf894c105d93f0aa07a0569480e1df634c9796e2f65
disco/hat_04.flac 50d190d6f806a7ae6ac4debd3951c78a001575541441af7cbc6ffd874fb20a36
disco/kick_02.flac 55824dad414f204aec527f43a63073a8cee3158022922b4980b08ffdbf60a10e
disco/open_hat_01.flac 68267783d5920992e226aa98f7f1b43736263c33cf0e81040cbf2768531edfba
disco/snare_01.flac 7602a85e4bc4efa33c9ed1735fa373f564f4853b68f5bcd909846d65f0bcfdff
dnb/kick_02.flac 83d39e3286fdf7757bc7717acff0f0b4855f6c4f2f56a322f76c5ac1a3981418
drill/kick_02.flac 724137c81e15742fc50e71207e82800686708eaa8d540cacc559c20bb9e55b15
dubstep/hat_02.flac 98245e7c0eb7cbbebdd5b6510065a9a399f7827f3aaf9565472966d5c57c8437
dubstep/perc_01.flac eebcbcefdec0a916b86bfa00da99ee17b5b0196c0b6146d3d30dc1e48c7971a8
dubstep/snare_01.flac c9cc416b4e72fff429144d30944e4fdd398f971978de1b01b750272bf381d86a
gabber/clap_01.flac efc7f0821642c3c44648de8b63583f4a2418681fc45ed18d9ea0c887c8968028
gabber/kick_02.flac 4447c5678d274f05740f8fe6b9064a12e429bfb35833103129cff1fff46df2be
gabber/open_hat_01.flac 61b13fab166b1ba5f2a0924925fb72ba523205905e0c1a1b79c3d390cebf321d
gabber/stab_04.flac 0ef0b9a448b63619da53a5c6b9bfecf8908a3f368958083426e64cfa94f640dc
grime/clap_05.flac 16a900e3975ddd9a5563e22b93ac659c12cb333cda233320a553efc106bdeec6
grime/kick_04.flac 8cb4eac9e36be02687bc0bdf9403c17f79acefe9f49b19d07a5019fd2c771eb6
hard_techno/clap_01.flac d5e63b379e784e738cb4e05b9158ab41e498dcde952e3b114850d92f1f9e43bf
hard_techno/hat_04.flac 3c28e7fb398dd8d527632c9ff9e998c1583be7d3028f32cf58765d9d7ca21abe
hard_techno/kick_03.flac 85fe5857a54da679046a3ce800ff990e26b364d481d437c8e4a614d90880fbda
hard_techno/open_hat_02.flac b0a43cd194271a18fb13d2f1a012321d26586b205ca9182bf947fccc20586a6f
hard_techno/perc_01.flac bf97279160f90cb32cb9c049af25315427653b622f5a8d84aa51c4c5eedf8830
industrial_techno/hat_10.flac 4c4d955e8f25d9fb4ad7707b11ff9d85418d99f52628f1007639b9d9889e6e9c
industrial_techno/kick_04.flac b267dc6dfc032be404e0d114678bf9ad03ab32827ac2ee4a4409e79a95f4b107
jersey_club/clap_02.flac 1c4b7df8584674bbfb8489594d7c6d46d08d456bfbaf428035e3dede8d976576
jersey_club/hat_02.flac 8e8fd885fb51adfc7398f97d6e61af323c4912b0ca92436ec55f1345c23371da
jersey_club/kick_05.flac e3cf09a3994577b41c6aa6b07d185dc4da4f035af814371ea431f7be71931fdb
jungle/kick_20.flac 030208a045b910245c4ea82251a5081eff3985493eeddc8c4ccbf4e136d212a0
linndrum/hat_06.flac eed0b171a5a24921c14667c281eb37826f6a2fe6bffa2524438b56b45fbc8880
linndrum/snare_01.flac db0190f18f3eb244c19e717f64fd52326091355baa5cbba32db3a3a79c366c46
liquid_dnb/kick_02.flac a81c6e26ab84d2bacc957c2279fd4cbf2f5eec1ef48c6ec60003bd9c31730e89
lofi/hat_10.flac 9f60b4ee97c2837a50d2f9973a837a03135da1029550f7f6710716d1344f9bbb
lofi/kick_04.flac 4c65cfa79a79a327c0d01652e50450e28b24ca3568bf718addaad13fb7a6d05b
lofi/snare_04.flac 434876f770bd02b9ba940f845a694171e467d7a75e272c4e4bda173d6e7b6c1e
minimal/hat_02.flac 7ad9e6c41e342263962ccdbf47e5df26e9cb2a2012426979d10a134acbed54e9
minimal/kick_02.flac 1f943478fd69d38b1ed067f69d3f3c334421bbd1cf297a09f9fc330c24dfc615
minimal/perc_01.flac edb06a294797e24103932d182eeef0f158ed175e1d6d644f556bc40b8d90d806
mpc60/hat_02.flac 32bf2d57a1d46ff03600b86f75fff8f05fcebe7f8cac8ef48509e0577b4acbb1
neurofunk/kick_03.flac 2402537e65a78a0e094c28d2d89fefbab8854e0ea8fa79837a1668885ba58866
phonk/clap_01.flac 220b0586e673ca726c8bf91b2f683e803fcb3c2cbc291c322776b0291cb03e52
phonk/hat_02.flac 58def803f6203439f9e10f6a618a3e17cd672c011d403b8ce12927d053981fc5
phonk/kick_03.flac 7499ba0014072de1b7f7014c0df5439eb628fef512dfb62fba29a6478a1906e6
phonk/snare_01.flac cdbd596c6f938aaff4659a272f8f3642baf21cf3e51030578a2229e442582b5a
pop/clap_01.flac ffab785919d6ab516a878d4fb1b29c5de2f85707309dad66788239e2f365aa62
pop/hat_02.flac f6bfb3e63f1914314138a549c8d7b4b4301b8100b05043c11aaf2317ac99da6b
pop/kick_02.flac dc5c1e026c78df7134ffe3265291226fbf74064241bace67f0d112fcb035607c
pop/open_hat_01.flac 0049f57302baed040c8753485a5cd740fcb3a2243dbb199bed1f44bb9a0b6776
pop/snare_01.flac 74386bb053c795a013be7f7d8985645df4eaf8b934d709f080d448fb2d05a33a
reggaeton/hat_06.flac 227e45e54c4112a55b34aa080abeecd24cd1da6237cf96d5c2769197ddf11a82
reggaeton/kick_01.flac 32e42cb1143f003649782949778edf6250db60f44f2b559ace31b3095ec6058f
reggaeton/snare_02.flac 4fe0da1964598bb923ae98a95e83f0da3ff2eeb1e6e34df7c2034017a173a0b0
retro_techno/stab_10.flac e4b752daed17aff0751fe6ba6e5c8389060130c7e74e23e80f8f69c5a141e055
riddim/hat_01.flac e3d79b09d1745d4899fac496898d5e09fd90389771905e420b03bb998f27c691
riddim/perc_01.flac 929b100b9a05229776fdf23bf67a2d9ba26153e5e56ceff5e97dcc0dbcb26ae9
riddim/snare_03.flac b5316731763358552e21cd24fcc11f9da0a83588cc126b14f282eae21da4c0bf
sel_boom_bap/808_b808_01.flac d5174bc876aa01bfed4f991970c75f6cf2e6aec493009fbe270a6b9ceaea20b0
sel_boom_bap/kick_kick_01.flac fe2e7f44956f78a3e64bd6247c5651212fe7330cb57e3f3a55195332852e6b05
sel_boom_bap/snare_snare_01.flac 4c1fd340624b6f95058cad6e342ef1daaeb0123c1dfbf0039947af4bc7e1e955
sel_dnb/808_b808_01.flac 11408f4ee79e48eae7a0f8807ea9dba446a3bf427cc2c59233c2b43e4b87ae4b
sel_dnb/bass_reese_01.flac f8e3d65977aef352e47e196d66e481f73cf288d3ee63947622f3bb8b75691bb1
sel_dnb/clap_clap_01.flac 6c6ef2fc1afdd8bc46fc74d6a3bbd611a3fae0ce39faf9881cae2ae8fb5bb400
sel_dnb/hat_hat_01.flac da28d14086109ea5f1b7ae328a35b1e3c46c4b30815831ae2b42879c2f523cdd
sel_dnb/loop_break_01.flac 3d7edc9a7087f81496efbc25eb81518738792f556f0cfc314cbd2a3845d268fd
sel_dnb/open_hat_open_hat_01.flac 7c592a76faadb90aa0c2cfda40a9961ee377bbd676459fe38b6c71097c7d666d
sel_dnb/pad_nappe_01.flac c775728c490a90159fed6cd9a81ee8bbabfb4b6b6723f2a6668bfb3238eba121
sel_dnb/perc_perc_01.flac 7d381e30d530f7c4314e72aa7f36e3f06284ed8323b8ec1b0da1f4843aab6ac5
sel_dnb/snare_snare_01.flac 1b0a21e1eb907b85bc74c7799cb04772af88e90811d22d17241c7245e2a4c95e
sel_drill/808_b808_01.flac a398e68e427dd8ed0a70b32fb826d99fb47e60c6a7d64d4bb1438b1fca091c60
sel_drill/hat_hat_01.flac 4789317e7937af2c959b280d087f7275bfcfa67012609acb344d7bbdad40dc61
sel_drill/pad_nappe_01.flac 849a64dbf97ec10752bc6721324d49b8095c9ec5e62effa1cd2b9ffe780375a4
sel_drill/snare_snare_01.flac ca3c478cf00f4641228376ec3b067b5e0654a63a37a87b3cc62c733d1261a4bf
sel_drill/stab_stab_01.flac 76bb2b6030823533e119143c2fbe03ecd013bdbf7d1bf4fb03c889fcd8397c2c
sel_dubstep/bass_growl_01.flac 4aabdf5f7edf5f5544271f61204a7a8d16ac229ef1e583f3f7e7a91988807f00
sel_dubstep/kick_kick_01.flac 909dabbe13e0596764a1a97d636d35f3600b56ab4a7db09f4cdad0ff00f52153
sel_edm/clap_clap_01.flac 4737016530b6a19fff6f782ac5f2e72058389bea9284f673dea45f114aec9e6c
sel_edm/pad_nappe_01.flac a4effcda39f20b03429b6659e2332f891e0379ab988d2d3bc1f45905812fe254
sel_hard/kick_kick_01.flac 5fdec0f495ed292c9b78fb825d6805552b9d3f0581b3f748f7fc9bb8388695a0
sel_house/808_b808_01.flac e01678bb76b73e0182cf42936f3e2d372d706adb65364c00ffd4480e2e637479
sel_house/pad_nappe_01.flac 0aa02bbb52169ee56cfc70491245834df652e1cef70a9a2637e297d4ad34282e
sel_house/stab_stab_01.flac d4c2668a86ea78909f4d91de8716d5c788f9d003122c865b04c933050c1c7bf6
sel_lofi/808_b808_01.flac 0fef3ae975c9b0472aae4c5d5d3d6760d45207abcf5298a3e4ddb3d9811eb060
sel_pop/808_b808_01.flac 7ee8abc2c0f86dd2cfe89198c38967916c55fa1d803151cf888cb4dac4280815
sel_reggaeton/loop_percus_01.flac d89f9ccb3d88b7665e15b4a1c1d43d4980a05b3f5366d60c0c5a5c959a37549a
sel_reggaeton/stab_stab_01.flac 531a11c78312564f443b49e2d95bb0e7b69c88dc7aa7e40b676787b5447e2969
sel_rnb/stab_stab_01.flac c8f1cf85ae16380dac7fde6afdb0da3e69a411184110bc99dcb59fa3ebe1338a
sel_synthwave/stab_stab_01.flac c1753e7a3ae62a69dad7617de94a98e10a38237fd21d012dc38dae9aa1edcdd7
sel_techno/bass_sub_01.flac 728ead76f73fdebf357a81d9198e421adc63c4597e272da3df76d4403be69eb6
sel_techno/clap_clap_01.flac b1183d840197bd5fea8dc3044dfb1deee9febaa2568d633a494c529a7b4e9478
sel_techno/snare_snare_01.flac 5434aecfddaa0fcad2e4d0a8f2545c0d93b254612f0031f7ad422587a61f6de7
sel_techno/stab_stab_01.flac a0eef0ab50cde6bb00614f3a448e53e1b1f8b57a0b1fd63001bfec4353d14cda
sel_trap/stab_stab_01.flac 403bdc3a40b4e3ccb0ce1f22010b3dfb9b0f439069b921b6ba0c5c72a9da4093
speed_garage/hat_07.flac 1ebe5b9945cde9c8f83cfd411e97e7d39dd76ed7fa64f48b752144f4c9f212c3
speed_garage/kick_02.flac 8d7eb324650a0d69a5c9eb1ca8d9789affac566345bd8cd434d37e10c6a5fb3e
speed_garage/open_hat_03.flac 020141791637f97e0c9661c0c061c47f034c6525769d192e82b11401130e740f
speed_garage/perc_01.flac 43de9c4329a0a78ef12f6633430dff1a79ff52e38b27974010734fc5cdbb2ec4
speed_garage/snare_10.flac c1ded7192377937f22f1f9aff7ade498bfa92e46f0fa8b57683b442fcc92f468
synthwave/clap_03.flac c5011ef4beb9791dbb720cf328c3380526ca7da0e43181283ab6d4addf167955
synthwave/kick_03.flac 56a5c3fa0a9df55bcec4c79887246ab5282ef96cd71991cac7b7ad2e4a5454c0
tech_house/clap_01.flac d33ffc4bc76cc7cf96384e1b3e2d45fd46d37e65fd81af66c6cf2ae2953266b8
tech_house/hat_02.flac 718ca08ad998244b00c047e923648e4c73ee09095363ea408aede1f2cb451a10
tech_house/kick_03.flac b88fd19eb55855efb1407eacdfb2cf733c6fc606f95db838fa4d933b385412e8
tech_house/open_hat_01.flac 309b458877f97dccdee48278767499bffcea959b39ab45880ac1169585ef57c3
techno/hat_02.flac 9324ed20c492bc6d6e801414688455f0c90eba7f32c35bffd16ee3bbb93bc63f
techno/kick_03.flac 31524268743a20955493135863f4f9145c6a560d35e8ca5d95e13727c7050f47
techno/perc_01.flac 84db4b7f804c4c166bccbe5316d242c4e2c8685e2462dc2087be4c1a46f14ac7
tr808/snare_01.flac 83af790c01e99e1dbd610fa15b677923fb530743d150e01e226b5ebf8b923bdc
tr909/clap_01.flac 4ec2b24f2bd8533c18b3e346b6ff9cd3ff337861d35424caeebf99d8452920b0
tr909/hat_02.flac 0df5c4c14678263ecf78c8707ed25c491dd60489020dc3d0430d3ea07f0cddc3
tr909/kick_01.flac 602b3248da8c7f98cb1228a314b7d2c0462a715b74c372847c56673841104ae1
tr909/open_hat_02.flac cdfc0566bebb1809c37b5b702364587140a5cd7c30cf6c7967e17630b55d917f
tr909/snare_01.flac 724b241584a02074dbfbb2a0cc414980fcba09c0409ad8db213cc336cea8915a
trance/hat_02.flac 17b4f33798ed30c364172ce1ee4c5e7269e5dc66fc95dc4e665227b303424d03
trance/kick_03.flac f7a8f0df12a905382071aa030db959abfbafb6d57c07ae651b8eea019b327e1b
trance/open_hat_01.flac afc8ad1a54049213255373961cff9148f905eedfe7d6e094d61162aff04a9810
trap/clap_03.flac f3be3c6e1f5f5ecf3bb11f18e35d333f6bed37d5e49a2ae63987fe963e456fe7
trap/hat_02.flac 3144837980116d3ac52ecbb10f69ee10a0185318ddaaf6a40cf63bcd0c73a469
trap/kick_02.flac b96ee8dda69cb61efc287f2eb168a5d558e7eced73992ea3a0ab45305dbd85ca
trap/open_hat_01.flac 2f3a3d33111f00fd4bd783fcc3e79f508e1abcb2eb44b93d51e93b047d594d9c
trap/perc_03.flac de4d83a159a248ef4a53081e978fb042cfbbaf629b69ba8268b114046fdcda2f
uk_garage/bass_01.flac ea6a1e2381c5d1ec6e01b60161167f175adbcb2dcf3af6037325e76f7513a288
uk_garage/clap_02.flac c995227a05a15c060f3548982cf1b4b7e571709c4ec8df612c051bb9a410ca27
uk_garage/hat_03.flac 785ce1604b012b4618d5f19e3b41666b7102a2db8f8060d3d89c7a3f823f33e2
uk_garage/kick_02.flac 3ec50630ef349ca75e44d3f461b2f1e6fb156e3ffcc48fd6b3677e10ea95d4de
uk_garage/open_hat_01.flac 3f0fb59c3d53fea7aa53fa3884b4b955b08f3edc6b5f4f8a2ed86a7556ea0eaf
vocal_chops/vocal_01.flac bd5df70659ef5e70de0ecb845409c2cd244f6cc1e5732308f6aa67d8dd717cda
vocal_chops/vocal_03.flac f52e4c71fc5099a3a59d17c02d87757c2662ec3087f9cf2efce3200227afc007
vocal_chops/vocal_05.flac 34a00504e4eab4789cba289292a5b4e9dd265838a7d870b657939216f9fc519b
vocal_chops/vocal_07.flac edf446b9e1648af050f841c191b1c4ba7838ed13dff04bf29e94cb75aba980f0
vocal_chops/vocal_09.flac cd881480845d277ad3452b0634387e83c5f67355e2a1c883dfdb08e15a0844c7
vocal_chops/vocal_12.flac 14e0fbbcd11f05a45877f4cf9eb1190ce44f033a9bd1961ca633739b294e9330
voix_adlib/vocal_brrr_01.flac 318fdae1ffb4b5920b5e27ad037049f99d0a25b9d8ca4f98ec27c2a33b9ba05c
voix_adlib/vocal_kick_it_01.flac 8b079d30f32e78337ea5b85e4c61316dfa534b1c01586749637f7af37098a54b
voix_adlib/vocal_skrrt_01.flac 91abefb84c4b55369e159d5828bba77955b6e72687af71262b58331d1370297b
voix_adlib/vocal_yeah_01.flac bc97791ff41dd668f4c45e676d528ee19f06af7cf352105f900fa0b1d351b6f0
// default-sounds:end
"""

abstract class DefaultSoundsTask : DefaultTask() {
    @get:Input abstract val sounds: Property<String>
    @get:Input abstract val baseUrl: Property<String>
    @get:Input abstract val offline: Property<Boolean>
    @get:Internal abstract val cacheDir: DirectoryProperty
    @get:OutputDirectory abstract val outputDir: DirectoryProperty

    private fun get(url: String, from: Long, to: Long): ByteArray {
        var target = url
        repeat(5) {
            val c = (URI(target).toURL().openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = false
                connectTimeout = 15_000
                readTimeout = 30_000
                setRequestProperty("Range", "bytes=$from-$to")
            }
            try {
                when (c.responseCode) {
                    301, 302, 303, 307, 308 -> target = URI(target).resolve(c.getHeaderField("Location") ?: throw IOException("redirect with no location")).toString()
                    206 -> return c.inputStream.use { it.readBytes() }
                    else -> throw IOException("HTTP ${c.responseCode} for $target")
                }
            } finally {
                c.disconnect()
            }
        }
        throw IOException("too many redirects: $url")
    }

    private val ZIP64 = 0xffffffffL

    /** The list's "<pack>/<file> <sha256>" lines: one reading for the task and for its up-to-date check. */
    fun listed(): List<String> = sounds.get().lines().map { it.trim() }.filter { Regex("""^[a-z0-9_]+/[A-Za-z0-9_.-]+ [0-9a-f]{64}$""").matches(it) }

    private fun le(b: ByteArray, at: Int, n: Int): Long = (0 until n).fold(0L) { acc, i -> acc or ((b[at + i].toLong() and 0xff) shl (8 * i)) }

    private fun sha256(b: ByteArray) = MessageDigest.getInstance("SHA-256").digest(b).joinToString("") { "%02x".format(it) }

    /** [names] of the zip at [url], read from its central directory and local headers (stored or deflated). */
    private fun entries(url: String, names: Set<String>): Map<String, ByteArray> {
        val total = sizeOf(url)
        val tailFrom = maxOf(0L, total - 66_000)
        val tail = get(url, tailFrom, total - 1)
        val eocd = (tail.size - 22 downTo 0).firstOrNull { le(tail, it, 4) == 0x06054b50L } ?: throw IOException("not a zip: $url")
        val cdSize = le(tail, eocd + 12, 4)
        val cdOffset = le(tail, eocd + 16, 4)
        if (cdSize == ZIP64 || cdOffset == ZIP64) throw IOException("zip64 not read: $url")
        val cd = if (cdOffset >= tailFrom) tail.copyOfRange((cdOffset - tailFrom).toInt(), (cdOffset - tailFrom + cdSize).toInt()) else get(url, cdOffset, cdOffset + cdSize - 1)
        val out = HashMap<String, ByteArray>()
        var p = 0
        while (p + 46 <= cd.size && le(cd, p, 4) == 0x02014b50L) {
            val method = le(cd, p + 10, 2).toInt()
            val compSize = le(cd, p + 20, 4)
            val size = le(cd, p + 24, 4).toInt()
            val nameLen = le(cd, p + 28, 2).toInt()
            val skip = nameLen + le(cd, p + 30, 2).toInt() + le(cd, p + 32, 2).toInt()
            val local = le(cd, p + 42, 4)
            if (compSize == ZIP64 || le(cd, p + 24, 4) == ZIP64 || local == ZIP64) throw IOException("zip64 not read: $url")
            val name = String(cd, p + 46, nameLen, Charsets.UTF_8).substringAfterLast('/')
            if (name in names) {
                val head = get(url, local, local + 29)
                val start = local + 30 + le(head, 26, 2) + le(head, 28, 2)
                val raw = if (compSize == 0L) ByteArray(0) else get(url, start, start + compSize - 1)
                out[name] = when (method) {
                    0 -> raw
                    8 -> Inflater(true).run {
                        setInput(raw)
                        val b = ByteArray(size)
                        var n = 0
                        while (n < size && !finished()) {
                            val k = inflate(b, n, size - n)
                            if (k == 0 && (needsInput() || needsDictionary())) break
                            n += k
                        }
                        end()
                        if (n != size) throw IOException("truncated entry: $name")
                        b
                    }
                    else -> throw IOException("zip method $method: $name")
                }
            }
            p += 46 + skip
        }
        return out
    }

    private fun sizeOf(url: String): Long {
        var target = url
        repeat(5) {
            val c = (URI(target).toURL().openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = false
                connectTimeout = 15_000
                readTimeout = 30_000
                setRequestProperty("Range", "bytes=0-0")
            }
            try {
                when (c.responseCode) {
                    301, 302, 303, 307, 308 -> target = URI(target).resolve(c.getHeaderField("Location") ?: throw IOException("redirect with no location")).toString()
                    206 -> return c.getHeaderField("Content-Range")?.substringAfterLast('/')?.toLongOrNull() ?: throw IOException("no size: $url")
                    else -> throw IOException("HTTP ${c.responseCode} for $target")
                }
            } finally {
                c.disconnect()
            }
        }
        throw IOException("too many redirects: $url")
    }

    @TaskAction
    fun run() {
        val wanted = listed().map { Triple(it.substringBefore('/'), it.substringAfter('/').substringBefore(' '), it.substringAfter(' ')) }
        val cache = cacheDir.get().asFile.apply { mkdirs() }
        val root = outputDir.get().asFile.apply { deleteRecursively() }
        val out = File(root, "packs-defaut").apply { mkdirs() }
        val got = mutableListOf<String>()
        for ((pack, files) in wanted.groupBy { it.first }) {
            val manifestCache = File(cache, "$pack.json")
            val missing = files.filter { (_, _, sha) -> !File(cache, sha).isFile }
            if (missing.isNotEmpty() || !manifestCache.isFile) {
                if (offline.get()) {
                    logger.warn("Default sounds: $pack not in the cache and Gradle is offline; the app goes without it.")
                    continue
                }
                try {
                    val fetched = entries(baseUrl.get() + pack + ".zip", missing.map { it.second }.toSet() + "pack.json")
                    for ((_, file, sha) in missing) fetched[file]?.takeIf { sha256(it) == sha }?.let { File(cache, sha).writeBytes(it) }
                        ?: logger.warn("Default sounds: $pack/$file missing or changed in the published pack.")
                    fetched["pack.json"]?.let { manifestCache.writeBytes(it) }
                } catch (e: Exception) {
                    logger.warn("Default sounds: $pack unreachable (${e.message}); the app goes without it.")
                }
            }
            val here = files.filter { (_, _, sha) -> File(cache, sha).isFile }
            if (here.isEmpty() || !manifestCache.isFile) continue
            @Suppress("UNCHECKED_CAST")
            val manifest = groovy.json.JsonSlurper().parse(manifestCache) as MutableMap<String, Any?>
            val names = here.map { it.second }.toSet()
            manifest["sounds"] = (manifest["sounds"] as List<*>).filter { (it as Map<*, *>)["file"] in names }
            // Version 0: the whole pack stays offered as an update.
            manifest["version"] = 0
            manifest.remove("instrument")
            val dir = File(out, pack).apply { mkdirs() }
            File(dir, "pack.json").writeText(groovy.json.JsonOutput.toJson(manifest))
            for ((_, file, sha) in here) {
                File(cache, sha).copyTo(File(dir, file), overwrite = true)
                got += "$pack/$file $sha"
            }
        }
        File(out, "index.txt").writeText(got.joinToString("\n") + "\n")
        if (got.size < wanted.size) logger.warn("Default sounds: ${got.size} of ${wanted.size} in the app (DefaultSoundsTest will say which).")
    }
}

val defaultSounds = tasks.register<DefaultSoundsTask>("defaultSounds") {
    sounds.set(defaultSoundsList)
    baseUrl.set("https://github.com/benjaminpaquot123-netizen/pocket-studio/releases/download/$defaultSoundsRelease/")
    offline.set(gradle.startParameter.isOffline)
    cacheDir.set(File(gradle.gradleUserHomeDir, "caches/pocket-studio-default-sounds/$defaultSoundsRelease"))
    outputDir.set(layout.buildDirectory.dir("generated/default-sounds"))
    // Gone half-way (no network): tried again on the next build.
    outputs.upToDateWhen { o ->
        val index = File((o as DefaultSoundsTask).outputDir.get().asFile, "packs-defaut/index.txt")
        index.isFile && index.readLines().count { it.isNotBlank() } == o.listed().size
    }
}
androidComponents {
    onVariants { variant -> variant.sources.assets?.addGeneratedSourceDirectory(defaultSounds, DefaultSoundsTask::outputDir) }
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
