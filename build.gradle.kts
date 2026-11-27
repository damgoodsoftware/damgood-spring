plugins {
    id("io.spring.dependency-management") version "1.1.7" apply false
}

allprojects {
    group = "com.damgoodsoftware.spring"
    version = if (providers.environmentVariable("JITPACK").orNull == "true") {
        providers.environmentVariable("VERSION").get()
    } else {
        "0.1.0-SNAPSHOT"
    }

    repositories {
        mavenCentral()
    }
}

subprojects {
    tasks.withType<JavaCompile>().configureEach {
        options.release.set(21)
        options.encoding = "UTF-8"
    }

    tasks.withType<Test>().configureEach {
        useJUnitPlatform()
    }
}