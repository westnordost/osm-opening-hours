import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl

plugins {
    kotlin("multiplatform") version "2.5.0"
    id("com.vanniktech.maven.publish") version "0.37.0"
    id("org.jetbrains.dokka") version "2.3.1"
}

repositories {
    mavenCentral()
}

group = "de.westnordost"
version = "0.5.0"

kotlin {

    jvm()

    js(IR) {
        browser()
        nodejs()
    }

    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
      browser()
      nodejs()
      d8()
    }

    @OptIn(ExperimentalWasmDsl::class)
    wasmWasi {
      nodejs()
    }

    // native tier 1
    macosArm64()
    iosSimulatorArm64()
    iosArm64()

    // native tier 2
    linuxX64()
    linuxArm64()
    watchosSimulatorArm64()
    watchosArm64()
    tvosSimulatorArm64()
    tvosArm64()

    // native tier 3
    mingwX64()
    iosX64()
    watchosDeviceArm64()

    applyDefaultHierarchyTemplate()

    sourceSets {
        commonMain
        commonTest {
            dependencies {
                implementation(kotlin("test"))
                implementation("org.jetbrains.kotlinx:kotlinx-io-core:0.9.3")
            }
        }
        jvmTest {
            dependencies {
                implementation("ch.poole:OpeningHoursParser:0.29.0")
                implementation("com.squareup.okhttp3:okhttp:5.5.1")
            }
        }
    }
}

dokka {
    moduleName.set("OSM Opening Hours")
    dokkaSourceSets {
        configureEach {
            sourceLink {
                remoteUrl("https://github.com/westnordost/osm-opening-hours/tree/v${project.version}/")
                localDirectory = rootDir
            }
        }
    }
}

mavenPublishing {
    publishToMavenCentral()

    signAllPublications()

    coordinates(group.toString(), rootProject.name, version.toString())

    pom {
        name = "osm-opening-hours"
        description = "OpenStreetMap opening hours schema parser and generator"
        inceptionYear = "2024"
        url = "https://github.com/westnordost/osm-opening-hours"
        licenses {
            license {
                name = "MIT License"
                url = "https://raw.githubusercontent.com/westnordost/osm-opening-hours/master/LICENSE.txt"
            }
        }
        issueManagement {
            system = "GitHub"
            url = "https://github.com/westnordost/osm-opening-hours/issues"
        }
        scm {
            connection = "https://github.com/westnordost/osm-opening-hours.git"
            url = "https://github.com/westnordost/osm-opening-hours"
            developerConnection = connection
        }
        developers {
            developer {
                id = "westnordost"
                name = "Tobias Zwick"
                email = "osm@westnordost.de"
            }
        }
    }
}

tasks.register<UpdateOpeningHoursTask>("updateOpeningHours") {
    targetFiles = listOf(
        "src/jvmTest/resources/opening_hours_counts_jvm.tsv",
        "src/commonTest/resources/opening_hours_counts.tsv",
    )
}

tasks.register<JavaExec>("printStatistics") {
    val testTask = tasks.named<Test>("jvmTest")
    dependsOn(testTask.map { it.classpath })
    classpath = testTask.get().classpath

    mainClass.set("tasks.print_statistics.PrintStatisticsKt")
}
