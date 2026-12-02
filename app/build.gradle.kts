import java.time.LocalDate
import java.time.ZoneOffset
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URI
import java.security.MessageDigest
import java.util.zip.Inflater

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
val defaultSoundsRelease = "sons-packs-6"
val defaultSoundsList = """
// default-sounds:begin
acid_techno/clap_01.flac 6cd70be80887915a10db148d3f54be0439e210a2f1012c0646aef53583b1f30c
acid_techno/kick_01.flac aac8f5fad5ee1e75af7740b32fdcc358bae0b97a6326d12a21e35a03d0c59a9c
acid_techno/stab_06.flac 9dad9ff81f2dfc3dbdb123eb4b2d2ac7bbc3a1cbe130d4315f5aa2a7db74feb6
afro_house/clap_03.flac 4b9962fd61c5e09e87e864d76c06531609afbc5a930269d7d4efcfe6fe96b73a
afro_house/kick_02.flac 5ef9df44854c7d19bef9e6b224590837f23bb247a14e75ba97aa91d03c80c7e5
afro_house/open_hat_01.flac 8c3000ba36bbe76f94b8b088c22a5e16df28ea5fcdc3738ce75b08d9c38cc78b
afrobeats/bass_02.flac a561c91830d4296466722880acfa8d8490aab0129c74be9d1c32d9cfa84f44fe
afrobeats/kick_02.flac f1aa6b0897c0285d2247b8abc61e0d9f00fd1c27d94c1c7bcbf5336501cb3a9c
amapiano/clap_01.flac 68e0a665cda7cd667e1df22087c51ce50256ac6a6b28771b50f236aef29b2381
amapiano/kick_03.flac 9dba2306951b9ce130fc951e01216b699e2c23146e0ad245327f1bf8c2224907
boom_bap/bass_01.flac fbccb1f75eeaa6c31912ca4bcc170e32f6ee032e40d616ffa40b13a9b322034c
boom_bap/kick_04.flac 95e9dc5ee68be2584b390b26abcd012d98ad036c321a526d492dac09700e21f2
boom_bap/open_hat_01.flac 1d02ba00ea84ccd35e3fe005b8c637e08dad856e917d7edba5a7e5005d721e61
deep_house/hat_02.flac 49618e7560e8bed0c7fd2348f01d7b413140e7ed69df901f35562affdaa2a12d
detroit/kick_01.flac cc52cdecf476aa1e6da2df434657be18529126dc9b92a275fc58bc392ca4da05
detroit/open_hat_05.flac 67788dba2bcdaff6b61a51c79a11efcd4ee633aace04bf80c2c1e8fffb23d78f
detroit/perc_01.flac 728040862e98a02fd556ecf894c105d93f0aa07a0569480e1df634c9796e2f65
disco/hat_04.flac 50d190d6f806a7ae6ac4debd3951c78a001575541441af7cbc6ffd874fb20a36
disco/kick_02.flac 55824dad414f204aec527f43a63073a8cee3158022922b4980b08ffdbf60a10e
disco/open_hat_01.flac 68267783d5920992e226aa98f7f1b43736263c33cf0e81040cbf2768531edfba
disco/snare_01.flac 7602a85e4bc4efa33c9ed1735fa373f564f4853b68f5bcd909846d65f0bcfdff
dnb/hat_02.flac 00e597bc44c9ede71ee4e87a4f8f5aae807be0bd7a2b9ac3e314430291551a06
dnb/kick_02.flac 83d39e3286fdf7757bc7717acff0f0b4855f6c4f2f56a322f76c5ac1a3981418
dnb/open_hat_01.flac f272030acdbf9151f3d870742dce3000ec2dd205239df6a4addadd547f2d6143
dnb/perc_02.flac f0594fc823f138456cce928e35d37f76593d9628bb531a3eb42398eebec52f13
dnb/snare_01.flac fa094f6cd9bb89ad9ec0380295dbed602ed314971a9e365f4a1c2d91cdbb11c5
drill/hat_02.flac a80032cf5c508e80171a8b279f7fd22dc8fce8d1f726ab0dda45c23824f47248
drill/kick_02.flac 724137c81e15742fc50e71207e82800686708eaa8d540cacc559c20bb9e55b15
drill/snare_08.flac 9ef734023f10ceb315d48f4456f0bbe0c9f2cf4e910f6e8b6c33b8b7cbbf19a4
dubstep/hat_02.flac 98245e7c0eb7cbbebdd5b6510065a9a399f7827f3aaf9565472966d5c57c8437
dubstep/kick_05.flac 03c0e2d64da25ac182d3809c26bb7b2769432189a3771a691d0a22f57d459b34
dubstep/perc_01.flac eebcbcefdec0a916b86bfa00da99ee17b5b0196c0b6146d3d30dc1e48c7971a8
dubstep/snare_01.flac c9cc416b4e72fff429144d30944e4fdd398f971978de1b01b750272bf381d86a
gabber/clap_01.flac efc7f0821642c3c44648de8b63583f4a2418681fc45ed18d9ea0c887c8968028
gabber/kick_02.flac 4447c5678d274f05740f8fe6b9064a12e429bfb35833103129cff1fff46df2be
gabber/open_hat_01.flac 61b13fab166b1ba5f2a0924925fb72ba523205905e0c1a1b79c3d390cebf321d
gabber/stab_04.flac 0ef0b9a448b63619da53a5c6b9bfecf8908a3f368958083426e64cfa94f640dc
grime/clap_05.flac 16a900e3975ddd9a5563e22b93ac659c12cb333cda233320a553efc106bdeec6
grime/hat_02.flac a8570013438479689382fc1677f22233cee415989e4e5c7cfd2db5dbdb0bbdb6
grime/kick_04.flac 8cb4eac9e36be02687bc0bdf9403c17f79acefe9f49b19d07a5019fd2c771eb6
grime/snare_01.flac 4afe49c9e2bcd6b793ef80e90977749f6f63a4a2828a31c53fc2731a9df87cf4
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
jungle/hat_08.flac b87b1893a1f7d9142de67a1fce81adf1fa55c4588dbc36941e3ac81c716a94e1
jungle/kick_03.flac b83896878b87729632b384d1f09573a3d19fbcc897f34be7668cbc3567e8334c
jungle/open_hat_01.flac ab6b56bbc2ef4af02ea3c51d98eba8318940bb9d6d00d4aa82ff22f92b4820fb
jungle/snare_02.flac fa3b369c834fa23aa9c8865869da925ca42f09345d7a9b1f2c79dbf0a5dcaff1
juno/bass_01.flac 6e2a21e1860c6cf39fb854aaacfccf8614f4f81261e3999ca4b6e848821b5284
linndrum/hat_06.flac eed0b171a5a24921c14667c281eb37826f6a2fe6bffa2524438b56b45fbc8880
linndrum/snare_01.flac db0190f18f3eb244c19e717f64fd52326091355baa5cbba32db3a3a79c366c46
liquid_dnb/hat_01.flac 421792f37207dd43bd49b8969e3c70ed1bbada7df4662433c17f3bb13f3fc7f8
liquid_dnb/kick_02.flac a81c6e26ab84d2bacc957c2279fd4cbf2f5eec1ef48c6ec60003bd9c31730e89
liquid_dnb/open_hat_01.flac dcb70c7c0c47e1c6687015d990e81859dbaf6365bca30d57fc7c27531024101b
liquid_dnb/snare_06.flac 0d40b0ebdb4f7f4f4d0dec7e3c903e7a296777f1e86f0701fa0b455b2d4043a4
lofi/bass_01.flac f174c61a148ea9ea64044bdc7871672c1189ee648e9e4ab9a1d9277f60d8cdcd
lofi/hat_10.flac 9f60b4ee97c2837a50d2f9973a837a03135da1029550f7f6710716d1344f9bbb
lofi/kick_04.flac 4c65cfa79a79a327c0d01652e50450e28b24ca3568bf718addaad13fb7a6d05b
lofi/snare_04.flac 434876f770bd02b9ba940f845a694171e467d7a75e272c4e4bda173d6e7b6c1e
minimal/clap_01.flac 08a6600991c49d086f7e4e399a896eed567a407bf537fc4d03a177d5f3e1b40f
minimal/hat_02.flac 7ad9e6c41e342263962ccdbf47e5df26e9cb2a2012426979d10a134acbed54e9
minimal/kick_02.flac 1f943478fd69d38b1ed067f69d3f3c334421bbd1cf297a09f9fc330c24dfc615
minimal/perc_01.flac edb06a294797e24103932d182eeef0f158ed175e1d6d644f556bc40b8d90d806
mpc60/hat_02.flac 32bf2d57a1d46ff03600b86f75fff8f05fcebe7f8cac8ef48509e0577b4acbb1
neurofunk/bass_01.flac dec7c65b03b8e5a9c83ab1256ba976878eb4140701c92ef2b140ac5655fd5938
neurofunk/hat_03.flac 24d84ced520af19e5d54d93204cb7f98bed2e290b3d6265a7ef8401513c4db1a
neurofunk/kick_03.flac 2402537e65a78a0e094c28d2d89fefbab8854e0ea8fa79837a1668885ba58866
neurofunk/perc_02.flac 941863deef9fb333e0ec4d5cb048ad6174e772f52f974ff462273d62ce355f2b
neurofunk/snare_07.flac 889bf2457efe3b6446d80a8ed1f343e906aa0e327c3ae918098838eaee81014d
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
riddim/kick_03.flac 9cc8598b77e292194e890e52e178cdcc3f0b5f7cb9752acc341c573d56ac2a10
riddim/perc_01.flac 929b100b9a05229776fdf23bf67a2d9ba26153e5e56ceff5e97dcc0dbcb26ae9
riddim/snare_03.flac b5316731763358552e21cd24fcc11f9da0a83588cc126b14f282eae21da4c0bf
sp1200/snare_01.flac bd6cfb6889e9e64b70e0c64d7c5c5df86da948b465d87339d7e35616a11a82df
speed_garage/hat_07.flac 1ebe5b9945cde9c8f83cfd411e97e7d39dd76ed7fa64f48b752144f4c9f212c3
speed_garage/kick_02.flac 8d7eb324650a0d69a5c9eb1ca8d9789affac566345bd8cd434d37e10c6a5fb3e
speed_garage/open_hat_03.flac 020141791637f97e0c9661c0c061c47f034c6525769d192e82b11401130e740f
speed_garage/perc_01.flac 43de9c4329a0a78ef12f6633430dff1a79ff52e38b27974010734fc5cdbb2ec4
speed_garage/snare_10.flac c1ded7192377937f22f1f9aff7ade498bfa92e46f0fa8b57683b442fcc92f468
synthwave/clap_03.flac c5011ef4beb9791dbb720cf328c3380526ca7da0e43181283ab6d4addf167955
synthwave/kick_03.flac 56a5c3fa0a9df55bcec4c79887246ab5282ef96cd71991cac7b7ad2e4a5454c0
tech_house/bass_01.flac 0b0736c8716d0abca0cc34cce86d69301e0b8c011be4eb5f5446d3008c4c7920
tech_house/clap_01.flac d33ffc4bc76cc7cf96384e1b3e2d45fd46d37e65fd81af66c6cf2ae2953266b8
tech_house/hat_02.flac 718ca08ad998244b00c047e923648e4c73ee09095363ea408aede1f2cb451a10
tech_house/kick_03.flac b88fd19eb55855efb1407eacdfb2cf733c6fc606f95db838fa4d933b385412e8
tech_house/open_hat_01.flac 309b458877f97dccdee48278767499bffcea959b39ab45880ac1169585ef57c3
techno/bass_01.flac 6dcc01aabece91214f7943d4bbf46d0c5790e8f96109b0e582a8fbc9dad451ec
techno/clap_03.flac 05a08846058f955daa5b7292c761d540bd83d349e8b5e782dd9c2668b9693c44
techno/hat_02.flac 9324ed20c492bc6d6e801414688455f0c90eba7f32c35bffd16ee3bbb93bc63f
techno/kick_03.flac 31524268743a20955493135863f4f9145c6a560d35e8ca5d95e13727c7050f47
techno/perc_01.flac 84db4b7f804c4c166bccbe5316d242c4e2c8685e2462dc2087be4c1a46f14ac7
tr808/snare_01.flac 83af790c01e99e1dbd610fa15b677923fb530743d150e01e226b5ebf8b923bdc
tr909/clap_01.flac 4ec2b24f2bd8533c18b3e346b6ff9cd3ff337861d35424caeebf99d8452920b0
tr909/hat_02.flac 0df5c4c14678263ecf78c8707ed25c491dd60489020dc3d0430d3ea07f0cddc3
tr909/kick_01.flac 602b3248da8c7f98cb1228a314b7d2c0462a715b74c372847c56673841104ae1
tr909/open_hat_02.flac cdfc0566bebb1809c37b5b702364587140a5cd7c30cf6c7967e17630b55d917f
tr909/snare_01.flac 724b241584a02074dbfbb2a0cc414980fcba09c0409ad8db213cc336cea8915a
trance/clap_02.flac 41dc8a55b887bf9543a0b0e40db13f1c1c9375460bb8e9efeb1f016e113a309f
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
